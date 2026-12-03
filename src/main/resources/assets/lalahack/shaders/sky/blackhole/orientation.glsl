vec3 BlackHoleSceneDirection(vec3 direction) {
    const float tilt = 0.7071067811865476;
    vec3 local = vec3(direction.x, tilt * (direction.y + direction.z), tilt * (direction.z - direction.y));
    vec3 forward = normalize(vec3(0.0, 0.15, -1.0));
    vec3 right = normalize(cross(forward, vec3(-0.5, 1.0, 0.0)));
    return mat3(right, normalize(cross(right, forward)), -forward) * local;
}
