#version 330 core
uniform float u_Time;
uniform vec2 iResolution;
uniform sampler2D u_History;
uniform mat4 u_PreviousViewProjection;
uniform bool u_HistoryValid;
in vec3 skyDirection;
out vec4 fragColor;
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
#include "scene.glsl"

void main() {
    vec2 uv = gl_FragCoord.xy / iResolution;
    vec3 direction = normalize(skyDirection);

    vec4 color = RenderBlackHole(uv, direction);

    vec4 previousClip = u_PreviousViewProjection * vec4(direction, 0.0);
    if (u_HistoryValid && previousClip.w > 0.0) {
        vec2 previousUv = previousClip.xy / previousClip.w * 0.5 + 0.5;
        vec2 border = 0.5 / iResolution;
        if (all(greaterThanEqual(previousUv, border)) && all(lessThanEqual(previousUv, 1.0 - border))) {
            vec4 history = texture(u_History, previousUv);
            if (history.a > 0.999) color.rgb = mix(history.rgb, color.rgb, iBlendWeight);
        }
    }
    fragColor = vec4(max(color.rgb, vec3(0.0)), 1.0);
}
