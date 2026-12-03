#version 150

out vec4 color;

// Framebuffer pixels, gl_FragCoord space (origin bottom-left).
uniform vec2 uCenter;
uniform vec2 uHalfSize;
uniform float uRadius;
uniform vec4 uColor;

// Signed distance to a rounded box centred on the origin. Negative inside.
float roundedBoxSDF(vec2 p, vec2 halfSize, float radius) {
    vec2 q = abs(p) - halfSize + radius;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - radius;
}

void main() {
    float d = roundedBoxSDF(gl_FragCoord.xy - uCenter, uHalfSize, uRadius);

    // Analytic coverage: the distance field is in pixels, so fwidth(d) is how far the edge
    // travels across this fragment. Dividing by it converts distance to a coverage ratio and
    // antialiases at exactly one pixel regardless of GUI scale. smoothstep with fixed bounds
    // would over-soften at high scale and alias at low.
    float coverage = clamp(0.5 - d / fwidth(d), 0.0, 1.0);
    if (coverage <= 0.0) discard;

    color = vec4(uColor.rgb, uColor.a * coverage);
}
