#version 150

in vec2 uv;
out vec4 color;

uniform sampler2D uCurrent;
uniform sampler2D uPrevious;
uniform float uBlendFactor;

void main() {
    vec4 current = texture(uCurrent, uv);
    vec4 previous = texture(uPrevious, uv);
    color = mix(current, previous, clamp(uBlendFactor, 0.0, 0.99));
}
