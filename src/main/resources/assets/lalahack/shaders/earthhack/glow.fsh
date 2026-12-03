#version 150

uniform sampler2D DiffuseSampler;
in vec2 texCoord;
in vec2 oneTexel;
uniform vec4 color;
uniform vec4 outlinecolor;
out vec4 fragColor;
uniform int quality;
uniform vec2 InSize;
uniform float alpha0;

void main() {
    vec4 centerCol = texture(DiffuseSampler, texCoord);

    // Hole glow is an outline/falloff pass. The mask interior is not filled;
    // filling it here turns the configured translucent glow into a white core.
    if (centerCol.a != 0.0) {
        discard;
    }

    float alphaOutline = 0.0;
    vec3 colorFinal = outlinecolor.rgb;
    bool hasOutline = false;

    int radiusSquared = quality * quality;
    for (int x = -quality; x <= quality; x++) {
        for (int y = -quality; y <= quality; y++) {
            if (alphaOutline >= 1.0) break;
            vec2 offset = vec2(x, y);
            if (dot(offset, offset) > float(radiusSquared)) continue;
            vec2 coord = texCoord + offset * oneTexel;
            vec4 t = texture(DiffuseSampler, coord);
            if (t.a != 0.0) {
                float distance = sqrt(dot(offset, offset));
                if (distance <= 1.5) {
                    hasOutline = true;
                }
                float falloff = exp((-distance * 100.0) / 500.0);
                alphaOutline += max(0.0, falloff) * 0.01 * outlinecolor.a;
            }
        }
    }

    if (hasOutline) {
        fragColor = vec4(outlinecolor.rgb, 1.0);
    } else if (alphaOutline > 0.0) {
        fragColor = vec4(colorFinal, alphaOutline);
    } else {
        discard;
    }
}
