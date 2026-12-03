#version 150



uniform sampler2D DiffuseSampler;
uniform vec4 u_Color;
uniform vec4 u_BackgroundColor;
uniform vec2 u_Resolution;
uniform vec2 u_Mouse;
uniform float u_Scale;
uniform float u_Time;
uniform float mixFactor;
uniform float u_Fixed;
uniform vec3 u_Forward;
uniform vec3 u_Up;
uniform vec3 u_Left;
uniform float u_Focal;
uniform float u_SkyMode;

in vec2 texCoord;
out vec4 fragColor;

#define TAU 6.28318530718
#define MAX_ITER 5
#define INTENSITY 0.005

void main() {
    vec2 resolution = max(u_Resolution.xy, vec2(1.0));
    vec2 uv;
    if (u_Fixed > 0.5) {
        // Reconstruct the same world-space ray used by the fixed black-hole sky, then
        // project it onto a seamless spherical texture. Six integer repeats keep the
        // original pattern scale and make the longitude seam wrap without a jump.
        vec2 screen = (gl_FragCoord.xy * 2.0 - resolution) / resolution.y;
        vec3 ray = normalize(u_Forward * max(u_Focal, 0.05)
                           - u_Left * screen.x
                           + u_Up * screen.y);
        float longitude = atan(ray.x, ray.z) / TAU;
        float latitude = asin(clamp(ray.y, -1.0, 1.0)) / 3.14159265359;
        uv = vec2(longitude, latitude) * 6.0 * u_Scale + vec2(0.5);
    } else {
        // Preserve the original Local behaviour exactly: the pattern follows the screen.
        uv = texCoord - vec2(0.5);
        uv.x *= resolution.x / resolution.y;
        uv = (uv + u_Mouse) * u_Scale + vec2(0.5);
    }
    vec2 p = mod(uv * TAU, TAU) - 250.0;

    vec2 iterPos = p;
    float value = 1.0;
    float timeOffset = u_Time * 0.5 + 23.0;

    for (int n = 0; n < MAX_ITER; n++) {
        float iterTime = timeOffset * (1.0 - (3.5 / float(n + 1)));
        iterPos = p + vec2(
            cos(iterTime - iterPos.x) + sin(iterTime + iterPos.y),
            sin(iterTime - iterPos.y) + cos(iterTime + iterPos.x)
        );

        float sinX = sin(iterPos.x + iterTime);
        float cosY = cos(iterPos.y + iterTime);
        float compX = p.x * INTENSITY / max(abs(sinX), 0.001);
        float compY = p.y * INTENSITY / max(abs(cosY), 0.001);
        float dist = sqrt(compX * compX + compY * compY);
        value += 1.0 / dist;
    }

    value = 1.17 - pow(value / float(MAX_ITER), 1.4);

    float pwr = value * value;
    pwr = pwr * pwr;
    pwr = pwr * pwr;

    vec3 baseColor = vec3(abs(pwr));
    vec3 enhancedColor = clamp(baseColor + vec3(0.0, 0.35, 0.5), 0.0, 1.0);
    float luminance = dot(enhancedColor, vec3(0.299, 0.587, 0.114));

    float alpha = clamp(luminance * clamp(mixFactor, 0.0, 1.0), 0.0, 1.0);
    vec3 background = mix(vec3(0.01, 0.02, 0.05), u_BackgroundColor.rgb, clamp(u_BackgroundColor.a, 0.0, 1.0));
    vec3 overlay = vec3(luminance) * clamp(u_Color.rgb, 0.0, 1.0) * 1.4;
    vec3 result = mix(background, overlay, alpha);
    float mask = texture(DiffuseSampler, texCoord).a;
    float outputAlpha = mix(mask * clamp(mixFactor, 0.0, 1.0), 1.0,
                            step(0.5, u_SkyMode));
    fragColor = vec4(result, outputAlpha);
}
