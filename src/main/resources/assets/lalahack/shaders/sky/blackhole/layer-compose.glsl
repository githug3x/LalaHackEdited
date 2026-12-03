uniform samplerCube u_LensCube;
uniform samplerCube u_StarCube;
#define iTime 0.0
#include "parameters.glsl"
#include "noise.glsl"
#include "background.glsl"
#include "orientation.glsl"
#include "star-filter.glsl"

vec3 ComposeSkyLayers(vec3 worldDirection, vec4 disk, vec4 residual) {
    vec4 base = textureLod(u_LensCube, BlackHoleSceneDirection(worldDirection), 0.0);
    bool valid = disk.a > 0.999;
    vec3 escape = base.xyz + (valid ? residual.xyz : vec3(0.0));
    float shift = valid ? residual.w : base.w;
    float opacity = valid ? clamp(disk.a - 1.0, 0.0, 1.0) : 0.0;
    vec3 direction = length(escape) > 0.1 ? normalize(escape) : BlackHoleSceneDirection(worldDirection);
    vec3 dx = dFdx(direction);
    vec3 dy = dFdy(direction);
    vec3 filterX = dx * 1.25;
    vec3 filterY = dy * 1.25;
    vec3 light = textureGrad(u_StarCube, direction + 0.25 * (dx + dy), filterX, filterY).rgb;
    light += textureGrad(u_StarCube, direction + 0.25 * (dx - dy), filterX, filterY).rgb;
    light += textureGrad(u_StarCube, direction + 0.25 * (dy - dx), filterX, filterY).rgb;
    light += textureGrad(u_StarCube, direction - 0.25 * (dx + dy), filterX, filterY).rgb;
    vec3 background = DecodeStarLight(light * 0.25);
    float footprint = max(length(dx), length(dy));
    float magnification = 1.0 - smoothstep(0.00035, 0.0008, footprint);
    if (magnification > 0.0) background = mix(background, FilteredStars(direction, footprint), magnification);
    background = ShiftBackground(vec4(background, 1.0), max(shift, 0.5)).rgb;
    background *= smoothstep(0.1, 0.4, shift) * step(0.1, length(escape));
    vec3 transmittance = pow(vec3(1.0 - opacity), vec3(1.0, 1.6, 2.5));
    vec3 color = (valid ? disk.rgb : vec3(0.0)) + 0.9999 * background * transmittance;
    return ApplyToneMapping(vec4(max(color, vec3(0.0)), 1.0), max(shift, 0.0)).rgb;
}
