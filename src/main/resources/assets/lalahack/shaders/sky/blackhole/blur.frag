#version 330 core
uniform sampler2D iChannel0;
uniform vec2 iResolution;
uniform vec2 u_Direction;
out vec4 fragColor;

const float weights[5] = float[5](0.19638062, 0.29675293, 0.09442139, 0.01037598, 0.00025940);
const float offsets[5] = float[5](0.0, 1.41176471, 3.29411765, 5.17647059, 7.05882353);

void main() {
    vec2 uv = gl_FragCoord.xy / iResolution;
    vec3 color = vec3(0.0);
    if (uv.x < 0.52) {
        color = texture(iChannel0, uv).rgb * weights[0];
        float weightSum = weights[0];
        for (int i = 1; i < 5; i++) {
            vec2 offset = offsets[i] / iResolution * u_Direction;
            color += texture(iChannel0, uv + offset).rgb * weights[i];
            color += texture(iChannel0, uv - offset).rgb * weights[i];
            weightSum += weights[i] * 2.0;
        }
        color /= weightSum;
    }
    fragColor = vec4(color, 1.0);
}
