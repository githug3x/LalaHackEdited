#version 150

uniform sampler2D DiffuseSampler;
uniform sampler2D MainImageSampler; // main framebuffer
uniform sampler2D MainImageDepthSampler; // main depth framebuffer
uniform sampler2D TextureSampler;
in vec2 texCoord;
in vec2 oneTexel;
uniform vec4 color;
uniform vec4 outlinecolor;
out vec4 fragColor;
uniform int quality;
uniform int overlay;

uniform vec2 InSize;
uniform float alpha0;


void main() {
    vec4 centerCol = texture(DiffuseSampler, texCoord);
    vec4 textured = texture(TextureSampler, texCoord);

    if (centerCol.a != 0.0) {
        fragColor = texture(TextureSampler, texCoord) * color;
        return;
    }

    float alphaOutline = 0;
    bool hasOutline = false;

    for (int x = -quality; x <= quality; x++) {
        for (int y = -quality; y <= quality; y++) {
            vec2 offset = vec2(x, y);
            vec2 coord = texCoord + offset * oneTexel;
            vec4 t = texture(DiffuseSampler, coord);
            if (t.a != 0) {
                if (alpha0 == -1.0) {
                    float dst = length(offset);

                    if (dst <= 1.5) {
                        hasOutline = true;
                    }

                    float falloff = exp((-dst * 100.0) / 500.0);
                    alphaOutline += max(0.0, falloff) * 0.01 * outlinecolor.a;
                } else {
                    fragColor = vec4(textured.rgb * outlinecolor.rgb, outlinecolor.a);
                    return;
                }
            }
        }
    }

    vec3 col0 = textured.rgb * outlinecolor.rgb;

    if (hasOutline && overlay == 1) {
        fragColor = vec4(col0, 1.0); // overlay
    } else if (alphaOutline > 0.0) {
        fragColor = vec4(col0, alphaOutline); // normal glow
    } else {
        discard; // solid (its just setup up there in the loop)
    }
}
