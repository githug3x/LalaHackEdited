#version 330 core

layout(location = 0) in vec3 Position;

uniform mat4 u_SkyView;
uniform mat4 u_SkyProjection;

out vec3 skyDirection;

void main() {
    vec4 clip = u_SkyProjection * u_SkyView * vec4(Position, 1.0);
    gl_Position = clip.xyww;
    skyDirection = Position;
}
