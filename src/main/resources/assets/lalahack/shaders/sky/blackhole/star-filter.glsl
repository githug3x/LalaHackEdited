vec3 EncodeStarLight(vec3 color) {
    return pow(clamp(color, vec3(0.0), vec3(0.999)), vec3(2.2));
}

vec3 DecodeStarLight(vec3 light) {
    return pow(max(light, vec3(0.0)), vec3(1.0 / 2.2));
}
