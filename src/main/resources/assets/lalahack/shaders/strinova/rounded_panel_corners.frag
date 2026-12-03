#version 150

in vec2 uv;
out vec4 color;

uniform sampler2D uTexture;

// Framebuffer pixels, gl_FragCoord space (origin bottom-left).
uniform vec2 uCenter;
uniform vec2 uHalfSize;
// Corner radii in GL y-up space, iq's order: (top-right, bottom-right, top-left, bottom-left).
uniform vec4 uRadii;
uniform vec4 uTint;

float roundedBoxSDF(vec2 p, vec2 halfSize, vec4 radius) {
    vec2 r = (p.x > 0.0) ? radius.xy : radius.zw;
    float corner = (p.y > 0.0) ? r.x : r.y;
    vec2 q = abs(p) - halfSize + corner;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - corner;
}

void main() {
    float d = roundedBoxSDF(gl_FragCoord.xy - uCenter, uHalfSize, uRadii);
    float coverage = clamp(0.5 - d / fwidth(d), 0.0, 1.0);
    if (coverage <= 0.0) discard;

    // Only .rgb is usable: Minecraft disables alpha writes on the main target while the world
    // renders, so the captured blur carries alpha = 0 even where its colour is valid.
    // Unlike rounded_panel.frag there is deliberately no interior hairline: stacked staircase
    // rows would light up every seam.
    vec3 blurred = texture(uTexture, uv).rgb;
    color = vec4(mix(blurred, uTint.rgb, uTint.a), coverage);
}
