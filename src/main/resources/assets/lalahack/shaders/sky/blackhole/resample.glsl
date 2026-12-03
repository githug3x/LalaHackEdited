vec4 SampleSkyVectorHistory(sampler2D image, vec2 uv) {
    vec2 size = vec2(textureSize(image, 0));
    vec2 position = uv * size;
    vec2 center = floor(position - 0.5) + 0.5;
    vec2 f = position - center;
    vec2 w0 = f * (-0.5 + f * (1.0 - 0.5 * f));
    vec2 w1 = 1.0 + f * f * (-2.5 + 1.5 * f);
    vec2 w2 = f * (0.5 + f * (2.0 - 1.5 * f));
    vec2 w3 = f * f * (-0.5 + 0.5 * f);
    vec2 middle = w1 + w2;
    vec2 p0 = (center - 1.0) / size;
    vec2 p1 = (center + w2 / middle) / size;
    vec2 p2 = (center + 2.0) / size;
    vec4 value = texture(image, vec2(p0.x, p0.y)) * w0.x * w0.y;
    value += texture(image, vec2(p1.x, p0.y)) * middle.x * w0.y;
    value += texture(image, vec2(p2.x, p0.y)) * w3.x * w0.y;
    value += texture(image, vec2(p0.x, p1.y)) * w0.x * middle.y;
    value += texture(image, vec2(p1.x, p1.y)) * middle.x * middle.y;
    value += texture(image, vec2(p2.x, p1.y)) * w3.x * middle.y;
    value += texture(image, vec2(p0.x, p2.y)) * w0.x * w3.y;
    value += texture(image, vec2(p1.x, p2.y)) * middle.x * w3.y;
    value += texture(image, vec2(p2.x, p2.y)) * w3.x * w3.y;
    return value;
}

vec4 SampleSkyHistory(sampler2D image, vec2 uv) {
    return max(SampleSkyVectorHistory(image, uv), vec4(0.0));
}
