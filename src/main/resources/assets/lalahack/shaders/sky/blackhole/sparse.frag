#version 330 core
uniform float u_Time;
uniform vec2 iResolution;
uniform mat4 u_InverseViewProjection;
uniform mat4 u_DepthViewProjection;
uniform int u_Stride;
uniform vec2 u_Offset;
uniform sampler2D u_Depth;
uniform bool u_UseDepth;
uniform samplerCube u_LensCube;
layout(location = 0) out vec4 fragColor;
layout(location = 1) out vec4 rayMap;
#define iTime u_Time
#define SKY_STABLE_SAMPLING

#include "parameters.glsl"
#include "noise.glsl"
#include "background.glsl"
#include "geometry.glsl"
#include "integration.glsl"
#include "emission.glsl"
#include "visibility.glsl"
#include "trace.glsl"
#include "orientation.glsl"

vec3 WorldRay(vec2 pixel) {
    vec4 point = u_InverseViewProjection * vec4(pixel / iResolution * 2.0 - 1.0, 1.0, 1.0);
    return normalize(point.xyz);
}

void main() {
    vec2 pixel = min(floor(gl_FragCoord.xy) * float(u_Stride) + u_Offset + 0.5, iResolution - 0.5);
    vec3 ray = WorldRay(pixel);
    rayMap = vec4(0.0);
    if (u_UseDepth) {
        vec4 clip = u_DepthViewProjection * vec4(ray, 0.0);
        vec2 depthUv = clip.xy / clip.w * 0.5 + 0.5;
        if (clip.w > 0.0 && all(greaterThanEqual(depthUv, vec2(0.0))) && all(lessThan(depthUv, vec2(1.0)))) {
            if (texelFetch(u_Depth, ivec2(depthUv * vec2(textureSize(u_Depth, 0))), 0).r < 1.0) {
                fragColor = vec4(0.0);
                return;
            }
        }
    }
    vec3 direction = BlackHoleSceneDirection(ray);
    TraceResult result = TraceRay(pixel / iResolution, direction, mat4(1.0),
        vec4(2.0, 3.6, -22.0, 0.0), vec4(0.0, 1.0, 0.0, 0.0), vec4(1.0, 0.0, 0.0, 0.0), 1.0);
    vec4 base = textureLod(u_LensCube, direction, 0.0);
    bool escaped = result.Status > 0.5 && result.Status < 20.0 && result.Status != 3.0;
    rayMap = escaped ? vec4(result.EscapeDir - base.xyz, result.FreqShift) : vec4(-base.xyz, 0.0);
    fragColor = vec4(max(result.AccumColor.rgb, vec3(0.0)), 1.0 + clamp(result.AccumColor.a, 0.0, 1.0));
    if (any(isnan(fragColor)) || any(isinf(fragColor)) || any(isnan(rayMap)) || any(isinf(rayMap))) {
        fragColor = vec4(0.0);
        rayMap = vec4(0.0);
    }
}
