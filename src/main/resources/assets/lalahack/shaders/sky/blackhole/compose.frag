#version 330 core
uniform sampler2D u_Disk;
uniform sampler2D u_RayMap;
uniform vec2 iResolution;
in vec3 skyDirection;
out vec4 fragColor;
#include "layer-compose.glsl"

void main() {
    ivec2 pixel = ivec2(gl_FragCoord.xy);
    fragColor = vec4(ComposeSkyLayers(normalize(skyDirection), texelFetch(u_Disk, pixel, 0), texelFetch(u_RayMap, pixel, 0)), 1.0);
}
