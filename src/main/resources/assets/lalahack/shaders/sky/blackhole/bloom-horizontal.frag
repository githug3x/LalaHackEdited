#version 330 core
uniform sampler2D iChannel0;
uniform vec2 iResolution;
out vec4 fragColor;
#include "bloom-layout.glsl"

void main() {
    float start = 0.0;
    for (int octave = 2; octave <= 8; octave++) {
        float width = AtlasWidth(float(octave));
        if (gl_FragCoord.x < start + width) {
            float scale = exp2(float(octave));
            float x = ((gl_FragCoord.x - start + AtlasStart(float(octave))) / iResolution.x + CalcOffset(float(octave - 1)).x) * scale;
            int count = SampleCount(octave);
            vec3 color = vec3(0.0);
            for (int i = 0; i < count; i++) {
                float offset = (float(i) / iResolution.x - float(count) * 0.5 / iResolution.x) * scale / float(count);
                color += texture(iChannel0, vec2(x + offset, gl_FragCoord.y / iResolution.y)).rgb;
            }
            fragColor = vec4(color / float(count), 1.0);
            return;
        }
        start += width;
    }
    fragColor = vec4(0.0);
}
