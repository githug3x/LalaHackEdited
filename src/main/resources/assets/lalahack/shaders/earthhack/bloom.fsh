#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 resolution;
uniform float intensity;
uniform float blur;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 uv = gl_FragCoord.xy / resolution.xy;
    vec4 sum = vec4(0.0);
    sum += texture(DiffuseSampler, uv + vec2(-4.0 * blur, 0.0)) * 0.05;
    sum += texture(DiffuseSampler, uv + vec2(-3.0 * blur, 0.0)) * 0.09;
    sum += texture(DiffuseSampler, uv + vec2(-2.0 * blur, 0.0)) * 0.12;
    sum += texture(DiffuseSampler, uv + vec2(-blur, 0.0)) * 0.15;
    sum += texture(DiffuseSampler, uv) * 0.16;
    sum += texture(DiffuseSampler, uv + vec2(blur, 0.0)) * 0.15;
    sum += texture(DiffuseSampler, uv + vec2(2.0 * blur, 0.0)) * 0.12;
    sum += texture(DiffuseSampler, uv + vec2(3.0 * blur, 0.0)) * 0.09;
    sum += texture(DiffuseSampler, uv + vec2(4.0 * blur, 0.0)) * 0.05;
    sum += texture(DiffuseSampler, uv + vec2(0.0, -4.0 * blur)) * 0.05;
    sum += texture(DiffuseSampler, uv + vec2(0.0, -3.0 * blur)) * 0.09;
    sum += texture(DiffuseSampler, uv + vec2(0.0, -2.0 * blur)) * 0.12;
    sum += texture(DiffuseSampler, uv + vec2(0.0, -blur)) * 0.15;
    sum += texture(DiffuseSampler, uv) * 0.16;
    sum += texture(DiffuseSampler, uv + vec2(0.0, blur)) * 0.15;
    sum += texture(DiffuseSampler, uv + vec2(0.0, 2.0 * blur)) * 0.12;
    sum += texture(DiffuseSampler, uv + vec2(0.0, 3.0 * blur)) * 0.09;
    sum += texture(DiffuseSampler, uv + vec2(0.0, 4.0 * blur)) * 0.05;
    fragColor = sum * intensity + texture(DiffuseSampler, uv);
}
