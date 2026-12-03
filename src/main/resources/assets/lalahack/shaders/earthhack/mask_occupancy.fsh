#version 150
uniform sampler2D DiffuseSampler;
uniform int SourceIsMask;
out vec4 fragColor;
void main() {
    ivec2 base = ivec2(gl_FragCoord.xy) * 4;
    ivec2 size = textureSize(DiffuseSampler, 0);
    float occupied = 0.0;
    for (int y = 0; y < 4; ++y) {
        for (int x = 0; x < 4; ++x) {
            ivec2 p = base + ivec2(x, y);
            if (p.x >= size.x || p.y >= size.y) continue;
            vec4 value = texelFetch(DiffuseSampler, p, 0);
            occupied = max(occupied, SourceIsMask != 0 ? sign(value.a) : value.r);
        }
    }
    fragColor = vec4(occupied);
}
