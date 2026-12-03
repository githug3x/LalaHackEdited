#version 330 core
uniform int u_Face;
uniform vec2 iResolution;
out vec4 fragColor;
#define iTime 0.0
#define SKY_GEOMETRY_ONLY
#define SKY_STABLE_SAMPLING
#include "parameters.glsl"
#include "noise.glsl"
#include "background.glsl"
#include "geometry.glsl"
#include "integration.glsl"
#include "emission.glsl"
#include "visibility.glsl"
#include "trace.glsl"
#include "cube-direction.glsl"

void main() {
    vec2 uv = gl_FragCoord.xy / iResolution;
    TraceResult ray = TraceRay(uv, CubeDirection(u_Face, uv), mat4(1.0),
        vec4(2.0, 3.6, -22.0, 0.0), vec4(0.0, 1.0, 0.0, 0.0), vec4(1.0, 0.0, 0.0, 0.0), 1.0);
    fragColor = ray.Status > 0.5 && ray.Status < 2.0 ? vec4(ray.EscapeDir, ray.FreqShift) : vec4(0.0);
}
