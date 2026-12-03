#version 330

#moj_import <minecraft:globals.glsl>

in vec3 skyDirection;
in float vSkyTime;
in float vSkyMode;
out vec4 fragColor;

const float PI = 3.141592653589793;
const float TWO_PI = 6.283185307179586;

float uTime = 0.0;

// =========================================================
// 1. 通用无缝 3D 噪声与工具库
// =========================================================

float hash13(vec3 p) {
    p = fract(p * 0.1031);
    p += dot(p, p.zyx + 31.32);
    return fract((p.x + p.y) * p.z);
}

float hash11(float n) {
    return fract(sin(n) * 43758.5453123);
}

vec3 hash33(vec3 p) {
    p = fract(p * vec3(0.1031, 0.1030, 0.0973));
    p += dot(p, p.yxz + 33.33);
    return fract((p.xxy + p.yxx) * p.zyx) * 2.0 - 1.0;
}

float noise3D(vec3 p) {
    vec3 i = floor(p);
    vec3 f = fract(p);
    vec3 u = f * f * (3.0 - 2.0 * f);

    return mix(mix(mix(dot(hash33(i + vec3(0,0,0)), f - vec3(0,0,0)),
                       dot(hash33(i + vec3(1,0,0)), f - vec3(1,0,0)), u.x),
                   mix(dot(hash33(i + vec3(0,1,0)), f - vec3(0,1,0)),
                       dot(hash33(i + vec3(1,1,0)), f - vec3(1,1,0)), u.x), u.y),
               mix(mix(dot(hash33(i + vec3(0,0,1)), f - vec3(0,0,1)),
                       dot(hash33(i + vec3(1,0,1)), f - vec3(1,0,1)), u.x),
                   mix(dot(hash33(i + vec3(0,1,1)), f - vec3(0,1,1)),
                       dot(hash33(i + vec3(1,1,1)), f - vec3(1,1,1)), u.x), u.y), u.z);
}

float fbm3D(vec3 p) {
    float v = 0.0;
    float a = 0.55;
    mat3 rot = mat3(
        0.80,  0.60,  0.00,
       -0.60,  0.70,  0.30,
        0.18, -0.36,  0.92
    );
    for (int i = 0; i < 4; i++) {
        v += a * noise3D(p);
        p = rot * p * 2.05;
        a *= 0.48;
    }
    return v;
}

vec3 rotateAxis(vec3 p, vec3 axis, float angle) {
    return mix(dot(axis, p) * axis, p, cos(angle)) + cross(axis, p) * sin(angle);
}

float starField(vec3 dir, float scale, float size, float brightness, float seedOffset) {
    vec3 p = dir * scale;
    vec3 cellId = floor(p) + seedOffset;
    vec3 f = fract(p) - 0.5;

    float seed = hash13(cellId);
    vec3 jitter = hash33(cellId) * 0.45;
    float dist = length(f - jitter);

    float core = smoothstep(size, size * 0.12, dist);
    float halo = exp(-dist * (7.0 / size)) * 0.25;

    float present = smoothstep(0.65, 0.98, seed);
    float twinkle = 0.75 + 0.25 * sin(uTime * 2.4 + seed * 628.0);

    return (core + halo) * present * brightness * twinkle;
}

float shootingStar(vec3 dir, float periodSec, float seed) {
    float cycle = floor(uTime / periodSec + seed * 19.3);
    float localSec = mod(uTime + seed * 73.1, periodSec);

    float spawnChance = hash13(vec3(cycle, seed, 87.12));
    if (spawnChance < 0.55) return 0.0;

    float lifeSec = 0.75;
    if (localSec > lifeSec) return 0.0;

    float progress = localSec / lifeSec;

    vec3 startPos = normalize(hash33(vec3(cycle * 13.5, seed, 23.4)) * vec3(1.0, 0.5, 1.0) + vec3(0.0, 0.6, 0.0));
    vec3 shootDir = normalize(hash33(vec3(cycle * 7.1, seed * 3.3, 59.8)) - vec3(0.0, 0.4, 0.0));

    float speed = 0.7;
    vec3 head = normalize(startPos + shootDir * (progress * speed));
    vec3 tail = normalize(startPos + shootDir * (max(0.0, progress - 0.28) * speed));

    vec3 v = head - tail;
    float vLen = length(v);
    vec3 u = v / max(vLen, 0.001);
    float proj = clamp(dot(dir - tail, u), 0.0, vLen);
    vec3 closest = tail + u * proj;
    float dist = length(dir - closest);

    float trailFade = pow(proj / max(vLen, 0.001), 3.0);
    float glow = smoothstep(0.007, 0.0003, dist) * trailFade;
    float lifeFade = smoothstep(0.0, 0.15, progress) * smoothstep(1.0, 0.7, progress);

    return glow * lifeFade * 8.0;
}

vec3 renderMoon(vec3 dir, vec3 moonDir) {
    float dist = length(dir - moonDir);
    float moonRadius = 0.038;

    float moonMask = smoothstep(moonRadius, moonRadius - 0.002, dist);
    vec3 sunOffset = normalize(moonDir + vec3(0.035, 0.015, 0.0));
    float phase = smoothstep(0.0, 0.035, length(dir - sunOffset) - moonRadius * 0.95);
    vec3 moonBody = vec3(1.0, 0.98, 0.95) * moonMask * phase * 2.5;

    float halo = exp(-dist * 22.0) * 0.8 + exp(-dist * 4.5) * 0.25;
    vec3 moonHalo = vec3(0.45, 0.65, 0.95) * halo;

    return moonBody + moonHalo;
}

// =========================================================
// 模式 0: GALAXY (经典流动银河星空 - 100% 保持原汁原味)
// =========================================================

vec3 renderGalaxyMode(vec3 dir) {
    float timeSlow = uTime * 0.008;
    float flowTime = uTime * 0.08;

    vec3 zenithColor = vec3(0.006, 0.015, 0.045);
    vec3 horizonBlue = vec3(0.02, 0.06, 0.18);
    vec3 baseSky = mix(horizonBlue, zenithColor, smoothstep(0.0, 0.7, max(dir.y, 0.0)));

    vec3 warmDuskDir = normalize(vec3(0.75, 0.05, 0.4));
    float warmHorizonFactor = exp(-max(dir.y + 0.08, 0.0) * 7.0) * pow(max(0.0, dot(dir, warmDuskDir)), 2.0);
    vec3 warmHorizon = vec3(1.0, 0.42, 0.15) * warmHorizonFactor * 1.5;
    vec3 magentaHaze = vec3(0.5, 0.15, 0.35) * exp(-max(dir.y + 0.05, 0.0) * 6.0) * 0.4;

    vec3 galaxyPlaneNormal = normalize(vec3(-0.45, 0.78, 0.42));
    vec3 gDir = rotateAxis(dir, normalize(vec3(0.1, 1.0, 0.2)), timeSlow);
    float distToBand = abs(dot(gDir, galaxyPlaneNormal));

    float bandCore = exp(-pow(distToBand / 0.09, 2.0));
    float bandWide = exp(-pow(distToBand / 0.24, 2.0));

    vec3 flowCoord = gDir * 4.5 + vec3(flowTime * 0.25, flowTime * 0.12, -flowTime * 0.18);
    float structure1 = fbm3D(flowCoord);
    float structure2 = fbm3D(flowCoord * 2.2 + 8.1);
    float milkyWayStructure = structure1 * 0.65 + structure2 * 0.35;

    float darkDust = smoothstep(0.05, 0.55, fbm3D(gDir * 3.8 + vec3(12.0, 4.0, 1.0)));

    float milkyDensity = (bandCore * 1.2 + bandWide * 0.6) * (0.6 + 0.8 * milkyWayStructure);
    milkyDensity = max(0.0, milkyDensity - darkDust * bandCore * 0.75);

    vec3 colCore    = vec3(1.0, 0.92, 0.95);
    vec3 colMagenta = vec3(0.85, 0.32, 0.68);
    vec3 colDeepBlue= vec3(0.15, 0.45, 0.95);

    vec3 galaxyColor = mix(colDeepBlue, colMagenta, smoothstep(0.2, 0.8, bandCore));
    galaxyColor = mix(galaxyColor, colCore, smoothstep(0.6, 1.2, bandCore * milkyDensity));
    galaxyColor *= milkyDensity * 2.2;

    float microStars1 = starField(dir, 380.0, 0.12, 1.1, 19.0) * bandWide;
    float microStars2 = starField(dir, 620.0, 0.10, 0.8, 93.0) * bandCore;
    vec3 starDust = vec3(0.9, 0.85, 1.0) * (microStars1 + microStars2 * 1.5) * 1.8;

    float brightStars = starField(dir, 65.0, 0.26, 2.2, 0.0);
    float midStars    = starField(dir, 140.0, 0.18, 1.4, 71.0);
    float faintStars  = starField(dir, 260.0, 0.13, 0.9, 213.0);

    vec3 starColor = mix(vec3(0.75, 0.88, 1.0), vec3(1.0, 0.78, 0.5), hash13(dir * 18.0));
    starColor *= (brightStars + midStars + faintStars);

    vec3 moonDir = normalize(vec3(-0.45, 0.65, -0.6));
    vec3 moon = renderMoon(dir, moonDir);

    float meteors = shootingStar(dir, 7.5, 12.34) +
                    shootingStar(dir, 11.0, 87.65);
    vec3 meteorColor = vec3(0.9, 0.95, 1.0) * meteors;

    return baseSky + warmHorizon + magentaHaze + galaxyColor + starDust + starColor + moon + meteorColor;
}

// =========================================================
// 模式 1: NEBULA (原版完美恢复：创生超新星·紫罗兰深空旋涡)
// =========================================================

vec3 renderNebulaMode(vec3 dir) {
    float rotTime = uTime * 0.015;
    float flow = uTime * 0.05;

    vec3 deepCosmos = mix(vec3(0.002, 0.004, 0.012), vec3(0.015, 0.008, 0.035), smoothstep(-0.2, 0.8, dir.y));
    vec3 nDir = rotateAxis(dir, normalize(vec3(0.2, 0.9, -0.3)), rotTime);

    vec3 p = nDir * 2.2;
    vec3 q = vec3(fbm3D(p + vec3(flow * 0.2, flow * 0.1, 0.0)),
                  fbm3D(p + vec3(4.3, flow * 0.15, -flow * 0.1)),
                  fbm3D(p + vec3(-2.1, 3.7, flow * 0.2)));

    vec3 r = vec3(fbm3D(p + 2.5 * q + vec3(1.7, -9.2, flow * 0.1)),
                  fbm3D(p + 2.5 * q + vec3(8.3, 2.8, -flow * 0.15)),
                  fbm3D(p + 2.5 * q + vec3(-3.2, 1.5, flow * 0.08)));

    float nebulaDensity = fbm3D(p + 3.0 * r);
    nebulaDensity = smoothstep(0.15, 0.85, nebulaDensity);

    vec3 colCyan    = vec3(0.05, 0.85, 1.25);
    vec3 colMagenta = vec3(1.15, 0.18, 0.85);
    vec3 colViolet  = vec3(0.35, 0.08, 0.65);
    vec3 colCore    = vec3(1.30, 1.15, 0.95);

    vec3 nebulaColor = mix(colViolet, colMagenta, smoothstep(0.2, 0.6, nebulaDensity));
    nebulaColor = mix(nebulaColor, colCyan, smoothstep(0.4, 0.9, q.x + r.y * 0.5));
    nebulaColor = mix(nebulaColor, colCore, pow(nebulaDensity, 3.0));
    nebulaColor *= nebulaDensity * 2.4;

    vec3 corePos = normalize(vec3(0.3, 0.65, -0.65));
    float distCore = length(dir - corePos);
    vec3 dCore = abs(dir - corePos);
    float spikes = max(exp(-abs(dCore.x) * 350.0) * exp(-abs(dCore.y) * 25.0),
                       exp(-abs(dCore.y) * 350.0) * exp(-abs(dCore.x) * 25.0));
    float pulsar = exp(-distCore * 6.0) * 1.8 + exp(-distCore * 18.0) * 3.0 + spikes * 2.5;
    vec3 coreLight = vec3(1.1, 0.95, 0.8) * pulsar;

    float stars = starField(dir, 70.0, 0.24, 2.2, 33.0) +
                  starField(dir, 150.0, 0.18, 1.4, 91.0) +
                  starField(dir, 300.0, 0.12, 0.8, 182.0);
    vec3 starTint = mix(vec3(0.6, 0.9, 1.2), vec3(1.2, 0.85, 0.5), hash13(dir * 14.0));
    vec3 starLayer = starTint * stars * (0.8 + 0.8 * nebulaDensity);

    float meteors = shootingStar(dir, 6.0, 44.1);

    return deepCosmos + nebulaColor + coreLight + starLayer + vec3(0.8, 1.0, 1.2) * meteors;
}

// =========================================================
// 模式 2: ECLIPSE (黑日之蚀·流光神圣日冕)
// =========================================================

vec3 renderEclipseMode(vec3 dir) {
    float coronaTime = uTime * 0.12;

    vec3 deepVoid = mix(vec3(0.001, 0.002, 0.008), vec3(0.012, 0.015, 0.035), smoothstep(-0.2, 0.8, dir.y));
    vec3 sunCenter = normalize(vec3(0.0, 0.45, -0.89));
    float distToSun = length(dir - sunCenter);

    float moonRadius = 0.065;
    float eclipseMask = smoothstep(moonRadius - 0.0015, moonRadius + 0.002, distToSun);

    vec3 diff = dir - sunCenter;
    float angle = atan(diff.y, diff.x);

    float rayNoise = noise3D(vec3(cos(angle * 6.0) * 1.5, sin(angle * 6.0) * 1.5, coronaTime * 0.3));
    float rayFine  = noise3D(vec3(cos(angle * 18.0) * 3.0, sin(angle * 18.0) * 3.0, coronaTime * 0.6));
    float coronaRays = 0.6 + 0.25 * rayNoise + 0.15 * rayFine;

    float innerGlow = exp(-max(0.0, distToSun - moonRadius) * 22.0) * 2.8;
    float outerStreams = exp(-max(0.0, distToSun - moonRadius) * 4.5) * 1.2 * coronaRays;
    float wideHaze = exp(-distToSun * 1.8) * 0.4;

    float prominenceNoise = noise3D(vec3(cos(angle * 12.0) * 4.0, sin(angle * 12.0) * 4.0, coronaTime * 0.8));
    float prominence = exp(-abs(distToSun - moonRadius * 1.02) * 280.0) * prominenceNoise * 4.0;
    vec3 colProminence = vec3(1.5, 0.15, 0.08) * prominence;

    vec3 colCoronaInner = vec3(1.3, 1.2, 1.0);
    vec3 colCoronaOuter = vec3(1.1, 0.75, 0.35);
    vec3 coronaColor = (colCoronaInner * innerGlow + colCoronaOuter * outerStreams + vec3(0.2, 0.4, 0.8) * wideHaze);

    vec3 blackSun = (coronaColor + colProminence) * eclipseMask;

    float stars = starField(dir, 75.0, 0.22, 2.0, 19.0) +
                  starField(dir, 180.0, 0.15, 1.2, 97.0);
    vec3 starLayer = vec3(0.85, 0.95, 1.1) * stars * (0.3 + 0.7 * smoothstep(0.1, 0.5, distToSun));

    float meteors = shootingStar(dir, 5.0, 21.5);
    vec3 meteorColor = vec3(1.2, 0.95, 0.6) * meteors;

    return deepVoid + blackSun + starLayer + meteorColor;
}

// =========================================================
// 模式 3: BLACKHOLE (你代码里完全好用的黑洞！100% 保持原样)
// =========================================================

vec4 raymarchClassicDisk(vec3 ray, vec3 zeroPos, float t, float bhSize) {
    vec3 pos = zeroPos;
    float lengthPos = length(pos.xz);
    float dist = min(1.0, lengthPos * (1.0 / bhSize) * 0.5) * bhSize * 0.4 * (1.0 / 14.0) / max(abs(ray.y), 0.001);
    pos += dist * 7.0 * ray;

    // 相对论多普勒红移 / 蓝移
    vec2 deltaPos = normalize(vec2(-zeroPos.z * 0.01 + zeroPos.x, zeroPos.x * 0.01 + zeroPos.z) - zeroPos.xz);
    float parallel = dot(ray.xz, deltaPos) / max(sqrt(lengthPos), 0.001) * 0.5;
    float redShift = clamp(pow(parallel + 0.3, 2.0), 0.0, 1.0);

    float disMix = clamp((lengthPos - bhSize * 1.8) * (1.0 / bhSize) * 0.28, 0.0, 1.0);
    vec3 insideCol = mix(vec3(1.0, 0.85, 0.3), vec3(0.55, 0.15, 0.02) * 0.2, disMix);
    insideCol *= mix(vec3(0.4, 0.2, 0.1), vec3(1.4, 2.2, 3.8), redShift) * 1.25;

    vec4 o = vec4(0.0);
    float rot = t * 0.75;

    for (float i = 0.0; i < 14.0; i += 1.0) {
        pos -= dist * ray;
        float intensity = clamp(1.0 - abs((i - 0.8) * (1.0 / 14.0) * 2.0), 0.0, 1.0);
        float lp = length(pos.xz);
        float distMult = clamp((lp - bhSize * 0.78) * (1.0 / bhSize) * 1.6, 0.0, 1.0);
        distMult *= clamp((bhSize * 9.0 - lp) * (1.0 / bhSize) * 0.22, 0.0, 1.0);
        distMult *= distMult;

        float u = lp + t * bhSize * 0.22 + intensity * bhSize * 0.14;
        vec2 xy = vec2(-pos.z * sin(rot) + pos.x * cos(rot), pos.x * sin(rot) + pos.z * cos(rot));
        float angle = 0.03 * atan(abs(xy.x / max(xy.y, 0.0001)));

        float n = noise3D(vec3(angle * 45.0, u * 3.8, i * 0.5));
        float alpha = clamp(n * (intensity + n) * 7.5 * dist * distMult, 0.0, 1.0);
        vec3 col = 2.0 * mix(vec3(0.35, 0.2, 0.12) * insideCol, insideCol, min(1.0, intensity * 2.0));
        o = clamp(vec4(col * alpha + o.rgb * (1.0 - alpha), o.a * (1.0 - alpha) + alpha), vec4(0.0), vec4(1.0));

        lp *= (1.0 / bhSize);
        o.rgb += (redShift * redShift + 0.1) * (intensity + 0.5) * (1.0 / 14.0) * 55.0 * distMult / max(lp * lp, 0.01);
    }
    return o;
}

vec3 renderClassicBlackHole(vec3 dir, float t) {
    vec3 ray = normalize(dir);
    ray = rotateAxis(ray, vec3(1.0, 0.0, 0.0), 0.38);
    ray = rotateAxis(ray, vec3(0.0, 1.0, 0.0), 0.15);

    vec3 pos = vec3(0.0, 0.07, -3.6);
    float bhSize = 0.42;

    vec4 col = vec4(0.0);
    vec4 glow = vec4(0.0);
    vec3 finalColor = vec3(0.0);

    for (int disks = 0; disks < 20; disks++) {
        for (int h = 0; h < 5; h++) {
            float dotpos = dot(pos, pos);
            float invDist = inversesqrt(max(dotpos, 0.0001));
            float centDist = dotpos * invDist;
            float stepDist = 0.92 * abs(pos.y / max(abs(ray.y), 0.001));
            stepDist = min(stepDist, min(centDist * 0.5, centDist * 0.1 + 0.05 * centDist * centDist * (1.0 / bhSize)));

            float bendForce = stepDist * invDist * invDist * bhSize * 0.62;
            ray = normalize(ray - (bendForce * invDist) * pos);
            pos += stepDist * ray;

            glow += vec4(1.25, 1.1, 0.95, 1.0) * (0.012 * stepDist * invDist * invDist * invDist * clamp(centDist * 2.0 - 1.1, 0.0, 1.0));
        }

        float dist2 = length(pos);
        if (dist2 < bhSize * 0.22) {
            // 被黑洞视界彻底吞噬：纯黑核心！
            finalColor = vec3(0.0);
            break;
        } else if (dist2 > bhSize * 30.0) {
            // 光线逃逸采样深空背景
            vec3 bgStars = vec3(0.85, 0.92, 1.1) * starField(ray, 95.0, 0.2, 1.5, 9.0);
            finalColor = col.rgb * col.a + bgStars * (1.0 - col.a) + glow.rgb * (1.0 - col.a);
            break;
        } else if (abs(pos.y) <= bhSize * 0.005) {
            // 穿透开普勒吸积盘
            vec4 diskCol = raymarchClassicDisk(ray, pos, t, bhSize);
            pos.y = 0.0;
            pos += abs(bhSize * 0.002 / max(abs(ray.y), 0.001)) * ray;
            col = vec4(diskCol.rgb * (1.0 - col.a) + col.rgb, col.a + diskCol.a * (1.0 - col.a));
        }
    }

    return finalColor;
}

// =========================================================
// 5. 电影级 ACES 胶片色调映射与主入口
// =========================================================

vec3 ACESFilm(vec3 x) {
    float a = 2.51;
    float b = 0.03;
    float c = 2.43;
    float d = 0.59;
    float e = 0.14;
    return clamp((x * (a * x + b)) / (x * (c * x + d) + e), 0.0, 1.0);
}

void main() {
    vec3 dir = normalize(skyDirection);
    int mode = int(vSkyMode + 0.5);

    // 绑定物理时间
    uTime = vSkyTime;

    vec3 col;
    if (mode == 1) {
        // 模式 1: 创生超新星·深空星云 (原版完美恢复！)
        col = renderNebulaMode(dir);
    } else if (mode == 2) {
        // 模式 2: 黑日之蚀·流光神圣日冕 (ECLIPSE)
        col = renderEclipseMode(dir);
    } else if (mode == 3) {
        // 模式 3: 星际穿越经典黑洞 (BLACKHOLE - 100% 保持你认可的好代码！)
        col = renderClassicBlackHole(dir, uTime);
    } else {
        // 模式 0: 完全原汁原味经典流动银河 (GALAXY)
        col = renderGalaxyMode(dir);
    }

    col = ACESFilm(col * 1.25);
    fragColor = vec4(col, 1.0);
}