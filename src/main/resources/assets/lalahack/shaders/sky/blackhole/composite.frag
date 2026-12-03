#version 330 core
uniform sampler2D iChannel0;
uniform sampler2D iChannel3;
uniform vec2 iResolution;
out vec4 fragColor;
#include "grade.glsl"

#include "bloom-sampling.glsl"

void main() {
    vec2 uv = gl_FragCoord.xy / iResolution;
    vec3 color = texture(iChannel0, uv).rgb + GetBloom(uv) * 0.08;
    fragColor = vec4(GradeBlackHole(color), step(0.0001, texture(iChannel0, uv).a));
}
