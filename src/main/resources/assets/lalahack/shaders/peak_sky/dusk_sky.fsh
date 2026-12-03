#version 150



uniform sampler2D DiffuseSampler;
uniform vec2 u_Resolution;
uniform float u_Time;
uniform float u_RealTime;
uniform vec3 u_Forward;
uniform vec3 u_Up;
uniform vec3 u_Left;
uniform float u_Focal;
uniform float u_Mix;
uniform vec3 u_Tint;
uniform float u_SkyMode;

in vec2 texCoord;
out vec4 fragColor;

float hash13(vec3 p) {
    p = fract(p * 0.1031);
    p += dot(p, p.zyx + 31.32);
    return fract((p.x + p.y) * p.z);
}

float hash11(float p) {
    return fract(sin(p * 127.1 + 311.7) * 43758.5453123);
}

float noise3(vec3 p) {
    vec3 i = floor(p);
    vec3 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float n000 = hash13(i);
    float n100 = hash13(i + vec3(1.0, 0.0, 0.0));
    float n010 = hash13(i + vec3(0.0, 1.0, 0.0));
    float n110 = hash13(i + vec3(1.0, 1.0, 0.0));
    float n001 = hash13(i + vec3(0.0, 0.0, 1.0));
    float n101 = hash13(i + vec3(1.0, 0.0, 1.0));
    float n011 = hash13(i + vec3(0.0, 1.0, 1.0));
    float n111 = hash13(i + vec3(1.0, 1.0, 1.0));
    return mix(mix(mix(n000, n100, f.x), mix(n010, n110, f.x), f.y),
               mix(mix(n001, n101, f.x), mix(n011, n111, f.x), f.y), f.z);
}

float fbm3(vec3 p) {
    float value = noise3(p) * 0.55;
    p = p * 2.03 + vec3(1.7, 9.2, 2.4);
    value += noise3(p) * 0.28;
    p = p * 2.01 + vec3(8.3, 2.8, 5.1);
    value += noise3(p) * 0.17;
    return value;
}

void main() {
    vec2 resolution = max(u_Resolution, vec2(1.0));
    vec2 screen = (gl_FragCoord.xy * 2.0 - resolution) / resolution.y;
    vec3 ray = normalize(u_Forward * max(u_Focal, 0.05)
                       - u_Left * screen.x
                       + u_Up * screen.y);
    vec4 originalSample = texture(DiffuseSampler, texCoord);
    vec3 original = originalSample.rgb;

    // A dark storm front with a low ember-red horizon.  The brighter region is
    // fixed in world space, so turning the camera never drags the sunset along.
    float elevation = clamp(ray.y * 0.5 + 0.5, 0.0, 1.0);
    vec3 horizonColor = vec3(0.23, 0.018, 0.020);
    vec3 upperColor = vec3(0.012, 0.012, 0.032);
    vec3 sky = mix(horizonColor, upperColor, smoothstep(0.40, 0.88, elevation));

    // The sun is almost hidden by the storm: it is an orange glow behind the
    // clouds rather than a bright white disc.
    vec3 sunDirection = normalize(vec3(-0.48, 0.055, 0.88));
    float sunDot = max(dot(ray, sunDirection), 0.0);
    float sunGlow = pow(sunDot, 18.0);
    sky += vec3(0.82, 0.19, 0.025) * sunGlow * 0.48;

    // Layered, high-contrast cumulonimbus clouds. Two independently warped
    // fields keep the silhouettes broad while preserving the fiery detail in
    // the reference image. They drift slowly without changing with view angle.
    vec3 drift = vec3(u_Time * 0.0042, 0.0, u_Time * 0.0017);
    vec3 cloudDomain = ray * 3.65 + drift;
    float warp = fbm3(cloudDomain * 0.73 + vec3(7.1, -3.8, 2.6));
    float broad = fbm3(cloudDomain + vec3(warp * 1.18, -warp * 0.52, warp * 0.76));
    float detail = fbm3(cloudDomain * 2.15 + vec3(-5.2, 8.4, 1.7));
    float cloudField = broad * 0.72 + detail * 0.28;
    float skyBand = smoothstep(-0.20, 0.015, ray.y);
    float cloudMask = smoothstep(0.38, 0.61, cloudField) * skyBand;
    float cloudBody = smoothstep(0.44, 0.73, cloudField);

    float warmCore = pow(sunDot, 4.0) * (1.0 - smoothstep(0.62, 0.90, elevation));
    float underside = 1.0 - smoothstep(0.47, 0.73, cloudField);
    vec3 cloudShadow = vec3(0.018, 0.012, 0.025);
    vec3 cloudRed = vec3(0.42, 0.045, 0.020);
    vec3 cloudOrange = vec3(1.00, 0.28, 0.045);
    vec3 cloudColor = mix(cloudShadow, cloudRed, underside * 0.72 + sunGlow * 0.22);
    cloudColor = mix(cloudColor, cloudOrange, warmCore * (0.42 + detail * 0.58));
    cloudColor += vec3(0.40, 0.075, 0.012) * cloudBody * sunGlow * 0.40;
    sky = mix(sky, cloudColor, cloudMask * 0.96);

    // Rare lightning. Time is deliberately unscaled by SkySpeed: every
    // seven-second window has only a 32% chance to contain a short multi-pulse
    // strike, producing irregular flashes roughly every 15-30 seconds.
    float strikeSlot = floor(u_RealTime / 7.0);
    float strikeLocal = mod(u_RealTime, 7.0);
    float strikeSeed = hash11(strikeSlot + 19.0);
    float strikeGate = step(0.68, strikeSeed);
    float pulseA = 1.0 - smoothstep(0.015, 0.105, abs(strikeLocal - 0.10));
    float pulseB = 1.0 - smoothstep(0.012, 0.075, abs(strikeLocal - 0.27));
    float flash = strikeGate * max(pulseA, pulseB * 0.72);

    // Uniform across the whole draw: skip bolt trigonometry/noise/exponentials
    // outside the brief flash, without changing the clouds or strike timing.
    if (flash > 0.0) {
        float longitude = atan(ray.z, ray.x);
        float latitude = asin(clamp(ray.y, -1.0, 1.0));
        float boltCenter = mix(-2.35, 2.35, hash11(strikeSlot + 43.0));
        float boltTop = mix(0.54, 0.92, hash11(strikeSlot + 71.0));
        float boltBottom = mix(-0.03, 0.18, hash11(strikeSlot + 97.0));
        float boltT = clamp((latitude - boltBottom) / max(boltTop - boltBottom, 0.01), 0.0, 1.0);
        float segment = floor(boltT * 18.0);
        float segmentMix = smoothstep(0.0, 1.0, fract(boltT * 18.0));
        float jagA = hash11(segment + strikeSlot * 37.0) - 0.5;
        float jagB = hash11(segment + 1.0 + strikeSlot * 37.0) - 0.5;
        float jag = mix(jagA, jagB, segmentMix) * 0.095;
        float boltX = boltCenter + jag + sin(boltT * 21.0 + strikeSeed * 9.0) * 0.018;
        float angleDistance = abs(mod(longitude - boltX + 3.14159265, 6.28318530) - 3.14159265);
        float boltWidth = mix(0.0080, 0.0022, boltT);
        float bolt = exp(-pow(angleDistance / boltWidth, 2.0));
        bolt *= step(boltBottom, latitude) * step(latitude, boltTop) * flash;

        // The bolt lights the surrounding cloud for a split second before the
        // weaker full-sky flash fades, matching a cloud-to-cloud dusk strike.
        float localGlow = exp(-angleDistance * 18.0)
                        * step(boltBottom - 0.08, latitude)
                        * step(latitude, boltTop + 0.08) * flash;
        sky += vec3(0.66, 0.72, 0.88) * localGlow * (0.22 + cloudMask * 0.55);
        sky += vec3(1.00, 0.91, 0.67) * bolt * 1.85;
        sky += vec3(0.20, 0.16, 0.22) * flash * 0.08;
    }

    sky *= clamp(u_Tint, vec3(0.18), vec3(1.30));
    sky = sky / (sky + vec3(0.90));
    vec3 result = mix(original, sky, clamp(u_Mix, 0.0, 1.0));
    float outputAlpha = mix(originalSample.a * clamp(u_Mix, 0.0, 1.0), 1.0,
                            step(0.5, u_SkyMode));
    fragColor = vec4(result, outputAlpha);
}
