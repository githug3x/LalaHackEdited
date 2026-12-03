#version 150

uniform sampler2D DiffuseSampler;
in vec2 texCoord;
in vec2 oneTexel;
out vec4 fragColor;
uniform int quality;
uniform int overlay;
uniform vec2 InSize;

uniform float alpha0;
uniform float alpha1;
uniform float alpha2;

uniform vec2 resolution;
uniform float time;
uniform int oct;


uniform float factor;
uniform float moreGradient;


float random(vec2 pos) {
    return fract(sin(dot(pos.xy, vec2(12.9898, 78.233))) * 43758.5453123);
}

float noise(vec2 pos) {
    vec2 i = floor(pos);
    vec2 f = fract(pos);
    float a = random(i + vec2(0.0, 0.0));
    float b = random(i + vec2(1.0, 0.0));
    float c = random(i + vec2(0.0, 1.0));
    float d = random(i + vec2(1.0, 1.0));
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(a, b, u.x) + (c - a) * u.y * (1.0 - u.x) + (d - b) * u.x * u.y;
}

float fbm(vec2 pos) {
    float v = 0.0;
    float a = 0.5;
    mat2 rot = mat2(cos(0.1), sin(0.5), -sin(0.5), cos(0.5));
    for (int i=0; i < oct; i++) {
        v += a * noise(pos);
        a *= 0.5;
    }
    return v;
}

vec3 getColor(vec4 centerCol) {
    float minrz = min(resolution.x, resolution.y);
    vec2 p = (((vec2(2.0, 2.0) * gl_FragCoord.xy) - resolution.xy) * vec2((moreGradient / min(resolution.x, resolution.y)), (moreGradient / min(resolution.x, resolution.y))));

    float t = 0.0;

    float time2 = 3.0 * time / 2.0;

    vec2 q = vec2(0.0);
    q.x = fbm(p + 0.00);
    q.y = fbm(p + vec2(1.0));

    vec4 temp = vec4(vec3(noise(p + vec2(1.0)), noise(p + factor * q + vec2(1.7, 9.2) + 0.15 * time2), noise(p + factor * q + vec2(8.3, 2.8) + 0.126 * time2)), alpha2);
    return vec3(temp[0], temp[1], temp[2]);
}

void iterate(vec4 outlinecolor, float side) {
    float alphaOutline = 0.0;
    vec3 colorFinal = outlinecolor.rgb;
    bool hasOutline = false;

    for (int x = -quality; x <= quality; x++) {
        for (int y = -quality; y <= quality; y++) {
            vec2 offset = vec2(x, y);
            vec2 coord = texCoord + offset * oneTexel;
            vec4 t = texture(DiffuseSampler, coord);

            if (t.a != side) {
                if (alpha0 == -1.0) {
                    float dst = length(offset); // Use length instead of distance

                    if (dst <= 1.5) {
                        hasOutline = true;
                        break;
                    }

                    float falloff = exp((-dst * 100.0) / 500.0);
                    alphaOutline += max(0.0, falloff) * 0.01 * outlinecolor.a;
                    continue;
                }

                fragColor = outlinecolor;
                return;
            }
        }
    }

    if (hasOutline && (overlay == 1 || overlay == 2) && side == 0.0 /* Outer, first line */) {
        fragColor = vec4(outlinecolor.rgb, 1.0); // overlay
    } else if (alphaOutline > 0.0) {
        fragColor = vec4(colorFinal, alphaOutline); // normal glow
    } else {
        discard; // solid (its just setup up there in the loop)
    }
}

void main() {
    vec4 centerCol = texture(DiffuseSampler, texCoord);
    vec3 col0 = getColor(centerCol);
    vec4 outlinecolor = vec4(col0, alpha1);

    if (centerCol.a != 0) {
        if (overlay == 2) {
            iterate(outlinecolor, 1.0);
            return;
        }

        fragColor = vec4(col0, alpha2);
        return;
    }

    iterate(outlinecolor, 0.0);

//    float alphaOutline = 0;
//    bool hasOutline = false;
//
//    for (int x = -quality; x <= quality; x++) {
//        for (int y = -quality; y <= quality; y++) {
//            vec2 offset = vec2(x, y);
//            vec2 coord = texCoord + offset * oneTexel;
//            vec4 t = texture(DiffuseSampler, coord);
//
//            if (t.a != 0) {
//                if (alpha0 == -1.0) {
//                    float dst = length(offset);
//
//                    if (dst <= 1.5) {
//                        hasOutline = true;
//                    }
//
//                    float falloff = exp((-dst * 100.0) / 500.0);
//                    alphaOutline += max(0.0, falloff) * 0.01 * alpha1;
//                    continue;
//                }
//
//                fragColor = vec4(col0, alpha1);
//                return;
//            }
//        }
//    }
//
//    if (hasOutline && overlay == 1) {
//        fragColor = vec4(col0, 1.0);
//    } else if (alphaOutline > 0.0) {
//        fragColor = vec4(col0, alphaOutline); // normal glow
//    } else {
//        discard; // solid (its just setup up there in the loop)
//    }
}
