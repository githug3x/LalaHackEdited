#version 330 core
uniform int u_Face;
uniform vec2 iResolution;
out vec4 fragColor;
#define iTime 0.0
#include "parameters.glsl"
#include "noise.glsl"
#include "background.glsl"
#include "cube-direction.glsl"
#include "star-filter.glsl"

void main() {
    vec3 color = vec3(0.0);
    vec3 center = CubeDirection(u_Face, gl_FragCoord.xy / iResolution);
    float pixelAngle = 0.5 * max(length(dFdx(center)), length(dFdy(center)));
    for (int y = 0; y < 2; y++) {
        for (int x = 0; x < 2; x++) {
            vec2 uv = (gl_FragCoord.xy + (vec2(x, y) - 0.5) * 0.5) / iResolution;
            color += EncodeStarLight(FilteredStars(CubeDirection(u_Face, uv), pixelAngle));
        }
    }
    fragColor = vec4(color * 0.25, 1.0);
}
