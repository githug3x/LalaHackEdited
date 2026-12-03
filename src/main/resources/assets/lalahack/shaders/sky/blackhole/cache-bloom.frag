#version 330 core
uniform sampler2D iChannel3;
uniform vec2 iResolution;
out vec4 fragColor;
#include "bloom-sampling.glsl"

void main() {
    vec2 uv = gl_FragCoord.xy / iResolution;
    vec3 color = GetBloom(uv) * 0.08;
    fragColor = vec4(color, 1.0);
}
