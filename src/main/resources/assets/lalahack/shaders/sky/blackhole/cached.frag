#version 330 core
uniform sampler2D u_Cache;
uniform sampler2D u_Disk;
uniform sampler2D u_RayMap;
uniform mat4 u_CacheViewProjection;
uniform vec2 iResolution;
in vec3 skyDirection;
out vec4 fragColor;
#include "layer-compose.glsl"
#include "grade.glsl"
#include "resample.glsl"

void main() {
    vec3 direction = normalize(skyDirection);
    vec4 clip = u_CacheViewProjection * vec4(direction, 0.0);
    vec4 disk = vec4(0.0);
    vec4 residual = vec4(0.0);
    vec3 bloom = vec3(0.0);
    if (clip.w > 0.0) {
        vec2 uv = clip.xy / clip.w * 0.5 + 0.5;
        vec2 border = 0.49 / iResolution;
        if (all(greaterThanEqual(uv, border)) && all(lessThanEqual(uv, 1.0 - border))) {
            disk = SampleSkyHistory(u_Disk, uv);
            residual = SampleSkyVectorHistory(u_RayMap, uv);
            bloom = texture(u_Cache, uv).rgb;
        }
    }
    fragColor = vec4(GradeBlackHole(ComposeSkyLayers(direction, disk, residual) + bloom), 1.0);
}
