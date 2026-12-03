#version 150

in vec2 uv;
out vec4 color;

uniform sampler2D uTexture;

// Framebuffer pixels, gl_FragCoord space (origin bottom-left).
uniform vec2 uCenter;
uniform vec2 uHalfSize;
uniform float uRadius;
uniform vec4 uTint;

float roundedBoxSDF(vec2 p, vec2 halfSize, float radius) {
    vec2 q = abs(p) - halfSize + radius;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - radius;
}

void main() {
    float d = roundedBoxSDF(gl_FragCoord.xy - uCenter, uHalfSize, uRadius);
    float coverage = clamp(0.5 - d / fwidth(d), 0.0, 1.0);
    if (coverage <= 0.0) discard;

    // Only .rgb is usable: Minecraft disables alpha writes on the main target while the world
    // renders, so the captured blur carries alpha = 0 even where its colour is valid.
    vec3 blurred = texture(uTexture, uv).rgb;
    vec3 tinted = mix(blurred, uTint.rgb, uTint.a);

    // A frosted panel needs a hairline of its own or it dissolves into a bright backdrop. The
    // band is measured in pixels from the edge, so it stays 1px at any GUI scale.
    float edge = clamp(1.0 - abs(d + 1.0), 0.0, 1.0);
    vec3 rgb = mix(tinted, tinted + vec3(0.10), edge * 0.6);

    color = vec4(rgb, coverage);
}
