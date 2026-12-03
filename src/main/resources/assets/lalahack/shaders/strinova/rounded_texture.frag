#version 150

out vec4 color;

uniform sampler2D uTexture;

// Framebuffer pixels, gl_FragCoord space (origin bottom-left).
uniform vec2 uCenter;
uniform vec2 uHalfSize;
uniform float uRadius;

float roundedBoxSDF(vec2 p, vec2 halfSize, float radius) {
    vec2 q = abs(p) - halfSize + radius;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - radius;
}

void main() {
    vec2 p = gl_FragCoord.xy - uCenter;
    float d = roundedBoxSDF(p, uHalfSize, uRadius);
    float coverage = clamp(0.5 - d / fwidth(d), 0.0, 1.0);
    if (coverage <= 0.0) discard;

    // passthrough.vert's uv is screen space, and the quad may be a clipped slice of the rect, so
    // the sample position is rebuilt from the rect's own centre and half-size instead. Taking uv
    // directly would stretch the cover across whatever slice happened to be drawn. The y term is
    // flipped because gl_FragCoord counts up from the bottom while row 0 of the image is its top.
    vec2 local = p / uHalfSize * 0.5 + 0.5;
    vec4 texel = texture(uTexture, vec2(local.x, 1.0 - local.y));

    color = vec4(texel.rgb, texel.a * coverage);
}
