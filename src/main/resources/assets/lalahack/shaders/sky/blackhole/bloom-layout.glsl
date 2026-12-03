vec2 CalcOffset(float octave) {
    vec2 padding = vec2(10.0) / iResolution;
    vec2 offset;
    offset.x = -min(1.0, floor(octave / 3.0)) * (0.25 + padding.x);
    offset.y = -(1.0 - 1.0 / exp2(octave)) - padding.y * octave;
    offset.y += min(1.0, floor(octave / 3.0)) * 0.35;
    return offset;
}

float AtlasStart(float octave) {
    return ceil(-CalcOffset(octave - 1.0).x * iResolution.x - 0.5);
}

float AtlasWidth(float octave) {
    float end = floor((1.0 / exp2(octave) - CalcOffset(octave - 1.0).x) * iResolution.x - 0.5);
    return max(0.0, end - AtlasStart(octave) + 1.0);
}

int SampleCount(int octave) {
    return octave == 2 ? 4 : (octave == 3 ? 8 : 16);
}
