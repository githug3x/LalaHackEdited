#version 330 core
uniform sampler2D iChannel0;
uniform sampler2D u_Horizontal;
uniform vec2 iResolution;
out vec4 fragColor;
#include "bloom-layout.glsl"

void main() {
    vec2 uv = gl_FragCoord.xy / iResolution;
    vec3 color = vec3(0.0);
    if (all(lessThanEqual(uv * 2.0, vec2(1.0)))) color += texture(iChannel0, uv * 2.0).rgb;
    float start = 0.0;
    for (int octave = 2; octave <= 8; octave++) {
        float scale = exp2(float(octave));
        vec2 coord = (uv + CalcOffset(float(octave - 1))) * scale;
        if (all(greaterThanEqual(coord, vec2(0.0))) && all(lessThanEqual(coord, vec2(1.0)))) {
            float x = (start + gl_FragCoord.x - AtlasStart(float(octave))) / float(textureSize(u_Horizontal, 0).x);
            int count = SampleCount(octave);
            vec3 sum = vec3(0.0);
            for (int j = 0; j < count; j++) {
                float offset = (float(j) / iResolution.y - float(count) * 0.5 / iResolution.y) * scale / float(count);
                sum += texture(u_Horizontal, vec2(x, coord.y + offset)).rgb;
            }
            color += sum / float(count);
        }
        start += AtlasWidth(float(octave));
    }
    fragColor = vec4(color, 1.0);
}
