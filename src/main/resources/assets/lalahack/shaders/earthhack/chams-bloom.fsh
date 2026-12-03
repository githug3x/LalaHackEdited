#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 resolution;
uniform float radius;
uniform float strength;
uniform vec4 color;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 texel = max(radius, 1.0) / max(resolution, vec2(1.0));
    vec4 sum = vec4(0.0);
    float weight = 0.0;

    for (int x = -4; x <= 4; x++) {
        for (int y = -4; y <= 4; y++) {
            float distance = length(vec2(x, y));
            float sampleWeight = exp(-distance * 0.55);
            sum += texture(DiffuseSampler, texCoord + vec2(x, y) * texel) * sampleWeight;
            weight += sampleWeight;
        }
    }

    float mask = weight > 0.0 ? sum.a / weight : 0.0;
    if (mask <= 0.0001) discard;
    fragColor = vec4(color.rgb, mask * color.a * strength);
}
