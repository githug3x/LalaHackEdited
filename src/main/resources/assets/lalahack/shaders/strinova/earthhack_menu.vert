#version 150

in vec2 pos;
out vec2 texCoord;

void main() {
    gl_Position = vec4(pos, 0.0, 1.0);
    texCoord = pos * 0.5 + 0.5;
}
