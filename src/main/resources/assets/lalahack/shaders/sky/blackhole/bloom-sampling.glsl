vec4 cubic(float x) {
    float x2 = x * x;
    float x3 = x2 * x;
    vec4 w;
    w.x = -x3 + 3.0 * x2 - 3.0 * x + 1.0;
    w.y = 3.0 * x3 - 6.0 * x2 + 4.0;
    w.z = -3.0 * x3 + 3.0 * x2 + 3.0 * x + 1.0;
    w.w = x3;
    return w / 6.0;
}

vec4 BicubicTexture(sampler2D tex, vec2 coord) {
    coord *= iResolution;
    vec2 f = fract(coord);
    coord -= f;
    f -= 0.5;
    vec4 xcubic = cubic(f.x);
    vec4 ycubic = cubic(f.y);
    vec4 c = vec4(coord.x - 0.5, coord.x + 1.5, coord.y - 0.5, coord.y + 1.5);
    vec4 s = vec4(xcubic.x + xcubic.y, xcubic.z + xcubic.w, ycubic.x + ycubic.y, ycubic.z + ycubic.w);
    vec4 offset = c + vec4(xcubic.y, xcubic.w, ycubic.y, ycubic.w) / s;
    vec4 sample0 = texture(tex, offset.xz / iResolution);
    vec4 sample1 = texture(tex, offset.yz / iResolution);
    vec4 sample2 = texture(tex, offset.xw / iResolution);
    vec4 sample3 = texture(tex, offset.yw / iResolution);
    float sx = s.x / (s.x + s.y);
    float sy = s.z / (s.z + s.w);
    return mix(mix(sample3, sample2, sx), mix(sample1, sample0, sx), sy);
}

vec2 CalcOffset(float octave) {
    vec2 padding = vec2(10.0) / iResolution;
    vec2 offset;
    offset.x = -min(1.0, floor(octave / 3.0)) * (0.25 + padding.x);
    offset.y = -(1.0 - 1.0 / exp2(octave)) - padding.y * octave;
    offset.y += min(1.0, floor(octave / 3.0)) * 0.35;
    return offset;
}

vec3 Grab(vec2 coord, float octave, vec2 offset) {
    return BicubicTexture(iChannel3, coord / exp2(octave) - offset).rgb;
}

vec3 GetBloom(vec2 coord) {
    vec3 bloom = Grab(coord, 1.0, CalcOffset(0.0));
    bloom += Grab(coord, 2.0, CalcOffset(1.0)) * 1.5;
    bloom += Grab(coord, 3.0, CalcOffset(2.0));
    bloom += Grab(coord, 4.0, CalcOffset(3.0)) * 1.5;
    bloom += Grab(coord, 5.0, CalcOffset(4.0)) * 1.8;
    bloom += Grab(coord, 6.0, CalcOffset(5.0));
    bloom += Grab(coord, 7.0, CalcOffset(6.0));
    bloom += Grab(coord, 8.0, CalcOffset(7.0));
    return bloom;
}

