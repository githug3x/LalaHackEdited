vec4 GridColorSimple(vec4 BaseColor, vec4 RayPos, vec4 LastRayPos, float PhysicalSpinA, float PhysicalQ, bool isoutgoing, float EndStepSign) {
    vec4 CurrentResult = BaseColor; if (CurrentResult.a > 0.99) return CurrentResult;
    float SignedGridRadii[5]; vec3 GridColors[5]; int GridCount = 0; float StartStepSign = EndStepSign; bool bHasCrossed = false; float t_cross = -1.0; vec3 DiskHitPos = vec3(0.0);
    if (LastRayPos.y * RayPos.y < 0.0) {
        float denom = (LastRayPos.y - RayPos.y);
        if(abs(denom) > 1e-9) { t_cross = LastRayPos.y / denom; DiskHitPos = mix(LastRayPos.xyz, RayPos.xyz, t_cross); if (length(DiskHitPos.xz) < abs(PhysicalSpinA)) { StartStepSign = -EndStepSign; bHasCrossed = true; } }
    }
    bool CheckPositive = (StartStepSign > 0.0) || (EndStepSign > 0.0); bool CheckNegative = (StartStepSign < 0.0) || (EndStepSign < 0.0);
    float HorizonDiscrim = 0.25 - PhysicalSpinA * PhysicalSpinA - PhysicalQ * PhysicalQ;
    if (CheckPositive) {
        SignedGridRadii[GridCount] = 70.0; GridColors[GridCount++] = 0.3*vec3(0.0, 1.0, 1.0);
        if (HorizonDiscrim >= 0.0) { SignedGridRadii[GridCount] = (0.5 + sqrt(HorizonDiscrim)) * 1.06; GridColors[GridCount++] = 0.3*vec3(0.0, 1.0, 0.0); SignedGridRadii[GridCount] = (0.5 - sqrt(HorizonDiscrim)) * 0.94; GridColors[GridCount++] = 0.3*vec3(1.0, 0.0, 0.0); }
    }
    if (CheckNegative) { SignedGridRadii[GridCount] = -70.0; GridColors[GridCount++] = 0.3*vec3(1.0, 0.0, 1.0); }
    vec3 O = LastRayPos.xyz; vec3 D_vec = RayPos.xyz - LastRayPos.xyz;
    for (int i = 0; i < GridCount; i++) {
        if (CurrentResult.a > 0.99) break;
        float TargetSignedR = SignedGridRadii[i]; float TargetGeoR = abs(TargetSignedR);
        vec2 roots = IntersectKerrEllipsoid(O, D_vec, TargetGeoR, PhysicalSpinA);
        float t_hits[2] = float[](roots.x, roots.y); if (t_hits[0] > t_hits[1]) { float temp = t_hits[0]; t_hits[0] = t_hits[1]; t_hits[1] = temp; }
        for (int j = 0; j < 2; j++) {
            float t = t_hits[j];
            if (t >= 0.0 && t <= 1.0) {
                float HitPointSign = bHasCrossed ? ((t > t_cross) ? EndStepSign : StartStepSign) : StartStepSign;
                if (HitPointSign * TargetSignedR < 0.0) continue;
                vec3 HitPos = O + D_vec * t; if (abs(KerrSchildRadius(HitPos, PhysicalSpinA, HitPointSign) - TargetSignedR) > 0.1 * TargetGeoR + 0.1) continue;
                vec3 PatternPos = HitPos; float PatternTime = mix(LastRayPos.w, RayPos.w, t);
                if (isoutgoing) { vec4 tempX = vec4(HitPos, PatternTime); vec4 dummyP = vec4(0.0); transformKerrSchild_YSpin(tempX, HitPointSign, dummyP, 0.5, PhysicalSpinA, PhysicalQ, true); PatternPos = tempX.xyz; PatternTime = tempX.w; }
                float Omega = GetZamoOmega(TargetSignedR, PhysicalSpinA, PhysicalQ, PatternPos.y);
                float Phi = Vec2ToTheta(normalize(PatternPos.zx), vec2(0.0, 1.0)) + Omega * PatternTime + iBlackHoleTime*GetZamoOmega(TargetSignedR, PhysicalSpinA, PhysicalQ, 0.0);
                float CosTheta = clamp(PatternPos.y / TargetGeoR, -1.0, 1.0);
                if (max(smoothstep(clamp(0.002 * min(20.0,length(PatternPos)), 0.01, 0.15) / max(0.005, sqrt(max(0.0, 1.0 - CosTheta * CosTheta))), 0.0, abs(fract(Phi / k2Pi * 24.0) - 0.5)), smoothstep(clamp(0.002 * min(20.0,length(PatternPos)), 0.01, 0.15), 0.0, abs(fract(acos(CosTheta) / kPi * 13.0) - 0.5))) > 0.01) {
                    CurrentResult.rgb += vec4(GridColors[i] * 2.0, 1.0).rgb * (max(smoothstep(clamp(0.002 * min(20.0,length(PatternPos)), 0.01, 0.15) / max(0.005, sqrt(max(0.0, 1.0 - CosTheta * CosTheta))), 0.0, abs(fract(Phi / k2Pi * 24.0) - 0.5)), smoothstep(clamp(0.002 * min(20.0,length(PatternPos)), 0.01, 0.15), 0.0, abs(fract(acos(CosTheta) / kPi * 13.0) - 0.5))) * 0.8) * (1.0 - CurrentResult.a);
                    CurrentResult.a += (max(smoothstep(clamp(0.002 * min(20.0,length(PatternPos)), 0.01, 0.15) / max(0.005, sqrt(max(0.0, 1.0 - CosTheta * CosTheta))), 0.0, abs(fract(Phi / k2Pi * 24.0) - 0.5)), smoothstep(clamp(0.002 * min(20.0,length(PatternPos)), 0.01, 0.15), 0.0, abs(fract(acos(CosTheta) / kPi * 13.0) - 0.5))) * 0.8) * (1.0 - CurrentResult.a);
                }
            }
        }
    }
    if (bHasCrossed && CurrentResult.a < 0.99) {
        vec3 PatternPosDisk = DiskHitPos;
        if (isoutgoing) { vec4 tempX = vec4(DiskHitPos, mix(LastRayPos.w, RayPos.w, t_cross)); vec4 dummyP = vec4(0.0); transformKerrSchild_YSpin(tempX, (length(DiskHitPos.xz) < abs(PhysicalSpinA)) ? -StartStepSign : StartStepSign, dummyP, 0.5, PhysicalSpinA, PhysicalQ, true); PatternPosDisk = tempX.xyz; }
        if (max(smoothstep(clamp(0.002 * length(DiskHitPos), 0.01, 0.1) / max(0.1, length(DiskHitPos.xz) / abs(PhysicalSpinA)), 0.0, abs(fract(Vec2ToTheta(normalize(PatternPosDisk.zx), vec2(0.0, 1.0)) / k2Pi * 24.0) - 0.5)), smoothstep(clamp(0.002 * length(DiskHitPos), 0.01, 0.1), 0.0, abs(fract((length(DiskHitPos.xz) / max(1e-6, abs(PhysicalSpinA))) * 5.0) - 0.5))) > 0.01) {
            CurrentResult.rgb += vec4(0.3*vec3(1.0, 1.0, 1.0) * 5.0, 1.0).rgb * (max(smoothstep(clamp(0.002 * length(DiskHitPos), 0.01, 0.1) / max(0.1, length(DiskHitPos.xz) / abs(PhysicalSpinA)), 0.0, abs(fract(Vec2ToTheta(normalize(PatternPosDisk.zx), vec2(0.0, 1.0)) / k2Pi * 24.0) - 0.5)), smoothstep(clamp(0.002 * length(DiskHitPos), 0.01, 0.1), 0.0, abs(fract((length(DiskHitPos.xz) / max(1e-6, abs(PhysicalSpinA))) * 5.0) - 0.5))) * 0.8) * (1.0 - CurrentResult.a);
            CurrentResult.a += (max(smoothstep(clamp(0.002 * length(DiskHitPos), 0.01, 0.1) / max(0.1, length(DiskHitPos.xz) / abs(PhysicalSpinA)), 0.0, abs(fract(Vec2ToTheta(normalize(PatternPosDisk.zx), vec2(0.0, 1.0)) / k2Pi * 24.0) - 0.5)), smoothstep(clamp(0.002 * length(DiskHitPos), 0.01, 0.1), 0.0, abs(fract((length(DiskHitPos.xz) / max(1e-6, abs(PhysicalSpinA))) * 5.0) - 0.5))) * 0.8) * (1.0 - CurrentResult.a);
        }
    }
    return CurrentResult;
}

vec4 GridColor(vec4 BaseColor, vec4 RayPos, vec4 LastRayPos, vec4 iP_cov, float iE_obs, float PhysicalSpinA, float PhysicalQ, bool isoutgoing, float EndStepSign) {
    vec4 CurrentResult = BaseColor; if (CurrentResult.a > 0.99) return CurrentResult;
    float SignedGridRadii[12]; int GridCount = 0; float StartStepSign = EndStepSign; bool bHasCrossed = false; float t_cross = -1.0; vec3 DiskHitPos = vec3(0.0);
    if (LastRayPos.y * RayPos.y < 0.0) {
        float denom = (LastRayPos.y - RayPos.y);
        if(abs(denom) > 1e-9) { t_cross = LastRayPos.y / denom; DiskHitPos = mix(LastRayPos.xyz, RayPos.xyz, t_cross); if (length(DiskHitPos.xz) < abs(PhysicalSpinA)) { StartStepSign = -EndStepSign; bHasCrossed = true; } }
    }
    float HorizonDiscrim = 0.25 - PhysicalSpinA * PhysicalSpinA - PhysicalQ * PhysicalQ;
    if (StartStepSign > 0.0 || EndStepSign > 0.0) { SignedGridRadii[GridCount++] = (0.5 + sqrt(max(0.0, HorizonDiscrim))) * 1.06; SignedGridRadii[GridCount++] = 20.0; if (HorizonDiscrim >= 0.0) { SignedGridRadii[GridCount++] = (0.5 - sqrt(HorizonDiscrim)) * 0.94; } }
    if (StartStepSign < 0.0 || EndStepSign < 0.0) { SignedGridRadii[GridCount++] = -3.0; SignedGridRadii[GridCount++] = -10.0; }
    vec3 O = LastRayPos.xyz; vec3 D_vec = RayPos.xyz - LastRayPos.xyz;
    for (int i = 0; i < GridCount; i++) {
        if (CurrentResult.a > 0.99) break;
        float TargetSignedR = SignedGridRadii[i]; float TargetGeoR = abs(TargetSignedR);
        vec2 roots = IntersectKerrEllipsoid(O, D_vec, TargetGeoR, PhysicalSpinA);
        float t_hits[2] = float[](roots.x, roots.y); if (t_hits[0] > t_hits[1]) { float temp = t_hits[0]; t_hits[0] = t_hits[1]; t_hits[1] = temp; }
        for (int j = 0; j < 2; j++) {
            float t = t_hits[j];
            if (t >= 0.0 && t <= 1.0) {
                float HitPointSign = bHasCrossed ? ((t > t_cross) ? EndStepSign : StartStepSign) : StartStepSign;
                if (HitPointSign * TargetSignedR < 0.0) continue;
                vec3 HitPos = O + D_vec * t; if (abs(KerrSchildRadius(HitPos, PhysicalSpinA, HitPointSign) - TargetSignedR) > 0.1 * TargetGeoR + 0.1) continue;
                float HitTime = mix(LastRayPos.w, RayPos.w, t);
                float Omega = GetZamoOmega(TargetSignedR, PhysicalSpinA, PhysicalQ, HitPos.y);
                KerrGeometry geo_hit; ComputeGeometryScalars(HitPos, PhysicalSpinA, PhysicalQ, 1.0, HitPointSign, isoutgoing, geo_hit);
                vec4 U_zamo_unnorm = vec4(Omega * vec3(HitPos.z, 0.0, -HitPos.x), 1.0);
                float Shift = 1.0 / max(1e-6, abs(-dot(iP_cov, U_zamo_unnorm / sqrt(max(1e-9, abs(dot(U_zamo_unnorm, LowerIndex(U_zamo_unnorm, geo_hit))))))));
                vec3 PatternPos = HitPos; float PatternTime = HitTime;
                if (isoutgoing) { vec4 tempX = vec4(HitPos, HitTime); vec4 dummyP = vec4(0.0); transformKerrSchild_YSpin(tempX, HitPointSign, dummyP, 0.5, PhysicalSpinA, PhysicalQ, true); PatternPos = tempX.xyz; PatternTime = tempX.w; }
                float CosTheta = clamp(PatternPos.y / TargetGeoR, -1.0, 1.0);
                if (max(smoothstep(clamp(0.001 * length(PatternPos), 0.01, 0.1) / max(0.005, sqrt(max(0.0, 1.0 - CosTheta * CosTheta))), 0.0, abs(fract((Vec2ToTheta(normalize(PatternPos.zx), vec2(0.0, 1.0)) + Omega * PatternTime + iBlackHoleTime*GetZamoOmega(TargetSignedR, PhysicalSpinA, PhysicalQ, 1.0)) / k2Pi * 24.0) - 0.5)), smoothstep(clamp(0.001 * length(PatternPos), 0.01, 0.1), 0.0, abs(fract(acos(CosTheta) / kPi * 12.0) - 0.5))) > 0.01) {
                    CurrentResult.rgb += vec4(KelvinToRgb(6500.0 * Shift) * min(1.5 * pow(Shift, 4.0), 20.0), 1.0).rgb * (max(smoothstep(clamp(0.001 * length(PatternPos), 0.01, 0.1) / max(0.005, sqrt(max(0.0, 1.0 - CosTheta * CosTheta))), 0.0, abs(fract((Vec2ToTheta(normalize(PatternPos.zx), vec2(0.0, 1.0)) + Omega * PatternTime + iBlackHoleTime*GetZamoOmega(TargetSignedR, PhysicalSpinA, PhysicalQ, 1.0)) / k2Pi * 24.0) - 0.5)), smoothstep(clamp(0.001 * length(PatternPos), 0.01, 0.1), 0.0, abs(fract(acos(CosTheta) / kPi * 12.0) - 0.5))) * 0.5) * (1.0 - CurrentResult.a);
                    CurrentResult.a += (max(smoothstep(clamp(0.001 * length(PatternPos), 0.01, 0.1) / max(0.005, sqrt(max(0.0, 1.0 - CosTheta * CosTheta))), 0.0, abs(fract((Vec2ToTheta(normalize(PatternPos.zx), vec2(0.0, 1.0)) + Omega * PatternTime + iBlackHoleTime*GetZamoOmega(TargetSignedR, PhysicalSpinA, PhysicalQ, 1.0)) / k2Pi * 24.0) - 0.5)), smoothstep(clamp(0.001 * length(PatternPos), 0.01, 0.1), 0.0, abs(fract(acos(CosTheta) / kPi * 12.0) - 0.5))) * 0.5) * (1.0 - CurrentResult.a);
                }
            }
        }
    }
    if (bHasCrossed && CurrentResult.a < 0.99) {
        vec3 PatternPosDisk = DiskHitPos;
        if (isoutgoing) { vec4 tempX = vec4(DiskHitPos, mix(LastRayPos.w, RayPos.w, t_cross)); vec4 dummyP = vec4(0.0); transformKerrSchild_YSpin(tempX, (length(DiskHitPos.xz) < abs(PhysicalSpinA)) ? -StartStepSign : StartStepSign, dummyP, 0.5, PhysicalSpinA, PhysicalQ, true); PatternPosDisk = tempX.xyz; }
        if (max(smoothstep(clamp(0.001 * length(DiskHitPos), 0.01, 0.1) / max(0.1, length(DiskHitPos.xz) / abs(PhysicalSpinA)), 0.0, abs(fract(Vec2ToTheta(normalize(PatternPosDisk.zx), vec2(0.0, 1.0)) / k2Pi * 24.0) - 0.5)), smoothstep(clamp(0.001 * length(DiskHitPos), 0.01, 0.1), 0.0, abs(fract((length(DiskHitPos.xz) / max(1e-6, abs(PhysicalSpinA))) * 5.0) - 0.5))) > 0.01) {
            float Shift = 1.0 / max(1e-6, abs(-dot(iP_cov, vec4(0.0, 0.0, 0.0, 1.0))));
            CurrentResult.rgb += vec4(KelvinToRgb(6500.0 * Shift) * min(2.0 * pow(Shift, 4.0), 30.0), 1.0).rgb * (max(smoothstep(clamp(0.001 * length(DiskHitPos), 0.01, 0.1) / max(0.1, length(DiskHitPos.xz) / abs(PhysicalSpinA)), 0.0, abs(fract(Vec2ToTheta(normalize(PatternPosDisk.zx), vec2(0.0, 1.0)) / k2Pi * 24.0) - 0.5)), smoothstep(clamp(0.001 * length(DiskHitPos), 0.01, 0.1), 0.0, abs(fract((length(DiskHitPos.xz) / max(1e-6, abs(PhysicalSpinA))) * 5.0) - 0.5))) * 0.5) * (1.0 - CurrentResult.a);
            CurrentResult.a += (max(smoothstep(clamp(0.001 * length(DiskHitPos), 0.01, 0.1) / max(0.1, length(DiskHitPos.xz) / abs(PhysicalSpinA)), 0.0, abs(fract(Vec2ToTheta(normalize(PatternPosDisk.zx), vec2(0.0, 1.0)) / k2Pi * 24.0) - 0.5)), smoothstep(clamp(0.001 * length(DiskHitPos), 0.01, 0.1), 0.0, abs(fract((length(DiskHitPos.xz) / max(1e-6, abs(PhysicalSpinA))) * 5.0) - 0.5))) * 0.5) * (1.0 - CurrentResult.a);
        }
    }
    return CurrentResult;
}

bool IsAccretionDiskVisible(float InterR, float OuterR, float Thin, float Hopper, float Bright, float Dark) {
    if (InterR >= OuterR) return false;
    if (Thin <= 0.0 && Hopper == 0.0) return false;
    if (Bright <= 0.0 && Dark < 0.0) return false;
    return true;
}

bool IsJetVisible(float AccretionRate, float JetBright) {
    if (AccretionRate < 1e-2) return false;
    if (JetBright <= 0.0) return false;
    return true;
}

float SolveCubicMaxReal(float P, float K) {
    if (P >= 0.0) return 0.0;
    return 2.0 * sqrt(-P / 3.0) * cos(acos(clamp((3.0 * K) / (2.0 * P) * sqrt(-3.0 / P), -1.0, 1.0)) / 3.0);
}

float SolveQuarticU(float M, float Q, float a, float sign_term, bool is_max_root) {
    float M2 = M * M; float Q2 = Q * Q;
    float c2 = 2.0 * Q2 - 3.0 * M2; float c1 = sign_term * (-2.0 * a * M2); float c0 = Q2 * Q2 - M2 * Q2;
    float u = is_max_root ? 2.2 * M : 0.8 * M;
    for(int i=0; i<8; i++) {
        float f  = u*u*u*u + c2*u*u + c1*u + c0;
        float df = 4.0*u*u*u + 2.0*c2*u + c1;
        if (abs(df) < 1e-6) break;
        u = u - f / df;
    }
    return abs(u);
}

float GetDropFrameAngle(float SinThetaStat, float CosThetaStat, float r, float M, float Q, float a, int ObserverMode) {
    if (ObserverMode == 0) return atan(SinThetaStat, CosThetaStat);
    float v_sq = (1.0+0.05*a)*min(0.9999, max(0.0, (2.0 * M * r - Q * Q) * (r*r + a*a) / max(1e-9, r*r * (r*r + a*a) + a*a * (2.0 * M * r - Q * Q))));
    return atan(SinThetaStat * sqrt(max(0.0, 1.0 - v_sq)), CosThetaStat + sqrt(v_sq));
}

float GetShadowHalfAngleRN(float r, float M, float Q, int ObserverMode) {
    float r_ps = 0.5 * (3.0 * M + sqrt(max(0.0, 9.0 * M*M - 8.0 * Q*Q)));
    float sin_theta_stat = (r_ps / sqrt(max(1e-6, 1.0 - 2.0 * M / r_ps + Q*Q / (r_ps * r_ps))) / r) * sqrt(max(0.0, 1.0 - 2.0 * M / r + Q*Q / (r*r)));
    return GetDropFrameAngle(sin_theta_stat, ((r >= r_ps - 1e-4) ? 1.0 : -1.0) * sqrt(max(0.0, 1.0 - sin_theta_stat * sin_theta_stat)), r, M, Q, 0.0, ObserverMode);
}
