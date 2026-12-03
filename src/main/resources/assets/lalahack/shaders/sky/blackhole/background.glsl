uniform float u_StarPixelAngle;
uniform float u_StarFieldHeight;

vec4 hash43x(vec3 p) {
    uvec3 x = uvec3(ivec3(p));
    x = 1103515245U*((x.xyz >> 1U)^(x.yzx));
    uint h = 1103515245U*((x.x^x.z)^(x.y>>3U));
    uvec4 rz = uvec4(h, h*16807U, h*48271U, h*69621U);
    return vec4((rz >> 1) & uvec4(0x7fffffffU))/float(0x7fffffff);
}
vec3 FilteredStars(vec3 p, float pixelAngle) {
    vec3 col = vec3(0); float rad = .087*(u_StarFieldHeight > 0.0 ? u_StarFieldHeight : iResolution.y); float dens = 0.15; float id = 0.; float z = 1.;
    for (float i = 0.; i < 5.; i++) {
        p *= mat3(0.86564, -0.28535, 0.41140, 0.50033, 0.46255, -0.73193, 0.01856, 0.83942, 0.54317);
        vec3 q = abs(p); vec3 p2 = p/max(q.x, max(q.y,q.z)); p2 *= rad;
        vec3 ip = floor(p2 + 1e-5); vec3 fp = fract(p2 + 1e-5);
        vec4 rand = hash43x(ip*283.1); vec3 q2 = abs(p2);
        vec3 pl = 1.0- step(max(q2.x, max(q2.y, q2.z)), q2);
        vec3 pp = fp - ((rand.xyz-0.5)*.6 + 0.5)*pl;
        float pr = length(ip) - rad;
        if (rand.w > (dens - dens*pr*0.035)) pp += 1e6;
        float starWidth = pow(fract(rand.w*172.1), 32.) + .25;
        float d = dot(pp, pp) / starWidth;
        float footprint = rad * pixelAngle / max(q.x, max(q.y, q.z));
        float variance = footprint * footprint / (12.0 * starWidth);
        float radius = 0.025 + variance;
        float energy = (radius * radius) / (0.025 * 0.025);
        float bri = dot(rand.xyz*(1.-pl),vec3(1));
        id = fract(rand.w*101.);
        col += bri*z*.00009*energy/pow(d + radius, 3.0)*(mix(vec3(1.0,0.45,0.1),vec3(0.75,0.85,1.), id)*0.6+0.4);
        rad = floor(rad*1.08); dens *= 1.45; z *= 0.6; p = p.yxz;
    }
    return col;
}
vec3 stars(vec3 p) {
    return FilteredStars(p, u_StarPixelAngle);
}
#include "rain.glsl"

vec3 KelvinToRgb(float Kelvin) {
    if (Kelvin < 400.01) return vec3(0.0);
    float Teff = (Kelvin - 6500.0) / (6500.0 * Kelvin * 2.2);
    vec3 RgbColor = vec3(exp(2.05539304e4 * Teff), exp(2.63463675e4 * Teff), exp(3.30145739e4 * Teff));
    float BrightnessScale = 1.0 / max(max(1.5 * RgbColor.r, RgbColor.g), RgbColor.b);
    if (Kelvin < 1000.0) BrightnessScale *= (Kelvin - 400.0) / 600.0;
    return RgbColor * BrightnessScale;
}

vec3 WavelengthToRgb(float wavelength) {
    vec3 color = vec3(0.0);
    if (wavelength <= 380.0 ) { color.r = 1.0; color.g = 0.0; color.b = 1.0; }
    else if (wavelength < 440.0) { color.r = -(wavelength - 440.0) / 60.0; color.g = 0.0; color.b = 1.0; }
    else if (wavelength < 490.0) { color.r = 0.0; color.g = (wavelength - 440.0) / 50.0; color.b = 1.0; }
    else if (wavelength < 510.0) { color.r = 0.0; color.g = 1.0; color.b = -(wavelength - 510.0) / 20.0; }
    else if (wavelength < 580.0) { color.r = (wavelength - 510.0) / 70.0; color.g = 1.0; color.b = 0.0; }
    else if (wavelength < 645.0) { color.r = 1.0; color.g = -(wavelength - 645.0) / 65.0; color.b = 0.0; }
    else { color.r = 1.0; color.g = 0.0; color.b = 0.0; }

    float factor = 0.3;
    if (wavelength >= 380.0 && wavelength < 420.0) factor = 0.3 + 0.7 * (wavelength - 380.0) / 40.0;
    else if (wavelength >= 420.0 && wavelength < 645.0) factor = 1.0;
    else if (wavelength >= 645.0 && wavelength <= 750.0) factor = 0.3 + 0.7 * (750.0 - wavelength) / 105.0;
    return color * factor / pow(color.r * color.r + 2.25 * color.g * color.g + 0.36 * color.b * color.b, 0.5) * (0.1 * (color.r + color.g + color.b) + 0.9);
}

vec4 ShiftBackground(vec4 Backcolor, float Shift) {
    vec3 Rcolor = Backcolor.r * 1.0 * WavelengthToRgb(max(453.0, 645.0 / Shift));
    vec3 Gcolor = Backcolor.g * 1.5 * WavelengthToRgb(max(416.0, 510.0 / Shift));
    vec3 Bcolor = Backcolor.b * 0.6 * WavelengthToRgb(max(380.0, 440.0 / Shift));
    vec3 Scolor = Rcolor + Gcolor + Bcolor;
    float OStrength = 0.3 * Backcolor.r + 0.6 * Backcolor.g + 0.1 * Backcolor.b;
    float RStrength = 0.3 * Scolor.r + 0.6 * Scolor.g + 0.1 * Scolor.b;
    Scolor *= OStrength / max(RStrength, 0.001);

    return iBackgroundBrightmut * vec4(Scolor, Backcolor.a) * pow(Shift, 4.0);
}

vec4 SampleBackground(vec3 Dir, float Shift, float Status) {
    bool alternate = (iBlackHoleMassSol < 0.0) != (mod(round(Status), 3.0) == 2.0);
    vec3 color = alternate ? rain(vec3(0.0), Dir, iTime+1.0) : stars(Dir);
    return ShiftBackground(vec4(color, 1.0), Shift);
}

vec4 ApplyToneMapping(vec4 Result,float shift) {
    float RedFactor   = 3.0 * Result.r / (Result.r + Result.b + Result.g + 1e-6);
    float BlueFactor  = 3.0 * Result.b / (Result.r + Result.b + Result.g + 1e-6);
    float GreenFactor = 3.0 * Result.g / (Result.r + Result.b + Result.g + 1e-6);
    float BloomMax    = max(8.0, shift) + log(max(shift - 8.0 + 1.0, 1.0));
    vec4 Mapped;
    Mapped.r = min(-4.0 * log(1.0 - pow(clamp(Result.r, 0.0, 0.999), 2.2)), BloomMax * RedFactor);
    Mapped.g = min(-4.0 * log(1.0 - pow(clamp(Result.g, 0.0, 0.999), 2.2)), BloomMax * GreenFactor);
    Mapped.b = min(-4.0 * log(1.0 - pow(clamp(Result.b, 0.0, 0.999), 2.2)), BloomMax * BlueFactor);
    Mapped.a = min(-4.0 * log(1.0 - pow(clamp(Result.a, 0.0, 0.999), 2.2)), 4.0);
    return Mapped;
}
