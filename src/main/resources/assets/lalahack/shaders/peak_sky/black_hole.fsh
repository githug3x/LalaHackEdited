#version 150



uniform sampler2D DiffuseSampler;
uniform vec2 u_Resolution;
uniform float u_Time;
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

float noise3(vec3 p) {
    vec3 i = floor(p);
    vec3 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float n000 = hash13(i + vec3(0.0, 0.0, 0.0));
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
    float value = 0.0;
    value += noise3(p) * 0.57;
    p = p * 2.03 + vec3(1.7, 9.2, 2.4);
    value += noise3(p) * 0.28;
    p = p * 2.01 + vec3(8.3, 2.8, 5.1);
    value += noise3(p) * 0.15;
    return value;
}

float stars(vec3 dir) {
    vec3 fineCell = floor(dir * 470.0);
    vec3 brightCell = floor(dir * 151.0 + 19.0);
    float fine = pow(max(0.0, (hash13(fineCell) - 0.996) / 0.004), 8.0);
    float bright = pow(max(0.0, (hash13(brightCell) - 0.9985) / 0.0015), 5.0);
    float twinkle = 0.90 + 0.10 * sin(u_Time * 0.30 + hash13(fineCell + 8.0) * 40.0);
    return fine * twinkle + bright * 1.35;
}

// Procedural world-space cloud clusters shared by the background and inflow.
vec4 nebulaCloud(vec3 dir) {
    vec3 domain = dir * 2.65;
    float broad = fbm3(domain + vec3(2.4, -1.1, 4.7));
    float detail = noise3(domain * 3.60 + vec3(-5.2, 3.6, 1.3));
    float breakup = noise3(domain * 1.45 + vec3(7.1, -3.2, 5.8));
    float shape = broad * 0.80 + detail * 0.20;

    // Low thresholds form broad sheet-like patches across the whole sphere;
    // detail/breakup carve cloud-like holes and dense irregular cores.
    float sheet = smoothstep(0.30, 0.61, shape);
    float core = smoothstep(0.52, 0.76, shape);
    float structure = clamp(sheet * (0.72 + breakup * 0.38) + core * 0.24, 0.0, 1.0);
    // A low continuous veil prevents empty noise cells from being stretched into
    // black radial spokes when the whole sphere converges on the event horizon.
    float body = mix(0.12, 1.0, structure);

    vec3 violet = vec3(0.20, 0.035, 0.42);
    vec3 magenta = vec3(0.52, 0.055, 0.34);
    vec3 blue = vec3(0.045, 0.16, 0.44);
    vec3 color = mix(violet, magenta, detail);
    color = mix(color, blue, smoothstep(0.56, 0.82, broad));
    color *= body * 0.72 + core * 0.38;
    return vec4(color, body);
}

vec3 rayAt(vec3 centre, vec3 right, vec3 up, float radius, float angle) {
    return normalize(centre * cos(radius)
            + (right * cos(angle) + up * sin(angle)) * sin(radius));
}

void main() {
    vec2 resolution = max(u_Resolution, vec2(1.0));
    vec2 screen = (gl_FragCoord.xy * 2.0 - resolution) / resolution.y;
    vec3 ray = normalize(u_Forward * max(u_Focal, 0.05)
                       - u_Left * screen.x
                       + u_Up * screen.y);

    vec4 originalSample = texture(DiffuseSampler, texCoord);
    vec3 original = originalSample.rgb;
    float horizon = clamp(ray.y * 0.5 + 0.5, 0.0, 1.0);
    vec3 sky = mix(vec3(0.008, 0.002, 0.018), vec3(0.001, 0.003, 0.012), horizon);

    // A fixed world direction, so the object behaves like vanilla sun/moon.
    vec3 holeDirection = normalize(vec3(-0.48, 0.36, 1.0));
    vec3 right = normalize(cross(vec3(0.0, 1.0, 0.0), holeDirection));
    vec3 up = normalize(cross(holeDirection, right));
    float angularDistance = acos(clamp(dot(ray, holeDirection), -1.0, 1.0));
    vec2 tangent = vec2(dot(ray, right), dot(ray, up));
    float tangentLength = length(tangent);
    float angle = atan(tangent.y, tangent.x);
    float radius = angularDistance;

    // Advect the complete celestial nebula field towards the black hole. A pixel
    // samples a point progressively farther away from the hole, therefore each
    // cloud feature moves towards a smaller visible radius as time advances.
    // rayAt is exactly periodic over 2*PI, so wrapping the travel phase continuously
    // replenishes clouds from the far sky after older clouds cross the horizon.
    const float PI = 3.14159265;
    const float TWO_PI = 6.28318531;
    float globalTravel = mod(u_Time * 0.012, TWO_PI);
    float gravityReach = pow(clamp(1.0 - radius / PI, 0.0, 1.0), 1.4);
    float globalSourceRadius = radius + globalTravel + gravityReach * 0.12;
    vec3 flowingRay = rayAt(holeDirection, right, up, globalSourceRadius, angle);

    // Broad patchy nebula clouds still fill the complete celestial sphere, but
    // now every cluster participates in the same world-space inward flow. Three
    // decorrelated layers fill one another's sparse cells, avoiding repeated dark
    // wedges while preserving broad cloudy structure.
    vec4 global0 = nebulaCloud(flowingRay);
    vec4 global1 = nebulaCloud(rayAt(holeDirection, right, up,
            globalSourceRadius + 0.37, angle + 2.0943951));
    vec4 global2 = nebulaCloud(rayAt(holeDirection, right, up,
            globalSourceRadius + 0.73, angle - 2.0943951));
    vec3 globalColor = global0.rgb * 0.64 + global1.rgb * 0.27 + global2.rgb * 0.24;
    float globalDensity = 1.0 - (1.0 - global0.a)
            * (1.0 - global1.a * 0.74) * (1.0 - global2.a * 0.68);
    vec4 globalCloud = vec4(globalColor, globalDensity);
    sky += globalCloud.rgb * 0.94;
    sky += vec3(0.58, 0.70, 1.0) * stars(ray) * (0.48 + 0.22 * (1.0 - globalCloud.a));

    if (angularDistance < 1.16) {
        vec2 q = tangent * (angularDistance / max(tangentLength, 0.00001));
        radius = length(q);

        // Continue the exact same all-sky flow into the gravity well, then sample
        // a short outward wake to stretch the approaching cloud instead of turning
        // it into a separate ring or particle effect.
        float influence = 1.0 - smoothstep(0.14, 1.10, radius);
        float pull = influence * influence;
        float sourceRadius0 = radius + globalTravel + gravityReach * 0.12 + 0.16 * pull;
        float sourceRadius1 = sourceRadius0 + 0.070;
        float sourceRadius2 = sourceRadius0 + 0.140;
        vec4 cloud0 = nebulaCloud(rayAt(holeDirection, right, up, sourceRadius0, angle));
        vec4 cloud1 = nebulaCloud(rayAt(holeDirection, right, up,
                sourceRadius1, angle + 2.0943951));
        vec4 cloud2 = nebulaCloud(rayAt(holeDirection, right, up,
                sourceRadius2, angle - 2.0943951));
        vec3 stretchedColor = max(cloud0.rgb, max(cloud1.rgb, cloud2.rgb)) * 0.72
                            + (cloud0.rgb + cloud1.rgb + cloud2.rgb) * 0.12;
        float stretchedDensity = max(cloud0.a, max(cloud1.a, cloud2.a));
        vec4 inflow = vec4(stretchedColor, stretchedDensity);

        // Keep broad, cloudy chunks. No angular sine bands and no logarithmic
        // spiral are used here, which removes the old vortex/hair appearance.
        float clump = smoothstep(0.12, 0.78, inflow.a);
        float flowZone = (1.0 - smoothstep(0.12, 1.04, radius))
                       * smoothstep(0.105, 0.24, radius);
        float softPull = flowZone * (0.40 + 0.60 * clump);
        sky = mix(sky, inflow.rgb * 1.34, softPull * 0.82);
        sky += inflow.rgb * clump * flowZone * 0.46;

        // Broad gravitational dimming and one clean event-horizon sphere.
        float gravityShade = (1.0 - smoothstep(0.10, 0.37, radius))
                           * smoothstep(0.095, 0.16, radius);
        sky *= 1.0 - gravityShade * 0.52;
        float sphere = 1.0 - smoothstep(0.082, 0.112, radius);
        float softRim = smoothstep(0.075, 0.105, radius)
                      * (1.0 - smoothstep(0.105, 0.16, radius));
        sky += vec3(0.16, 0.025, 0.24) * softRim * 0.30;
        sky = mix(sky, vec3(0.0), sphere);
    }

    sky *= clamp(u_Tint, vec3(0.15), vec3(1.35));
    sky = sky / (sky + vec3(0.82));
    vec3 result = mix(original, sky, clamp(u_Mix, 0.0, 1.0));
    float outputAlpha = mix(originalSample.a * clamp(u_Mix, 0.0, 1.0), 1.0,
                            step(0.5, u_SkyMode));
    fragColor = vec4(result, outputAlpha);
}
