#version 150



uniform sampler2D DiffuseSampler;
in vec2 texCoord;
out vec4 fragColor;

uniform vec2 resolution;
uniform vec3 color;
uniform float mixFactor;
uniform float minAlpha;
uniform float quality;
uniform float radius;
uniform float divider;
uniform float maxSample;
uniform float time;
uniform vec3 u_Forward;
uniform vec3 u_Up;
uniform vec3 u_Left;
uniform float u_Focal;

vec3 fixedViewDirection(vec2 halfScreen) {
    vec2 screen = halfScreen * 2.0;
    return normalize(u_Forward * max(u_Focal, 0.05)
                   - u_Left * screen.x
                   + u_Up * screen.y);
}

float glowShader() {
    vec2 safeResolution = max(resolution, vec2(1.0));
    vec2 texelSize = (radius * quality) / safeResolution;
    float alpha = 0.0;

    for (float x = -radius; x < radius; x++) {
        for (float y = -radius; y < radius; y++) {
            vec2 sampleUv = texCoord + texelSize * vec2(x, y);
            if (any(lessThan(sampleUv, vec2(0.0))) || any(greaterThan(sampleUv, vec2(1.0)))) {
                continue;
            }
            float coverage = clamp(texture(DiffuseSampler, sampleUv).a, 0.0, 1.0);
            float weight = divider > 0.0
                    ? max(0.0, (maxSample - length(vec2(x, y))) / divider)
                    : 1.0;
            alpha += coverage * weight;
        }
    }

    return clamp(alpha * minAlpha, 0.0, 1.0);
}

float hash(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash(i);
    float b = hash(i + vec2(1.0, 0.0));
    float c = hash(i + vec2(0.0, 1.0));
    float d = hash(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float fbm(vec2 p) {
    float f = 0.0;
    f += 0.5000 * noise(p); p *= 2.02;
    f += 0.2500 * noise(p); p *= 2.03;
    f += 0.1250 * noise(p);
    return f / 0.875;
}

vec3 auroraEffect(vec2 uv, float t) {
    vec3 col = vec3(0.0);
    for (float i = 0.0; i < 3.0; i++) {
        float speed = 0.05 + i * 0.02;
        float baseY = -0.1 + i * 0.15;
        float y = uv.y - baseY + sin(uv.x * (2.0 + i) + t * speed) * 0.08;
        y += fbm(vec2(uv.x * 2.0 + t * 0.05, t * 0.1 + i)) * 0.12;

        // Reversed smoothstep edges are undefined by GLSL and produced broken patches on
        // several drivers.  Express the descending edge explicitly instead.
        float wave = smoothstep(-0.15, 0.0, y) * (1.0 - smoothstep(0.05, 0.25, y));
        wave *= 0.5 + 0.5 * sin(uv.x * 8.0 + t * 0.5 + i * 2.0);

        vec3 auroraCol = mix(
            vec3(0.1, 0.8, 0.4),
            vec3(0.2, 0.4, 0.9),
            sin(uv.x * 3.0 + t * 0.2 + i) * 0.5 + 0.5
        );
        auroraCol = mix(auroraCol, vec3(0.8, 0.2, 0.5), i * 0.2);
        col += wave * auroraCol * (0.7 - i * 0.15);
    }
    return col;
}

void main() {
    vec4 centerCol = texture(DiffuseSampler, texCoord);

    vec2 halfScreen = texCoord - 0.5;
    halfScreen.x *= resolution.x / resolution.y;
    vec3 viewDirection = fixedViewDirection(halfScreen);
    vec2 worldUv = vec2(atan(viewDirection.x, viewDirection.z), viewDirection.y);
    vec2 uv = worldUv * vec2(2.0, 1.5);
    float t = time * 0.5;

    // 深空背景
    vec3 bg = mix(vec3(0.0, 0.0, 0.03), vec3(0.02, 0.0, 0.06),
                  clamp(viewDirection.y * 0.5 + 0.5, 0.0, 1.0));

    // 星星
    vec2 starUV = floor(worldUv * vec2(16.0, 10.0));
    float star = hash(starUV);
    star = step(0.98, star) * (0.5 + 0.5 * sin(t * 3.0 + star * 100.0));
    bg += star * 0.6;

    // 极光
    bg += auroraEffect(uv, t);

    vec3 finalColor = clamp(bg * color, 0.0, 1.0);

    float coverage = clamp(centerCol.a, 0.0, 1.0);
    float alpha = coverage * clamp(mixFactor, 0.0, 1.0)
                + (1.0 - coverage) * glowShader();
    fragColor = vec4(finalColor, clamp(alpha, 0.0, 1.0));
}
