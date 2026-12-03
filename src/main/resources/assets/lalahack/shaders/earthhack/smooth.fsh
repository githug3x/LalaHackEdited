#version 150

uniform sampler2D DiffuseSampler;
in vec2 texCoord;
in vec2 oneTexel;
uniform vec4 color;
uniform vec4 outlinecolor;
uniform vec2 resolution;
out vec4 fragColor;
uniform int quality;

uniform vec2 InSize;
uniform float alpha0;
uniform int overlay;

void iterate(float fDstF) {
    float alphaOutline = 0.0;
    vec3 colorFinal = outlinecolor.rgb;
    bool hasOutline = false;

    for (int x = -quality; x <= quality; x++) {
        for (int y = -quality; y <= quality; y++) {
            vec2 offset = vec2(x, y);
            vec2 coord = texCoord + offset * oneTexel;
            vec4 t = texture(DiffuseSampler, coord);

            if (t.a != fDstF) {
                if (alpha0 == -1.0) {
                    float dst = length(offset);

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

    if (hasOutline && overlay == 1 && fDstF == 0.0) {
        fragColor = vec4(outlinecolor.rgb, 1.0); // overlay
    } else if (alphaOutline > 0.0) {
        fragColor = vec4(colorFinal, alphaOutline); // normal glow
    } else {
        discard; // solid (its just setup up there in the loop)
    }
}

void main() {
    vec4 centerCol = texture(DiffuseSampler, texCoord);

    if (centerCol.a != 0) {
        iterate(1.0);
        return;
    }

    iterate(0.0);
}
