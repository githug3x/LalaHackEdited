float HazeNoise01(vec3 p) { return PerlinNoise(p) * 0.5 + 0.5; }
float GetBaseNoise(vec3 p) {
    float baseScale = HAZE_SCALE * 0.4; vec3 pos = p * baseScale;
    const mat3 rotNoise = mat3(0.80, 0.60, 0.00, -0.48, 0.64, 0.60, -0.36, 0.48, -0.80);
    pos = rotNoise * pos;
    return HazeNoise01(pos) * 0.6 + HazeNoise01(pos * 3.0 + vec3(13.5, -2.4, 4.1)) * 0.4;
}
float GetDiskHazeMask(vec3 pos_Rg, float InterRadius, float OuterRadius, float Thin, float Hopper) {
    float r = length(pos_Rg.xz); float y = abs(pos_Rg.y);
    float boundaryY = max(0.2, (Thin + max(0.0, (r - 3.0) * Hopper)) * HAZE_LAYER_THICKNESS);
    return (1.0 - smoothstep(boundaryY * 0.5, boundaryY * 1.5, y)) * smoothstep(InterRadius * 0.3, InterRadius * 0.8, r) * (1.0 - smoothstep(OuterRadius * HAZE_RADIAL_EXPAND * 0.75, OuterRadius * HAZE_RADIAL_EXPAND, r));
}
float GetJetHazeMask(vec3 pos_Rg, float InterRadius, float OuterRadius) {
    float r = length(pos_Rg.xz); float y = abs(pos_Rg.y);
    float maxJetRadius = max(sqrt(2.0 * InterRadius * InterRadius + 0.03 * 0.03 * y * y), 1.3 * InterRadius + 0.25 * y) * 1.2;
    return (1.0 - smoothstep(maxJetRadius * 0.8, maxJetRadius * 1.1, r)) * (1.0 - smoothstep(OuterRadius * 0.8 * 0.75, OuterRadius * 0.8 * 1.0, y)) * smoothstep(InterRadius * 0.5, InterRadius * 1.5, y);
}
bool IsInHazeBoundingVolume(vec3 pos, float probeDist, float OuterRadius) {
    return (length(pos) <= OuterRadius * 1.2 + probeDist);
}
vec3 GetHazeForce(vec3 pos_Rg, float time, float PhysicalSpinA, float PhysicalQ, float InterRadius, float OuterRadius, float Thin, float Hopper, float AccretionRate) {
    float dFactorAbs = clamp(log(HAZE_DISK_DENSITY_REF/20.0) / 2.302585, 0.0, 1.0);
    float dFactorRel = (HAZE_JET_DENSITY_REF > 1e-20) ? clamp(log(HAZE_DISK_DENSITY_REF/HAZE_JET_DENSITY_REF) / 2.302585, 0.0, 1.0) : 1.0;
    float diskHazeStrength = dFactorAbs * dFactorRel;
    float jetHazeStrength = (AccretionRate >= 1e-2) ? clamp((log(AccretionRate) - log(1e-2)) / (log(1.0) - log(1e-2)), 0.0, 1.0) : 0.0;

    if (diskHazeStrength <= 0.001 && jetHazeStrength <= 0.001) return vec3(0.0);

    vec3 totalForce = vec3(0.0); float eps = 0.1;
    float rotSpeedBase = 100.0 * HAZE_ROT_SPEED; float jetSpeedBase = 50.0 * HAZE_FLOW_SPEED;
    float ReferenceOmega = GetKeplerianAngularVelocity(6.0, 1.0, PhysicalSpinA, PhysicalQ);
    float AdaptiveFrequency = max(abs(ReferenceOmega * rotSpeedBase) / (2.0 * kPi * 5.14), 0.1);
    float flowTime = time * AdaptiveFrequency;

    float phase1 = fract(flowTime); float phase2 = fract(flowTime + 0.5);
    float weight1 = 1.0 - abs(2.0 * phase1 - 1.0); float weight2 = 1.0 - abs(2.0 * phase2 - 1.0);
    bool doLayer1 = weight1 > 0.05; bool doLayer2 = weight2 > 0.05;
    float wTotal = (doLayer1 ? weight1 : 0.0) + (doLayer2 ? weight2 : 0.0);
    float w1_norm = (doLayer1 && wTotal > 0.0) ? (weight1 / wTotal) : 0.0;
    float w2_norm = (doLayer2 && wTotal > 0.0) ? (weight2 / wTotal) : 0.0;
    float t_offset1 = phase1 - 0.5; float t_offset2 = phase2 - 0.5;

    if (diskHazeStrength > 0.001) {
        float maskDisk = GetDiskHazeMask(pos_Rg, InterRadius, OuterRadius, Thin, Hopper);
        if (maskDisk > 0.001) {
            float omega = GetKeplerianAngularVelocity(length(pos_Rg.xz), 1.0, PhysicalSpinA, PhysicalQ);
            vec3 gradWorldCombined = vec3(0.0); float valCombined = 0.0;
            if (doLayer1) {
                float angle1 = omega * rotSpeedBase * t_offset1; float c1 = cos(angle1); float s1 = sin(angle1);
                vec3 pos1 = vec3(pos_Rg.x * c1 - pos_Rg.z * s1, pos_Rg.y, pos_Rg.x * s1 + pos_Rg.z * c1);
                float val1 = GetBaseNoise(pos1); vec3 grad1 = vec3(GetBaseNoise(pos1 + vec3(eps, 0.0, 0.0)) - val1, GetBaseNoise(pos1 + vec3(0.0, eps, 0.0)) - val1, GetBaseNoise(pos1 + vec3(0.0, 0.0, eps)) - val1);
                gradWorldCombined += vec3(grad1.x * c1 + grad1.z * s1, grad1.y, -grad1.x * s1 + grad1.z * c1) * w1_norm; valCombined += val1 * w1_norm;
            }
            if (doLayer2) {
                float angle2 = omega * rotSpeedBase * t_offset2; float c2 = cos(angle2); float s2 = sin(angle2);
                vec3 pos2 = vec3(pos_Rg.x * c2 - pos_Rg.z * s2, pos_Rg.y, pos_Rg.x * s2 + pos_Rg.z * c2);
                float val2 = GetBaseNoise(pos2); vec3 grad2 = vec3(GetBaseNoise(pos2 + vec3(eps, 0.0, 0.0)) - val2, GetBaseNoise(pos2 + vec3(0.0, eps, 0.0)) - val2, GetBaseNoise(pos2 + vec3(0.0, 0.0, eps)) - val2);
                gradWorldCombined += vec3(grad2.x * c2 + grad2.z * s2, grad2.y, -grad2.x * s2 + grad2.z * c2) * w2_norm; valCombined += val2 * w2_norm;
            }
            totalForce += gradWorldCombined * maskDisk * pow(max(0.0, valCombined - HAZE_DENSITY_THRESHOLD) / (1.0 - HAZE_DENSITY_THRESHOLD), 1.5) * diskHazeStrength;
        }
    }

    if (jetHazeStrength > 0.001) {
        float maskJet = GetJetHazeMask(pos_Rg, InterRadius, OuterRadius);
        if (maskJet > 0.001) {
            float v_jet_mag = 0.9; vec3 gradCombined = vec3(0.0); float valCombined = 0.0;
            if (doLayer1) {
                vec3 pos1 = pos_Rg; pos1.y -= sign(pos_Rg.y) * v_jet_mag * jetSpeedBase * t_offset1;
                float val1 = GetBaseNoise(pos1); vec3 grad1 = vec3(GetBaseNoise(pos1 + vec3(eps, 0.0, 0.0)) - val1, GetBaseNoise(pos1 + vec3(0.0, eps, 0.0)) - val1, GetBaseNoise(pos1 + vec3(0.0, 0.0, eps)) - val1);
                gradCombined += grad1 * w1_norm; valCombined += val1 * w1_norm;
            }
            if (doLayer2) {
                vec3 pos2 = pos_Rg; pos2.y -= sign(pos_Rg.y) * v_jet_mag * jetSpeedBase * t_offset2;
                float val2 = GetBaseNoise(pos2); vec3 grad2 = vec3(GetBaseNoise(pos2 + vec3(eps, 0.0, 0.0)) - val2, GetBaseNoise(pos2 + vec3(0.0, eps, 0.0)) - val2, GetBaseNoise(pos2 + vec3(0.0, 0.0, eps)) - val2);
                gradCombined += grad2 * w2_norm; valCombined += val2 * w2_norm;
            }
            totalForce += gradCombined * maskJet * pow(max(0.0, valCombined - 0.3 - 0.7*HAZE_DENSITY_THRESHOLD) / clamp(1.0 - 0.3 - 0.7*HAZE_DENSITY_THRESHOLD, 0.0, 1.0), 1.5) * jetHazeStrength;
        }
    }
    return totalForce;
}

vec4 DiskColor(vec4 BaseColor, vec4 RayPos, vec4 LastRayPos, vec4 iP_cov, vec4 lastiP_cov, float iE_obs,
               float InterRadius, float OuterRadius, float Thin, float Hopper, float Brightmut, float Darkmut, float Reddening, float Saturation, float DiskTemperatureArgument,
               float BlackbodyIntensityExponent, float RedShiftColorExponent, float RedShiftIntensityExponent,
               float PeakTemperature, float ShiftMax, float PhysicalSpinA, float PhysicalQ, bool isoutgoing,
               float ThetaInShell, inout float RayMarchPhase, vec2 WP_CamX, vec2 WP_CamY, inout vec2 StokesQU)
{
    vec4 CurrentResult = BaseColor;
    float MaxDiskHalfHeight = Thin + max(0.0, Hopper * OuterRadius) + 2.0;
    if ((LastRayPos.y > MaxDiskHalfHeight && RayPos.y > MaxDiskHalfHeight) || (LastRayPos.y < -MaxDiskHalfHeight && RayPos.y < -MaxDiskHalfHeight)) return BaseColor;

    vec2 P0 = LastRayPos.xz; vec2 P1 = RayPos.xz; vec2 V = P1 - P0; float LenSq = dot(V, V);
    vec2 ClosestPoint = P0 + V * ((LenSq > 1e-8) ? clamp(-dot(P0, V) / LenSq, 0.0, 1.0) : 0.0);
    if (dot(ClosestPoint, ClosestPoint) > (OuterRadius * 1.1) * (OuterRadius * 1.1)) return BaseColor;

    vec3 StartPos = LastRayPos.xyz; vec3 EndPos = RayPos.xyz; vec3 ChordDelta = EndPos - StartPos;
    vec3 ChordDir = length(ChordDelta) > 1e-8 ? normalize(ChordDelta) : vec3(0.0, 1.0, 0.0);

    vec3 MidPos = 0.5 * (StartPos + EndPos);
    KerrGeometry geo_mid; ComputeGeometryScalars(MidPos, PhysicalSpinA, PhysicalQ, 1.0, 1.0, isoutgoing, geo_mid);
    float proper_dist = sqrt(max(1e-9, dot(ChordDelta, ChordDelta) + geo_mid.f * pow(dot(geo_mid.l_down.xyz, ChordDelta), 2.0)));

    if (max(KerrSchildRadius(StartPos, PhysicalSpinA, 1.0), KerrSchildRadius(EndPos, PhysicalSpinA, 1.0)) < InterRadius * 0.9) return BaseColor;

    float TotalDist = proper_dist; float TraveledDist = 0.0;
    int SafetyLoopCount = 0; const int MaxLoops = 114514;

    while (TraveledDist < TotalDist && SafetyLoopCount < MaxLoops) {
        if (CurrentResult.a > 0.99) break; SafetyLoopCount++;

        vec3 CurrentPos = mix(StartPos, EndPos, clamp(TraveledDist / max(1e-9, TotalDist), 0.0, 1.0));
        float DistanceToBlackHole = length(CurrentPos);
        float SmallStepBoundary = max(OuterRadius, 12.0); float StepSize = 1.0;

        StepSize *= 0.15 + 0.25 * min(max(0.0, 0.5 * (0.5 * DistanceToBlackHole / max(10.0 , SmallStepBoundary) - 1.0)), 1.0);
        if ((DistanceToBlackHole) >= 2.0 * SmallStepBoundary) StepSize *= DistanceToBlackHole;
        else if ((DistanceToBlackHole) >= 1.0 * SmallStepBoundary) StepSize *= ((1.0 + 0.25 * max(DistanceToBlackHole - 12.0, 0.0)) * (2.0 * SmallStepBoundary - DistanceToBlackHole) + DistanceToBlackHole * (DistanceToBlackHole - SmallStepBoundary)) / SmallStepBoundary;
        else StepSize *= min(1.0 + 0.25 * max(DistanceToBlackHole - 12.0, 0.0), DistanceToBlackHole);
        StepSize = max(0.01, StepSize);

        float DistToNextSample = RayMarchPhase * StepSize;
        float NextTarget = min(TotalDist, TraveledDist + DistToNextSample);

        vec3 PosPrev = mix(StartPos, EndPos, clamp(TraveledDist / max(1e-9, TotalDist), 0.0, 1.0));
        vec3 PosNext = mix(StartPos, EndPos, clamp(NextTarget / max(1e-9, TotalDist), 0.0, 1.0));

        bool crossed = (PosPrev.y * PosNext.y < 0.0); bool shouldSample = false; vec3 SamplePos = PosNext; crossed = false;

        if (crossed) {
            float t_cross = abs(PosPrev.y) / max(1e-9, abs(PosPrev.y) + abs(PosNext.y));
            vec3 CPoint = mix(PosPrev, PosNext, t_cross);
            SamplePos = CPoint + min(Thin, length(CPoint - PosPrev)) * ChordDir * (-1.0 + 2.0 * RandomStep(10000.0 * (CPoint.zx / OuterRadius), fract(iTime * 1.0 + 0.5)));
            shouldSample = true; RayMarchPhase = 1.0; TraveledDist = NextTarget;
        } else {
            if (NextTarget < TotalDist) { shouldSample = true; RayMarchPhase = 1.0; TraveledDist = NextTarget; }
            else { RayMarchPhase = max(0.0, RayMarchPhase - (TotalDist - TraveledDist) / StepSize); TraveledDist = TotalDist; }
        }

        if (shouldSample) {
            float TimeInterpolant = min(1.0, TraveledDist / max(1e-9, TotalDist));
            vec4 Sample_X = vec4(SamplePos, mix(LastRayPos.w, RayPos.w, TimeInterpolant));
            vec4 Sample_P_cov = mix(lastiP_cov, iP_cov, TimeInterpolant);

            if (isoutgoing) transformKerrSchild_YSpin(Sample_X, 1.0, Sample_P_cov, 0.5, PhysicalSpinA, PhysicalQ, true);
            SamplePos = Sample_X.xyz; float EmissionTime = iBlackHoleTime + Sample_X.w;

            float PosR = KerrSchildRadius(SamplePos, PhysicalSpinA, 1.0); float PosY = SamplePos.y;
            float GeometricThin = Thin + max(0.0, (length(SamplePos.xz) - 3.0) * Hopper);
            float InnerCloudBound = max(GeometricThin, Thin * 1.0) * max(0.0, 1.0 - 5.0 * pow((PosR - InterRadius) / min(OuterRadius - InterRadius, 12.0), 2.0));

            if (abs(PosY) < max(GeometricThin * 1.5, max(0.0, InnerCloudBound)) && PosR < OuterRadius && PosR > InterRadius) {
                 KerrGeometry geo_emit; ComputeGeometryScalars(SamplePos, PhysicalSpinA, PhysicalQ, 1.0, 1.0, false, geo_emit);
                 vec3 local_Dir = normalize(RaiseIndex(Sample_P_cov, geo_emit).xyz);

                 float NoiseLevel = max(0.0, 2.0 - 0.6 * GeometricThin);
                 float x = (PosR - InterRadius) / max(1e-6, OuterRadius - InterRadius); float a_param = max(1.0, (OuterRadius - InterRadius) / 10.0);
                 float EffectiveRadius = (a_param == 1.0) ? x : (-1.0 + sqrt(max(0.0, 1.0 + 4.0 * a_param * a_param * x - 4.0 * x * a_param))) / (2.0 * a_param - 2.0);
                 float DenAndThiFactor = Shape(EffectiveRadius, 0.9, 1.5);
                 float PosLogTheta_ForThick = Vec2ToTheta(SamplePos.zx, vec2(cos(-2.0 * log(max(1e-6, PosR))), sin(-2.0 * log(max(1e-6, PosR)))));
                 float PerturbedThickness = max(1e-6, GeometricThin * DenAndThiFactor * (0.4 + 0.6 * clamp(GeometricThin - 0.5, 0.0, 2.5) / 2.5 + (1.0 - (0.4 + 0.6 * clamp(GeometricThin - 0.5, 0.0, 2.5) / 2.5)) * SoftSaturate(GenerateAccretionDiskNoise(vec3(1.5 * PosLogTheta_ForThick, PosR + 0.25 / 3.0 * EmissionTime, 0.0), -0.7 + NoiseLevel, 1.3 + NoiseLevel, 80.0))));

                 if ((abs(PosY) < PerturbedThickness) || (abs(PosY) < InnerCloudBound)) {
                     float AngularVelocity = GetKeplerianAngularVelocity(max(InterRadius, PosR), 1.0, PhysicalSpinA, PhysicalQ);
                     float u = sqrt(max(1e-6, PosR)); float k_cubed = PhysicalSpinA * 0.70710678; float SpiralTheta;
                     if (abs(k_cubed) < 0.001 * u * u * u) SpiralTheta = -16.9705627 / u * (1.0 - 0.25 * k_cubed * pow(1.0/u, 3.0) + 0.142857 * pow(k_cubed * pow(1.0/u, 3.0), 2.0));
                     else SpiralTheta = (5.6568542 / (sign(k_cubed) * pow(abs(k_cubed), 0.33333333))) * (0.5 * log(max(1e-9, (PosR - (sign(k_cubed) * pow(abs(k_cubed), 0.33333333))*u + pow(sign(k_cubed) * pow(abs(k_cubed), 0.33333333), 2.0)) / max(1e-9, pow(u+(sign(k_cubed) * pow(abs(k_cubed), 0.33333333)), 2.0)))) + 1.7320508 * (atan(2.0*u - (sign(k_cubed) * pow(abs(k_cubed), 0.33333333)), 1.7320508 * (sign(k_cubed) * pow(abs(k_cubed), 0.33333333))) - 1.5707963));
                     float PosTheta = Vec2ToTheta(SamplePos.zx, vec2(cos(-SpiralTheta), sin(-SpiralTheta)));
                     float PosLogarithmicTheta = PosLogTheta_ForThick;

                     float inv_r = 1.0 / max(1e-6, PosR);
                     float inv_r2 = inv_r * inv_r;
                     float V_pot = inv_r - (PhysicalQ * PhysicalQ) * inv_r2;

                     float g_tt = -(1.0 - V_pot);
                     float g_tphi = -PhysicalSpinA * V_pot;
                     float g_phiphi = PosR * PosR + PhysicalSpinA * PhysicalSpinA + PhysicalSpinA * PhysicalSpinA * V_pot;
                     float norm_metric = g_tt + 2.0 * AngularVelocity * g_tphi + AngularVelocity * AngularVelocity * g_phiphi;

                     float min_norm = -0.01;
                     float u_t = inversesqrt(max(abs(min_norm), -norm_metric));

                     float P_phi = - SamplePos.x * Sample_P_cov.z + SamplePos.z * Sample_P_cov.x;
                     float E_emit = u_t * (iE_obs - AngularVelocity * P_phi);
                     float FreqRatio = 1.0 / max(1e-6, E_emit);
                     float VisionTemperature = pow(DiskTemperatureArgument * pow(1.0 / max(1e-6, PosR), 3.0) * max(1.0 - sqrt(InterRadius / max(1e-6, PosR)), 0.000001), 0.25) * pow(FreqRatio, RedShiftColorExponent);
                     float BrightWithoutRedshift = (0.05 * min(OuterRadius / 1000.0, 1000.0 / OuterRadius) + 0.55 / exp(5.0 * EffectiveRadius) * mix(0.2 + 0.8 * abs(local_Dir.y), 1.0, clamp(GeometricThin - 0.8, 0.2, 1.0))) * pow(pow(DiskTemperatureArgument * pow(1.0 / max(1e-6, PosR), 3.0) * max(1.0 - sqrt(InterRadius / max(1e-6, PosR)), 0.000001), 0.25) / PeakTemperature, BlackbodyIntensityExponent);

                     float Density = DenAndThiFactor; vec4 SampleColor = vec4(0.0);

                     if (abs(PosY) < PerturbedThickness) {
                         float Levelmut = 0.91 * log(1.0 + (0.06 / 0.91 * max(0.0, min(1000.0, PosR) - 10.0))); float Conmut = 80.0 * log(1.0 + (0.1 * 0.06 * max(0.0, min(1000000.0, PosR) - 10.0)));
                         SampleColor = vec4(GenerateAccretionDiskNoise(vec3(0.1 * (PosR + 0.25 / 3.0 * EmissionTime), 0.1 * PosY, 0.02 * pow(OuterRadius, 0.7) * PosTheta), NoiseLevel + 2.0 - Levelmut, NoiseLevel + 4.0 - Levelmut, 80.0 - Conmut));
                         if(PosTheta + kPi < 0.1 * kPi) { SampleColor *= (PosTheta + kPi) / (0.1 * kPi); SampleColor += (1.0 - ((PosTheta + kPi) / (0.1 * kPi))) * vec4(GenerateAccretionDiskNoise(vec3(0.1 * (PosR + 0.25 / 3.0 * EmissionTime), 0.1 * PosY, 0.02 * pow(OuterRadius, 0.7) * (PosTheta + 2.0 * kPi)), NoiseLevel + 2.0 - Levelmut, NoiseLevel + 4.0 - Levelmut, 80.0 - Conmut)); }
                         if(PosR > max(0.15379 * OuterRadius, 0.15379 * 64.0)) {
                             float TimeShiftedRadiusTerm = PosR * (4.65114e-6) - 0.1 / 3.0 * EmissionTime;
                             float Spir = (GenerateAccretionDiskNoise(vec3(0.1 * (TimeShiftedRadiusTerm - 0.08 * OuterRadius * PosLogarithmicTheta), 0.1 * PosY, 0.02 * pow(OuterRadius, 0.7) * PosLogarithmicTheta), NoiseLevel + 2.0 - Levelmut, NoiseLevel + 3.0 - Levelmut, 80.0 - Conmut));
                             if(PosLogarithmicTheta + kPi < 0.1 * kPi) { Spir *= (PosLogarithmicTheta + kPi) / (0.1 * kPi); Spir += (1.0 - ((PosLogarithmicTheta + kPi) / (0.1 * kPi))) * (GenerateAccretionDiskNoise(vec3(0.1 * (TimeShiftedRadiusTerm - 0.08 * OuterRadius * (PosLogarithmicTheta + 2.0 * kPi)), 0.1 * PosY, 0.02 * pow(OuterRadius, 0.7) * (PosLogarithmicTheta + 2.0 * kPi)), NoiseLevel + 2.0 - Levelmut, NoiseLevel + 3.0 - Levelmut, 80.0 - Conmut)); }
                             SampleColor *= mix(1.0, clamp(0.7 * Spir * 1.5 - 0.5, 0.0, 3.0), 0.5 + 0.5 * max(-1.0, 1.0 - exp(-1.5 * 0.1 * (100.0 * PosR / max(OuterRadius, 64.0) - 20.0))));
                         }
                         Density *= 0.7 * max(0.0, 1.0 - abs(PosY) / PerturbedThickness);
                         SampleColor.xyz *= Density * 1.4 * max(0.0, (0.2 + 2.0 * sqrt(max(0.0, clamp(abs(PosY) / PerturbedThickness, 0.0, 1.0) * clamp(abs(PosY) / PerturbedThickness, 0.0, 1.0) + 0.001))));
                         SampleColor.a *= (Density * Density) / 0.3;
                     }

                     SampleColor.xyz *= 1.0 + clamp(iPhotonRingBoost, 0.0, 10.0) * clamp(0.3 * ThetaInShell - 0.1, 0.0, 1.0);
                     VisionTemperature *= 1.0 + clamp(iPhotonRingColorTempBoost, 0.0, 10.0) * clamp(0.3 * ThetaInShell - 0.1, 0.0, 1.0);

                     float InnerCloudTimePhase = kPi / (kPi / max(1e-6, GetKeplerianAngularVelocity(max(3.0, InterRadius), 1.0, PhysicalSpinA, PhysicalQ))) * EmissionTime;
                     if (abs(PosY) < InnerCloudBound) {
                         float DustIntensity = max(1.0 - pow(PosY / (GeometricThin * max(1.0 - 5.0 * pow((PosR - InterRadius) / min(OuterRadius - InterRadius, 12.0), 2.0), 0.0001)), 2.0), 0.0);
                         if (DustIntensity > 0.0) {
                             float cloudNoise = DustIntensity * GenerateAccretionDiskNoise(vec3(1.5 * fract((1.5 * Vec2ToTheta(SamplePos.zx, vec2(cos(0.666666 * InnerCloudTimePhase), sin(0.666666 * InnerCloudTimePhase))) + InnerCloudTimePhase) / 2.0 / kPi) * 2.0 * kPi, PosR, PosY), 0.0, 6.0, 80.0);
                             SampleColor += 0.02 * vec4(vec3(cloudNoise), 0.2 * cloudNoise) * sqrt(max(0.0, 1.0001 - local_Dir.y * local_Dir.y));
                         }
                     }

                     SampleColor.xyz *= BrightWithoutRedshift * KelvinToRgb(VisionTemperature) * min(pow(FreqRatio, RedShiftIntensityExponent), ShiftMax) * min(1.0, 1.3 * (OuterRadius - PosR) / (OuterRadius - InterRadius)); SampleColor.a *= 0.125;
                     float DilutionOuterRadius = mix(min(OuterRadius, 25.0), OuterRadius, smoothstep(6.0, max(0.05*OuterRadius,12.0), PosR));
                     SampleColor *= max(mix(vec4(5.0 / (max(Thin, 0.2) + (Hopper * 0.5) * DilutionOuterRadius)), vec4(vec3(0.3 + 0.7 * 5.0 / (Thin + (Hopper * 0.5) * DilutionOuterRadius)), 1.0), 0.0), mix(vec4(100.0 / DilutionOuterRadius), vec4(vec3(0.3 + 0.7 * 100.0 / DilutionOuterRadius), 1.0), exp(-pow(20.0 * PosR / DilutionOuterRadius, 2.0))));

                     float InnerBrightenFac = mix(3.0,2.0,clamp((OuterRadius - 50.0)/50.0,0.0,1.0));
                     float InnerBrightenRatio = 1.0-clamp(6.0*(PosR - InterRadius) / (OuterRadius - InterRadius),0.0,1.0);
                     InnerBrightenRatio *= InnerBrightenRatio;
                     SampleColor.xyz *= mix(1.0, max(1.0, abs(local_Dir.y) / 0.2), clamp(0.3 - 0.6 * (PerturbedThickness / max(1e-6, Density) - 1.0), 0.0, 0.3)) * (1.0 + 1.2 * max(0.0, max(0.0, min(1.0, 3.0 - 2.0 * Thin)) * min(0.5, 1.0 - 5.0 * Hopper))) * Brightmut * (1.0 + InnerBrightenFac*InnerBrightenRatio);
                     SampleColor.a *= Darkmut * (1.0 + (1.0+InnerBrightenFac)*InnerBrightenRatio);
                     if (u_t * (iE_obs - AngularVelocity * (-SamplePos.x * Sample_P_cov.z + SamplePos.z * Sample_P_cov.x)) < 0.0) {
                         SampleColor.rgb = vec3(max(max(SampleColor.r, SampleColor.g), SampleColor.b) + min(min(SampleColor.r, SampleColor.g), SampleColor.b)) - SampleColor.rgb;
                         if(iWhitehole == 0) SampleColor.rgba = vec4(0.0);
                     }

                     vec4 StepColor = SampleColor * StepSize;

                     if (iPolarization != 0) {
                         vec4 B_up = normalize(vec4(-SamplePos.z, 0.0, SamplePos.x, 0.0)) * cos(-0.7) + normalize(vec4(SamplePos.x, SamplePos.y, SamplePos.z, 0.0)) * sin(-0.7); B_up.w = 0.0;
                         vec4 u_up_fluid = vec4(AngularVelocity * (-SamplePos.z), 0.0, AngularVelocity * SamplePos.x, 1.0) * u_t;
                         vec4 f_down = vec4(det3(u_up_fluid.yzw, RaiseIndex(Sample_P_cov, geo_emit).yzw, B_up.yzw), -det3(u_up_fluid.xzw, RaiseIndex(Sample_P_cov, geo_emit).xzw, B_up.xzw), det3(u_up_fluid.xyw, RaiseIndex(Sample_P_cov, geo_emit).xyw, B_up.xyw), -det3(u_up_fluid.xyz, RaiseIndex(Sample_P_cov, geo_emit).xyz, B_up.xyz));
                         f_down /= sqrt(max(1e-12, abs(dot(RaiseIndex(f_down, geo_emit), f_down))));
                         vec2 ScreenAmps = SolvePolarization(GetWalkerPenrose(vec4(SamplePos, EmissionTime), Sample_P_cov, f_down, PhysicalSpinA, PhysicalQ, PosR), WP_CamX, WP_CamY);
                         float weight = (SampleColor.r + SampleColor.g + SampleColor.b) * StepSize * pow(1.0 - CurrentResult.a, 1.0);
                         StokesQU.x += (ScreenAmps.x * ScreenAmps.x - ScreenAmps.y * ScreenAmps.y) * weight; StokesQU.y += (2.0 * ScreenAmps.x * ScreenAmps.y) * weight;
                     }

                     float aR = 1.0 + Reddening * 0.0; float aG = 1.0 + Reddening * 2.0; float aB = 1.0 + Reddening * 5.0;
                     float Denominator = StepColor.r * pow(1.0 - CurrentResult.a, aR) + StepColor.g * pow(1.0 - CurrentResult.a, aG) + StepColor.b * pow(1.0 - CurrentResult.a, aB);
                     if (Denominator > 0.000001) {
                         float Sum_rgb = (StepColor.r + StepColor.g + StepColor.b) * pow(1.0 - CurrentResult.a, aG);
                         CurrentResult.r += Sum_rgb * StepColor.r * pow(1.0 - CurrentResult.a, aR) / Denominator * pow(3.0 * (Sum_rgb * StepColor.r * pow(1.0 - CurrentResult.a, aR) / Denominator) / ((Sum_rgb * StepColor.r * pow(1.0 - CurrentResult.a, aR) / Denominator) + (Sum_rgb * StepColor.g * pow(1.0 - CurrentResult.a, aG) / Denominator) + (Sum_rgb * StepColor.b * pow(1.0 - CurrentResult.a, aB) / Denominator)), Saturation);
                         CurrentResult.g += Sum_rgb * StepColor.g * pow(1.0 - CurrentResult.a, aG) / Denominator * pow(3.0 * (Sum_rgb * StepColor.g * pow(1.0 - CurrentResult.a, aG) / Denominator) / ((Sum_rgb * StepColor.r * pow(1.0 - CurrentResult.a, aR) / Denominator) + (Sum_rgb * StepColor.g * pow(1.0 - CurrentResult.a, aG) / Denominator) + (Sum_rgb * StepColor.b * pow(1.0 - CurrentResult.a, aB) / Denominator)), Saturation);
                         CurrentResult.b += Sum_rgb * StepColor.b * pow(1.0 - CurrentResult.a, aB) / Denominator * pow(3.0 * (Sum_rgb * StepColor.b * pow(1.0 - CurrentResult.a, aB) / Denominator) / ((Sum_rgb * StepColor.r * pow(1.0 - CurrentResult.a, aR) / Denominator) + (Sum_rgb * StepColor.g * pow(1.0 - CurrentResult.a, aG) / Denominator) + (Sum_rgb * StepColor.b * pow(1.0 - CurrentResult.a, aB) / Denominator)), Saturation);
                     }
                     CurrentResult.a += StepColor.a * (1.0 - CurrentResult.a);
                 }
            }
        }
    }
    return CurrentResult;
}

vec4 JetColor(vec4 BaseColor, vec4 RayPos, vec4 LastRayPos, vec4 iP_cov, vec4 lastiP_cov, float iE_obs, float InterRadius, float OuterRadius, float JetRedShiftIntensityExponent, float JetBrightmut, float JetReddening, float JetSaturation, float AccretionRate, float JetShiftMax, float PhysicalSpinA, float PhysicalQ, bool isoutgoing, inout float RayMarchPhase)
{
    vec4 CurrentResult = BaseColor;
    vec3 StartPos = LastRayPos.xyz; vec3 EndPos = RayPos.xyz;
    if (any(isnan(StartPos)) || any(isinf(StartPos))) return BaseColor;

    vec3 ChordDelta = EndPos - StartPos; vec3 MidPos = 0.5 * (StartPos + EndPos);
    KerrGeometry geo_mid; ComputeGeometryScalars(MidPos, PhysicalSpinA, PhysicalQ, 1.0, 1.0, isoutgoing, geo_mid);
    float proper_dist = sqrt(max(1e-9, dot(ChordDelta, ChordDelta) + geo_mid.f * pow(dot(geo_mid.l_down.xyz, ChordDelta), 2.0)));
    float TotalDist = proper_dist; float TraveledDist = 0.0;

    if (max(length(StartPos.xz), length(RayPos.xz)) > OuterRadius * 1.5 && max(abs(StartPos.y), abs(RayPos.y)) < OuterRadius) return BaseColor;

    int SafetyLoopCount = 0; const int MaxLoops = 114514;
    while (TraveledDist < TotalDist && SafetyLoopCount < MaxLoops) {
        if (CurrentResult.a > 0.99) break; SafetyLoopCount++;

        vec3 CurrentPos = mix(StartPos, EndPos, clamp(TraveledDist / max(1e-9, TotalDist), 0.0, 1.0));
        float DistanceToBlackHole = length(CurrentPos);
        float SmallStepBoundary = max(OuterRadius, 12.0); float StepSize = 1.0;

        StepSize *= 0.15 + 0.25 * min(max(0.0, 0.5 * (0.5 * DistanceToBlackHole / max(10.0 , SmallStepBoundary) - 1.0)), 1.0);
        if ((DistanceToBlackHole) >= 2.0 * SmallStepBoundary) StepSize *= DistanceToBlackHole;
        else if ((DistanceToBlackHole) >= 1.0 * SmallStepBoundary) StepSize *= ((1.0 + 0.25 * max(DistanceToBlackHole - 12.0, 0.0)) * (2.0 * SmallStepBoundary - DistanceToBlackHole) + DistanceToBlackHole * (DistanceToBlackHole - SmallStepBoundary)) / SmallStepBoundary;
        else StepSize *= min(1.0 + 0.25 * max(DistanceToBlackHole - 12.0, 0.0), DistanceToBlackHole);
        StepSize = max(0.01, StepSize);

        float DistToNextSample = RayMarchPhase * StepSize;
        float NextTarget = min(TotalDist, TraveledDist + DistToNextSample);

        bool shouldSample = false;
        if (NextTarget < TotalDist) { shouldSample = true; RayMarchPhase = 1.0; TraveledDist = NextTarget; }
        else { RayMarchPhase = max(0.0, RayMarchPhase - (TotalDist - TraveledDist) / StepSize); TraveledDist = TotalDist; }

        if (shouldSample) {
            float TimeInterpolant = min(1.0, TraveledDist / max(1e-9, TotalDist));
            vec4 Sample_X = vec4(mix(StartPos, EndPos, TimeInterpolant), mix(LastRayPos.w, RayPos.w, TimeInterpolant));
            vec4 Sample_P_cov = mix(lastiP_cov, iP_cov, TimeInterpolant);
            if (isoutgoing) transformKerrSchild_YSpin(Sample_X, 1.0, Sample_P_cov, 0.5, PhysicalSpinA, PhysicalQ, true);
            vec3 SamplePos = Sample_X.xyz; float EmissionTime = iBlackHoleTime + Sample_X.w;

            float PosR = KerrSchildRadius(SamplePos, PhysicalSpinA, 1.0); float PosY = SamplePos.y; float RhoSq = dot(SamplePos.xz, SamplePos.xz); float Rho = sqrt(RhoSq);
            vec4 AccumColor = vec4(0.0); bool InJet = false;

            if (RhoSq < 2.0 * InterRadius * InterRadius + 0.03 * 0.03 * PosY * PosY && PosR < sqrt(2.0) * OuterRadius) {
                InJet = true; float ShapeVal = 1.0 / sqrt(max(1e-9, InterRadius * InterRadius + 0.02 * 0.02 * PosY * PosY));
                AccumColor += vec4(1.0, 1.0, 1.0, 0.5) * max(0.0, 1.0 - 5.0 * ShapeVal * abs(1.0 - pow(Rho * ShapeVal, 2.0))) * ShapeVal * mix(0.7 + 0.3 * PerlinNoise1D(0.3 * (EmissionTime - 1.0 / 0.8 * abs(abs(PosY) + 100.0 * (RhoSq / max(0.1, PosR)))) / max(1e-6, (OuterRadius / 100.0)) / (1.0 / 0.8)), 1.0, exp(-0.01 * 0.01 * PosY * PosY)) * max(0.0, 1.0 - 1.0 * exp(-0.0001 * PosY / max(1e-6, InterRadius) * PosY / max(1e-6, InterRadius))) * exp(-4.0 / (2.0) * PosR / max(1e-6, OuterRadius) * PosR / max(1e-6, OuterRadius)) * 0.5 * StepSize;
            }

            float Wid = abs(PosY);
            if (Rho < 1.3 * InterRadius + 0.25 * Wid && Rho > 0.7 * InterRadius + 0.15 * Wid && PosR < 30.0 * InterRadius) {
                InJet = true; float ShapeVal = 1.0 / max(1e-9, (InterRadius + 0.2 * Wid));
                vec2 TwistedPos = SamplePos.xz + 0.2 * (1.1 - exp(-0.1 * 0.1 * PosY * PosY)) * (PerlinNoise1D(0.35 * (EmissionTime - 1.0 / 0.8 * abs(PosY)) / (1.0 / 0.8)) - 0.5) * vec2(cos(0.666666 * 2.0 * GetKeplerianAngularVelocity(InterRadius, 1.0, PhysicalSpinA, PhysicalQ) * (EmissionTime - 1.0 / 0.8 * abs(PosY))), -sin(0.666666 * 2.0 * GetKeplerianAngularVelocity(InterRadius, 1.0, PhysicalSpinA, PhysicalQ) * (EmissionTime - 1.0 / 0.8 * abs(PosY))));
                AccumColor += vec4(1.0, 1.0, 1.0, 0.5) * max(0.0, 1.0 - 2.0 * abs(1.0 - pow(length(TwistedPos) * ShapeVal, 2.0))) * ShapeVal * (1.0 - exp(-PosY / max(1e-6, InterRadius) * PosY / max(1e-6, InterRadius))) * exp(-0.005 * PosY / max(1e-6, InterRadius) * PosY / max(1e-6, InterRadius)) * 0.5 * StepSize;
            }

            if (InJet) {
                KerrGeometry geo_sample; ComputeGeometryScalars(SamplePos, PhysicalSpinA, PhysicalQ, 1.0, 1.0, false, geo_sample);
                vec3 U_spatial = vec3(0.0, sign(PosY) * 1.6666667 * 0.8, 0.0);
                float l_dot_u_sp = dot(geo_sample.l_down.xyz, U_spatial); float U_sp_sq = dot(U_spatial, U_spatial);
                float A = -1.0 + geo_sample.f; float B = 2.0 * geo_sample.f * l_dot_u_sp; float C = U_sp_sq + geo_sample.f * l_dot_u_sp * l_dot_u_sp + 1.0;
                float Det = B * B - 4.0 * A * C;
                if (Det < 0.0) { U_spatial = (A < 0.0) ? U_spatial * 0.5 : -1.5 * geo_sample.grad_r; l_dot_u_sp = dot(geo_sample.l_down.xyz, U_spatial); U_sp_sq = dot(U_spatial, U_spatial); C = U_sp_sq + geo_sample.f * l_dot_u_sp * l_dot_u_sp + 1.0; B = 2.0 * geo_sample.f * l_dot_u_sp; Det = max(0.0, B * B - 4.0 * A * C); }
                float Ut = (abs(A) < 1e-7) ? (-C / max(1e-19, B)) : ((B < 0.0) ? (2.0 * C / (-B + sqrt(Det))) : ((-B - sqrt(Det)) / (2.0 * A)));

                float E_emit = -dot(Sample_P_cov, vec4(U_spatial, Ut)); float FreqRatio = 1.0 / max(1e-6, E_emit);
                AccumColor.xyz *= KelvinToRgb(min(100000.0 * FreqRatio,100000.0)) * min(pow(FreqRatio, JetRedShiftIntensityExponent), JetShiftMax) * JetBrightmut * (0.5 + 0.5 * tanh(log(max(1e-6, AccretionRate)) + 1.0)); AccumColor.a *= 0.0;

                if (E_emit <= 0.0) AccumColor.rgb = vec3(max(max(AccumColor.r, AccumColor.g), AccumColor.b) + min(min(AccumColor.r, AccumColor.g), AccumColor.b)) - AccumColor.rgb;

                float aR = 1.0; float aG = 1.0 + JetReddening * 2.0; float aB = 1.0 + JetReddening * 5.0;
                float Denominator = AccumColor.r * pow(1.0 - CurrentResult.a, aR) + AccumColor.g * pow(1.0 - CurrentResult.a, aG) + AccumColor.b * pow(1.0 - CurrentResult.a, aB);
                if (Denominator > 0.000001) {
                    float Sum_rgb = (AccumColor.r + AccumColor.g + AccumColor.b) * pow(1.0 - CurrentResult.a, aG);
                    CurrentResult.r += Sum_rgb * AccumColor.r * pow(1.0 - CurrentResult.a, aR) / Denominator * pow(3.0 * (Sum_rgb * AccumColor.r * pow(1.0 - CurrentResult.a, aR) / Denominator) / ((Sum_rgb * AccumColor.r * pow(1.0 - CurrentResult.a, aR) / Denominator) + (Sum_rgb * AccumColor.g * pow(1.0 - CurrentResult.a, aG) / Denominator) + (Sum_rgb * AccumColor.b * pow(1.0 - CurrentResult.a, aB) / Denominator)), JetSaturation);
                    CurrentResult.g += Sum_rgb * AccumColor.g * pow(1.0 - CurrentResult.a, aG) / Denominator * pow(3.0 * (Sum_rgb * AccumColor.g * pow(1.0 - CurrentResult.a, aG) / Denominator) / ((Sum_rgb * AccumColor.r * pow(1.0 - CurrentResult.a, aR) / Denominator) + (Sum_rgb * AccumColor.g * pow(1.0 - CurrentResult.a, aG) / Denominator) + (Sum_rgb * AccumColor.b * pow(1.0 - CurrentResult.a, aB) / Denominator)), JetSaturation);
                    CurrentResult.b += Sum_rgb * AccumColor.b * pow(1.0 - CurrentResult.a, aB) / Denominator * pow(3.0 * (Sum_rgb * AccumColor.b * pow(1.0 - CurrentResult.a, aB) / Denominator) / ((Sum_rgb * AccumColor.r * pow(1.0 - CurrentResult.a, aR) / Denominator) + (Sum_rgb * AccumColor.g * pow(1.0 - CurrentResult.a, aG) / Denominator) + (Sum_rgb * AccumColor.b * pow(1.0 - CurrentResult.a, aB) / Denominator)), JetSaturation);
                }
                CurrentResult.a += AccumColor.a * (1.0 - CurrentResult.a);
            }
        }
    }
    return CurrentResult;
}
