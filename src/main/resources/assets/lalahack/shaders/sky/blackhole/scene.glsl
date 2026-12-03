#include "orientation.glsl"

vec4 RenderBlackHole(vec2 traceUv, vec3 ray) {
    TraceResult result = TraceRay(traceUv, BlackHoleSceneDirection(ray), mat4(1.0),
        vec4(2.0, 3.6, -22.0, 0.0), vec4(0.0, 1.0, 0.0, 0.0),
        vec4(1.0, 0.0, 0.0, 0.0), 1.0);

    vec4 color = result.AccumColor;
    if (result.Status > 0.5 && result.Status < 20.0 && result.Status != 3.0) {
        vec4 background = SampleBackground(result.EscapeDir, result.FreqShift, result.Status);
        color += 0.9999 * background * vec4(pow(1.0 - color.a, 1.0),
            pow(1.0 - color.a, 1.6), pow(1.0 - color.a, 2.5), 1.0);
    }
    color = ApplyToneMapping(color, result.FreqShift);
    if (any(isnan(color)) || any(isinf(color))) color = vec4(0.0);
#ifdef SKY_OPACITY_MASK
    return vec4(max(color.rgb, vec3(0.0)), 1.0 + clamp(result.AccumColor.a, 0.0, 1.0));
#else
    return vec4(max(color.rgb, vec3(0.0)), 1.0);
#endif
}
