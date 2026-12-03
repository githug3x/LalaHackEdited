#version 150

in vec2 uv;
out vec4 color;

uniform sampler2D uTexture;
// Crisp (unblurred) silhouette; everything it covers is the panel itself, not halo.
uniform sampler2D uOcclusion;
// rgb = bloom colour, a = strength multiplier.
uniform vec4 uColor;

void main() {
    // The blurred mask travels in RGB (kawase forces alpha = 1); red is the coverage.
    // Subtracting the crisp silhouette leaves only the ring outside the panel - the edge glow.
    float halo = texture(uTexture, uv).r * (1.0 - texture(uOcclusion, uv).r);
    float a = halo * uColor.a;
    // Premultiplied output for ONE / ONE_MINUS_SRC_ALPHA blending.
    color = vec4(uColor.rgb * a, a);
}
