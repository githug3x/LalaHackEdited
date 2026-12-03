vec3 GradeBlackHole(vec3 color) {
    color = pow(max(color, vec3(0.0)), vec3(1.5));
    color /= 1.0 + color;
    color = pow(color, vec3(1.0 / 1.5));
    color = color * color * (3.0 - 2.0 * color);
    color = pow(color, vec3(1.3, 1.20, 1.0));
    color = clamp(color * 1.01, vec3(0.0), vec3(1.0));
    return pow(color, vec3(0.7 / 2.2));
}
