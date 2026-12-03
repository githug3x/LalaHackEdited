#version 330 core
uniform sampler2D u_Current;
uniform sampler2D u_CurrentMap;
uniform sampler2D u_History;
uniform sampler2D u_HistoryMap;
uniform vec2 iResolution;
uniform int u_Stride;
uniform vec2 u_Offset;
uniform bool u_HistoryValid;
uniform bool u_StableGrid;
uniform mat4 u_PreviousViewProjection;
uniform float u_DetailRetention;
in vec3 skyDirection;
layout(location = 0) out vec4 fragColor;
layout(location = 1) out vec4 rayMap;
#include "resample.glsl"

void SampleGrid(vec2 pixel, out vec4 disk, out vec4 mapping) {
    vec2 texel = clamp((pixel - u_Offset - 0.5) / float(u_Stride), vec2(0.0), ceil(iResolution / float(u_Stride)) - 1.0);
    ivec2 base = ivec2(floor(texel));
    ivec2 limit = ivec2(ceil(iResolution / float(u_Stride))) - 1;
    vec2 f = fract(texel);
    disk = vec4(0.0);
    mapping = vec4(0.0);
    float valid = 0.0;
    for (int y = 0; y < 2; y++) {
        for (int x = 0; x < 2; x++) {
            ivec2 cell = min(base + ivec2(x, y), limit);
            vec4 sampleDisk = texelFetch(u_Current, cell, 0);
            float weight = (x == 0 ? 1.0 - f.x : f.x) * (y == 0 ? 1.0 - f.y : f.y) * step(0.999, sampleDisk.a);
            disk += sampleDisk * weight;
            mapping += texelFetch(u_CurrentMap, cell, 0) * weight;
            valid += weight;
        }
    }
    if (valid > 0.001) { disk /= valid; mapping /= valid; }
}

bool HistoryUv(out vec2 uv) {
    if (!u_HistoryValid) return false;
    if (u_StableGrid) { uv = gl_FragCoord.xy / iResolution; return true; }
    vec4 clip = u_PreviousViewProjection * vec4(normalize(skyDirection), 0.0);
    if (clip.w <= 0.0) return false;
    uv = clip.xy / clip.w * 0.5 + 0.5;
    vec2 border = 0.49 / iResolution;
    return all(greaterThanEqual(uv, border)) && all(lessThanEqual(uv, 1.0 - border));
}

void main() {
    ivec2 pixel = ivec2(gl_FragCoord.xy);
    ivec2 cell = pixel / u_Stride;
    ivec2 samplePixel = min(cell * u_Stride + ivec2(u_Offset), ivec2(iResolution) - 1);
    vec4 exact = texelFetch(u_Current, cell, 0);
    if (all(equal(pixel, samplePixel)) && exact.a > 0.999) {
        fragColor = exact;
        rayMap = texelFetch(u_CurrentMap, cell, 0);
        return;
    }
    SampleGrid(gl_FragCoord.xy, fragColor, rayMap);
    vec2 uv;
    if (HistoryUv(uv)) {
        vec4 history = u_StableGrid ? texelFetch(u_History, pixel, 0) : SampleSkyHistory(u_History, uv);
        if (history.a > 0.999) {
            vec4 historyMap = u_StableGrid ? texelFetch(u_HistoryMap, pixel, 0) : SampleSkyVectorHistory(u_HistoryMap, uv);
            float retention = fragColor.a > 0.999 ? u_DetailRetention : 1.0;
            fragColor = mix(fragColor, history, retention);
            rayMap = mix(rayMap, historyMap, retention);
        }
    }
    fragColor = max(fragColor, vec4(0.0));
    if (fragColor.a > 0.999) fragColor.a = clamp(fragColor.a, 1.0, 2.0);
}
