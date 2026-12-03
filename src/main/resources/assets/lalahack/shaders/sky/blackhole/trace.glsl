struct TraceResult {
    vec3  EscapeDir;
    float FreqShift;
    float Status;
    vec4  AccumColor;
    float CurrentSign;
};

TraceResult TraceRay(vec2 FragUv, vec3 ViewDirLocal, mat4 iInverseCamRot, vec4 iBlackHoleRelativePosRs, vec4 iBlackHoleRelativeDiskNormal, vec4 iBlackHoleRelativeDiskTangen, float iUniverseSign)
{
    TraceResult res; res.EscapeDir = vec3(0.0); res.FreqShift = 0.0; res.Status = 0.0; res.AccumColor = vec4(0.0);
    bool bDeferredShadowCulling = false;


    float iSpinclamp = clamp(iSpin, -0.99, 0.99); float a2 = iSpinclamp * iSpinclamp; float abs_a = abs(iSpinclamp);
    float common_term = pow(1.0 - a2, 1.0/3.0); float Z1 = 1.0 + common_term * (pow(1.0 + abs_a, 1.0/3.0) + pow(1.0 - abs_a, 1.0/3.0));
    float Rms_M = 3.0 + sqrt(3.0 * a2 + Z1 * Z1) - (sign(iSpinclamp) * sqrt(max(0.0, (3.0 - Z1) * (3.0 + Z1 + 2.0 * sqrt(3.0 * a2 + Z1 * Z1)))));
    float AccretionEffective = sqrt(max(0.001, 1.0 - (2.0 / 3.0) / Rms_M));

    float DiskArgument = 1.52491e30 / iBlackHoleMassSol * (iMu / AccretionEffective) * (iAccretionRate);
    float PeakTemperature = pow(DiskArgument * 0.05665278, 0.25);

    float PhysicalSpinA = iSpin * CONST_M; float PhysicalQ = iQ * CONST_M;
    float HorizonDiscrim = 0.25 - PhysicalSpinA * PhysicalSpinA - PhysicalQ * PhysicalQ;
    float EventHorizonR = 0.5 + sqrt(max(0.0, HorizonDiscrim));
    float InnerHorizonR = 0.5 - sqrt(max(0.0, HorizonDiscrim));
    bool bIsNakedSingularity = HorizonDiscrim < 0.0;

    float RaymarchingBoundary = max(max(iOuterRadiusRs + 1.0, 501.0), iSpin * 2.0);
    float ShiftMax = 1.0;
    float CurrentUniverseSign = iUniverseSign;
    if (iBlackHoleMassSol < 0.0) CurrentUniverseSign = -CurrentUniverseSign;

    vec3 CamToBHVecVisual = (iInverseCamRot * vec4(iBlackHoleRelativePosRs.xyz, 0.0)).xyz;
    vec3 RayPosWorld = -CamToBHVecVisual;
    vec3 DiskNormalWorld = normalize((iInverseCamRot * vec4(iBlackHoleRelativeDiskNormal.xyz, 0.0)).xyz);
    vec3 DiskTangentWorld = normalize((iInverseCamRot * vec4(iBlackHoleRelativeDiskTangen.xyz, 0.0)).xyz);

    vec3 BH_Y = normalize(DiskNormalWorld); vec3 BH_X = normalize(DiskTangentWorld); BH_X = normalize(BH_X - dot(BH_X, BH_Y) * BH_Y); vec3 BH_Z = normalize(cross(BH_X, BH_Y));
    mat3 LocalToWorldRot = mat3(BH_X, BH_Y, BH_Z); mat3 WorldToLocalRot = transpose(LocalToWorldRot);

    vec3 RayPosLocal = WorldToLocalRot * RayPosWorld;
    vec3 RayDirWorld_Geo = WorldToLocalRot * normalize((iInverseCamRot * vec4(ViewDirLocal, 0.0)).xyz);

    vec4 Result = vec4(0.0); bool bShouldContinueMarchRay = true; bool bWaitCalBack = false;
    float DistanceToBlackHole = length(RayPosLocal);

    if (DistanceToBlackHole > RaymarchingBoundary) {
        vec3 O = RayPosLocal; vec3 D = RayDirWorld_Geo; float r = RaymarchingBoundary - 1.0;
        float b = dot(O, D); float c = dot(O, O) - r * r; float delta = b * b - c;
        if (delta < 0.0) { bShouldContinueMarchRay = false; bWaitCalBack = true; }
        else {
            float tEnter = -b - sqrt(delta);
            if (tEnter > 0.0) RayPosLocal = O + D * tEnter;
            else if (-b + sqrt(delta) <= 0.0) { bShouldContinueMarchRay = false; bWaitCalBack = true; }
        }
    }

    vec4 X = vec4(RayPosLocal, 0.0); vec4 P_cov = vec4(0.0,0.0,0.0,-1.0);
    float E_conserved = 1.0; vec3 RayDir = RayDirWorld_Geo; vec3 LastDir = RayDir; vec3 LastPos = RayPosLocal;
    float GravityFade = CubicInterpolate(max(min(1.0 - (length(RayPosLocal) - 100.0) / (RaymarchingBoundary - 100.0), 1.0), 0.0));

#ifndef SKY_GEOMETRY_ONLY
    if (iEnableHeatHaze == 1 && iInWhichUniverse==0 && CurrentUniverseSign>0.0) {
        vec3 pos_Rg_Start = X.xyz; vec3 rayDirNorm = normalize(RayDir);
        float totalProbeDist = float(HAZE_PROBE_STEPS) * HAZE_STEP_SIZE;
        float hazeTime = mod(iBlackHoleTime, 1000.0);

        if (IsInHazeBoundingVolume(pos_Rg_Start, totalProbeDist, iOuterRadiusRs)) {
            vec3 accumulatedForce = vec3(0.0); float totalWeight = 0.0;
            for (int i = 0; i < HAZE_PROBE_STEPS; i++) {
                float t = float(i+1) / float(HAZE_PROBE_STEPS);
                float weight = min(min(3.0*t, 1.0), 3.05 - 3.0*t);
                accumulatedForce += GetHazeForce(pos_Rg_Start + rayDirNorm * (float(i + 1) * HAZE_STEP_SIZE), hazeTime, PhysicalSpinA, PhysicalQ, iInterRadiusRs, iOuterRadiusRs, iThinRs, iHopper, iAccretionRate) * weight;
                totalWeight += weight;
            }
            vec3 avgHazeForce = accumulatedForce / max(0.001, totalWeight);
            if (dot(avgHazeForce, avgHazeForce) > 1e-10) {
                RayDir = normalize(RayDir + (avgHazeForce - dot(avgHazeForce, rayDirNorm) * rayDirNorm) * HAZE_STRENGTH * 25.0 * 0.1);
                LastDir = RayDir;
            }
        }
    }
#endif

    bool isoutgoing = false;
    if (bShouldContinueMarchRay) {
       P_cov = GetInitialMomentum(RayDir, X, iObserverMode, iUniverseSign, PhysicalSpinA, PhysicalQ, GravityFade, isoutgoing);
       if (P_cov == vec4(114514.0) && iWhitehole == 1) {
           isoutgoing = true;
           P_cov = GetInitialMomentum(RayDir, X, iObserverMode, iUniverseSign, PhysicalSpinA, PhysicalQ, GravityFade, isoutgoing);
       }
    }
    if (P_cov == vec4(114514.0)) { bShouldContinueMarchRay = false; bWaitCalBack = false; Result = vec4(0.0,0.0,0.0,1.0); }

    vec2 WP_CamX = vec2(0.0); vec2 WP_CamY = vec2(0.0); vec2 StokesQU = vec2(0.0);

    if (bShouldContinueMarchRay && iPolarization != 0) {
        vec4 X_wp = X; vec4 P_cov_wp = P_cov;
        if (isoutgoing) transformKerrSchild_YSpin(X_wp, CurrentUniverseSign, P_cov_wp, CONST_M, PhysicalSpinA, PhysicalQ, true);
        KerrGeometry geo_wp; ComputeGeometryScalars(X_wp.xyz, PhysicalSpinA, PhysicalQ, GravityFade, CurrentUniverseSign, false, geo_wp);
        vec4 P_up_wp = RaiseIndex(P_cov_wp, geo_wp);

        vec4 U_up; float g_tt = -1.0 + geo_wp.f; U_up = vec4(0.0, 0.0, 0.0, 1.0 / sqrt(max(1e-9, -g_tt)));
        if (iObserverMode == 1) {
            float r = geo_wp.r; float a = PhysicalSpinA; float y_phys = X_wp.y;
            float rho2 = geo_wp.r2 + geo_wp.a2 * (y_phys * y_phys) / (geo_wp.r2 + 1e-9);
            float MassChargeTerm = 2.0 * CONST_M * r - PhysicalQ * PhysicalQ;
            float Xi = sqrt(max(0.0, MassChargeTerm * (geo_wp.r2 + geo_wp.a2)));
            float DenomPhi = rho2 * (MassChargeTerm + Xi);
            float U_phi_KS = (abs(DenomPhi) > 1e-9) ? (-MassChargeTerm * a / DenomPhi) : 0.0;
            float U_r_KS = -Xi / max(1e-9, rho2);
            float inv_r2_a2 = 1.0 / (geo_wp.r2 + geo_wp.a2);
            vec3 U_spatial = vec3((r * X_wp.x - a * X_wp.z) * inv_r2_a2 * U_r_KS + X_wp.z * U_phi_KS, (X_wp.y / r) * U_r_KS, (r * X_wp.z + a * X_wp.x) * inv_r2_a2 * U_r_KS - X_wp.x * U_phi_KS);
            float l_dot_u_spatial = dot(geo_wp.l_down.xyz, U_spatial); float U_spatial_sq = dot(U_spatial, U_spatial);
            float A = -1.0 + geo_wp.f; float B = 2.0 * geo_wp.f * l_dot_u_spatial; float C = U_spatial_sq + geo_wp.f * (l_dot_u_spatial * l_dot_u_spatial) + 1.0;
            float Det = max(0.0, B*B - 4.0 * A * C);
            U_up = mix(vec4(0.0, 0.0, 0.0, 1.0 / sqrt(max(1e-9, -g_tt))), vec4(U_spatial, (abs(A) < 1e-7) ? (-C / max(1e-19, B)) : ((B < 0.0) ? (2.0 * C / (-B + sqrt(Det))) : ((-B - sqrt(Det)) / (2.0 * A)))), GravityFade);
        } else if (iObserverMode == 2 || iObserverMode == 3) {
            vec3 v_in = (iObserverMode == 2) ? iCameraVelocity : -iCameraVelocity; if (any(isnan(v_in)) || any(isinf(v_in))) v_in = vec3(0.0);
            vec4 V_up = vec4(v_in, 1.0); vec4 V_down = LowerIndex(V_up, geo_wp);
            if (dot(V_up, V_down) < 0.0) U_up = V_up * inversesqrt(-dot(V_up, V_down));
        }
        vec4 U_down = LowerIndex(U_up, geo_wp); float E_obs = -dot(P_up_wp, U_down);

        vec4 R_up = vec4(WorldToLocalRot * (iInverseCamRot * vec4(vec3(1.0, 0.0, 0.0), 0.0)).xyz, 0.0);
        vec4 Y_up = vec4(WorldToLocalRot * (iInverseCamRot * vec4(vec3(0.0, 1.0, 0.0), 0.0)).xyz, 0.0);

        R_up += dot(R_up, U_down) * U_up; Y_up += dot(Y_up, U_down) * U_up;
        vec4 D_down = LowerIndex(P_up_wp - E_obs * U_up, geo_wp);
        float invE2 = 1.0 / max(1e-12, E_obs * E_obs);

        vec4 FX_up = R_up - (dot(R_up, D_down) * invE2) * (P_up_wp - E_obs * U_up);
        vec4 FY_up = Y_up - (dot(Y_up, D_down) * invE2) * (P_up_wp - E_obs * U_up);
        vec4 FX_down = LowerIndex(FX_up, geo_wp); vec4 FY_down = LowerIndex(FY_up, geo_wp);

        FX_down /= sqrt(max(1e-12, dot(FX_up, FX_down))); FY_down /= sqrt(max(1e-12, dot(FY_up, FY_down)));
        float r_start = KerrSchildRadius(X_wp.xyz, PhysicalSpinA, CurrentUniverseSign);
        WP_CamX = GetWalkerPenrose(X_wp, P_cov_wp, FX_down, PhysicalSpinA, PhysicalQ, r_start);
        WP_CamY = GetWalkerPenrose(X_wp, P_cov_wp, FY_down, PhysicalSpinA, PhysicalQ, r_start);
    }

    E_conserved = -P_cov.w;
    float TerminationR = -1.0; float CameraStartR = KerrSchildRadius(RayPosLocal, PhysicalSpinA, CurrentUniverseSign);

    if (CurrentUniverseSign > 0.0) {
        if (iObserverMode == 0) {
            float CosThetaSq = (RayPosLocal.y * RayPosLocal.y) / (CameraStartR * CameraStartR + 1e-20);
            float SL_Discrim = 0.25 - PhysicalQ * PhysicalQ - PhysicalSpinA * PhysicalSpinA * CosThetaSq;
            if (SL_Discrim >= 0.0 && CameraStartR < 0.5 + sqrt(SL_Discrim) && CameraStartR > 0.5 - sqrt(SL_Discrim)) { bShouldContinueMarchRay = false; bWaitCalBack = false; Result = vec4(0.0, 0.0, 0.0, 1.0); }
        }
        if (!bIsNakedSingularity && CurrentUniverseSign > 0.0 && iWhitehole==0) {
            if (CameraStartR > EventHorizonR) TerminationR = EventHorizonR;
            else if (CameraStartR > InnerHorizonR) TerminationR = InnerHorizonR;
        }
    }

    float AbsSpin = abs(CONST_M * iSpin); float Q2 = iQ * iQ * CONST_M * CONST_M;
    float r = 2.0 * CONST_M * (1.0 + cos(0.66666667 * acos(clamp(-abs(iSpin), -1.0, 1.0))));
    for(int k=0; k<3; k++) {
        float sqrt_term = sqrt(max(0.0001, CONST_M * r - Q2));
        float f = r*r - 3.0*CONST_M*r + 2.0*Q2 + 2.0 * AbsSpin * sqrt_term;
        float df = 2.0*r - 3.0*CONST_M + AbsSpin * CONST_M / sqrt_term;
        if(abs(df) < 0.00001) break; r = r - f / df;
    }
    float ProgradePhotonRadius = r;

    float AbsSpinA = abs(CONST_M * iSpin); bool bIsRot = AbsSpinA > 1e-5;
    if (!bIsNakedSingularity && CurrentUniverseSign > 0.0 && bShouldContinueMarchRay && iGrid==0 && iWhitehole==0 && (iObserverMode==0 || iObserverMode==1) && iEnableShadowCulling==1) {
        float CullingStartRadius = bIsRot ? ((SolveQuarticU(CONST_M, PhysicalQ, AbsSpinA, 1.0, true)*SolveQuarticU(CONST_M, PhysicalQ, AbsSpinA, 1.0, true) + PhysicalQ * PhysicalQ) / CONST_M + 0.05) : (1.005 * EventHorizonR);
        if (CameraStartR > CullingStartRadius) {
            vec3 ToCenterDir = -normalize(RayPosLocal); float CosAlpha = dot(normalize(RayDir), ToCenterDir); float RayAngle = acos(clamp(CosAlpha, -1.0, 1.0));
            if (RayAngle < (2.5 + 1.1 * abs(iSpin) - 0.5*iQ) * (2.0 * CONST_M) / max(1e-6, CameraStartR) || CameraStartR < 3.0*EventHorizonR) {
                bool bHitShadow = false;
                if (!bIsRot) {
                    if (RayAngle < GetShadowHalfAngleRN(CameraStartR, CONST_M, PhysicalQ, iObserverMode) * SHADOW_SIZE_MULTIPLIER) bHitShadow = true;
                } else {
                    float M = CONST_M; float Q = PhysicalQ; float a = PhysicalSpinA; float a_abs = AbsSpinA; float r_p = M + SolveCubicMaxReal(a_abs*a_abs + 2.0*Q*Q - 3.0*M*M, 2.0*Q*Q*M + 2.0*M*a_abs*a_abs - 2.0*M*M*M);
                    float SinOF_Stat = sqrt(max(0.0, (2.0*r_p*(r_p*r_p + a_abs*a_abs))/(r_p - M))) * sqrt(max(0.0, CameraStartR*CameraStartR - 2.0*M*CameraStartR + a_abs*a_abs + Q*Q)) / (CameraStartR*CameraStartR + a_abs*a_abs);
                    float AngleOF = GetDropFrameAngle(SinOF_Stat, sqrt(max(0.0, 1.0 - SinOF_Stat * SinOF_Stat)), CameraStartR, M, Q, a_abs, iObserverMode);
                    float LatFactor = abs(X.y) / length(X.xyz);
                    if (LatFactor > 0.99999) { if (RayAngle < AngleOF * SHADOW_SIZE_MULTIPLIER) bHitShadow = true; }
                    else {
                        float u_A = SolveQuarticU(M, Q, a_abs, -1.0, true); float r_A_rad = (u_A * u_A + Q*Q) / M;
                        float u_B = SolveQuarticU(M, Q, a_abs, 1.0, true); float r_B_rad = (u_B * u_B + Q*Q) / M;
                        float safe_a = max(1e-5, a_abs);
                        float xi_A = (r_A_rad * r_A_rad * (3.0 * M - r_A_rad) - a_abs*a_abs * (M + r_A_rad) - 2.0 * Q*Q * r_A_rad) / max(1e-9, safe_a * (r_A_rad - M));
                        float xi_B = (r_B_rad * r_B_rad * (3.0 * M - r_B_rad) - a_abs*a_abs * (M + r_B_rad) - 2.0 * Q*Q * r_B_rad) / max(1e-9, safe_a * (r_B_rad - M));
                        float g_tt_stat = -(1.0 - (2.0 * M * CameraStartR - Q*Q) / (CameraStartR * CameraStartR));
                        float gtphi_stat = -a_abs * (2.0 * M * CameraStartR - Q*Q) / (CameraStartR * CameraStartR);
                        float InvSqrtD = 1.0 / sqrt(max(1e-9, gtphi_stat * gtphi_stat - g_tt_stat * ((CameraStartR * CameraStartR) + a_abs*a_abs + (2.0 * M * CameraStartR - Q*Q) * a_abs*a_abs / (CameraStartR * CameraStartR))));
                        float TwistCorrection = safe_a * CameraStartR / max(1e-5, CameraStartR*CameraStartR - 2.0*M*CameraStartR + a_abs*a_abs + Q*Q);

                        float AngleOA0 = GetDropFrameAngle(abs((xi_A + TwistCorrection) * g_tt_stat + gtphi_stat) * InvSqrtD, sqrt(max(0.0, 1.0 - pow(abs((xi_A + TwistCorrection) * g_tt_stat + gtphi_stat) * InvSqrtD, 2.0))), CameraStartR, M, Q, a_abs, iObserverMode);
                        float AngleOB0 = GetDropFrameAngle(abs((xi_B + TwistCorrection) * g_tt_stat + gtphi_stat) * InvSqrtD, sqrt(max(0.0, 1.0 - pow(abs((xi_B + TwistCorrection) * g_tt_stat + gtphi_stat) * InvSqrtD, 2.0))), CameraStartR, M, Q, a_abs, iObserverMode);
                        float AngleOE0 = GetDropFrameAngle(abs(((1.6666-2.0/CameraStartR) * safe_a + TwistCorrection) * g_tt_stat + gtphi_stat) * InvSqrtD, sqrt(max(0.0, 1.0 - pow(abs(((1.6666-2.0/CameraStartR) * safe_a + TwistCorrection) * g_tt_stat + gtphi_stat) * InvSqrtD, 2.0))), CameraStartR, M, Q, a_abs, iObserverMode);

                        float AngleOA = mix(AngleOA0, AngleOF, clamp(tan(LatFactor*1.48)/10.98338,0.0,1.0));
                        float AngleOB = mix(AngleOB0, AngleOF, pow(LatFactor, 2.5));
                        float AngleEC = mix(GetShadowHalfAngleRN(CameraStartR, M, Q, iObserverMode), AngleOF, pow(LatFactor, 0.75));
                        float AngleOE = mix(AngleOE0, 0.0, pow(LatFactor, 6.0));

                        float AberrationShift = (iObserverMode == 1) ? 2.0*0.6666*a_abs*GetDropFrameAngle(abs(gtphi_stat) * InvSqrtD * sqrt(max(0.0, 1.0 - LatFactor * LatFactor)), sqrt(max(0.0, 1.0 - pow(abs(gtphi_stat) * InvSqrtD * sqrt(max(0.0, 1.0 - LatFactor * LatFactor)), 2.0))), CameraStartR, M, Q, a_abs, iObserverMode) : 0.0;

                        vec3 ScreenUp = normalize(vec3(0.0, 1.0, 0.0) - dot(vec3(0.0, 1.0, 0.0), ToCenterDir) * ToCenterDir);
                        float dx = dot(normalize(RayDir - dot(RayDir, ToCenterDir) * ToCenterDir), cross(ToCenterDir, ScreenUp)) * RayAngle - ((abs(a) < 1e-9 ? 1.0 : sign(a)) * (AngleOE + AberrationShift));

                        float CurrentHRadius = (dx * (abs(a) < 1e-9 ? 1.0 : sign(a)) > 0.0) ? max(1e-5, AngleOB - AngleOE) : (0.99*(AngleOA + AngleOE) * (1.0+25.0*clamp(1.0-((CameraStartR-30.0)/(80.0-30.0)),0.0,1.0)*(1.0-2.0*LatFactor)*(1.0-pow(abs(iQ),0.1))*pow(clamp(a_abs / CONST_M - 0.98,0.0,0.02),2.0)));
                        float CurrentVRadius = AngleEC * ((dx * (abs(a) < 1e-9 ? 1.0 : sign(a)) > 0.0) ? 1.0 : (1.0 + 0.36 * pow(clamp(abs(dx) / (0.99*(AngleOA + AngleOE)), 0.0, 1.0), 3.5) * pow(1.0 - LatFactor, 1.0) * clamp((a_abs / CONST_M - 0.9) / 0.1, 0.0, 1.0) * clamp(1.0-((CameraStartR-30.0)/(80.0-30.0)),0.0,1.0)));

                        if ((dx*dx) / (CurrentHRadius*CurrentHRadius) + (dot(normalize(RayDir - dot(RayDir, ToCenterDir) * ToCenterDir), ScreenUp) * RayAngle * dot(normalize(RayDir - dot(RayDir, ToCenterDir) * ToCenterDir), ScreenUp) * RayAngle) / (CurrentVRadius*CurrentVRadius) < SHADOW_SIZE_MULTIPLIER * SHADOW_SIZE_MULTIPLIER) bHitShadow = true;
                    }
                }
                if (bHitShadow) {
                    if (!IsAccretionDiskVisible(iInterRadiusRs, iOuterRadiusRs, iThinRs, iHopper, iBrightmut, iDarkmut) && !IsJetVisible(iAccretionRate, iJetBrightmut)) {
                        res.AccumColor = vec4(0.0, 0.0, 0.0, 1.0); res.Status = 3.0; res.CurrentSign = CurrentUniverseSign; res.EscapeDir = vec3(0.0); res.FreqShift = 1.0; return res;
                    } else if (max(iInterRadiusRs, 1.05 * EventHorizonR) > TerminationR) {
                        TerminationR = max(iInterRadiusRs, 1.05 * EventHorizonR); bDeferredShadowCulling = true;
                    }
                }
            }
        }
    }

    float MaxStep = (iWhitehole==1) ? 1145.0 : ((bIsNakedSingularity) ? 450.0 : (150.0+300.0/(1.0+1000.0*pow(1.0-iSpin*iSpin-iQ*iQ, 2.0))));
    int Count = 0; float lastR = 0.0; bool bIntoOutHorizon = false; bool bIntoInHorizon = false; bool bEscapeOutHorizon = false; bool bEscapeInHorizon = false; int universeoffset=0;
    if(iWhitehole == 1 && !bIsNakedSingularity && CameraStartR < InnerHorizonR) universeoffset++;
    float LastDr = 0.0; int RadialTurningCounts = 0; float RayMarchPhase = RandomStep(FragUv, iTime); float ThetaInShell=0.0; bool shiftinout=false;
#ifdef SKY_STABLE_SAMPLING
    RayMarchPhase = RandomStep(ViewDirLocal.xy + ViewDirLocal.z, 0.0);
#endif
    vec4 LastX_ingoing; vec4 X_ingoing = X; vec4 P_cov_ingoing = P_cov; vec4 LastP_cov_ingoing = P_cov_ingoing;
    if(P_cov == vec4(0.0,0.0,0.0,-1.0)) { P_cov_ingoing.xyz = -RayDir; } else {
        if (isoutgoing) transformKerrSchild_YSpin(X_ingoing, CurrentUniverseSign, P_cov_ingoing, CONST_M, PhysicalSpinA, PhysicalQ, isoutgoing);
        LastX_ingoing = X_ingoing; LastP_cov_ingoing = P_cov_ingoing;
    }

    while (bShouldContinueMarchRay) {
        DistanceToBlackHole = length(X.xyz);
        if (DistanceToBlackHole > RaymarchingBoundary) { bShouldContinueMarchRay = false; bWaitCalBack = true; break; }

        KerrGeometry geo; ComputeGeometryScalars(X.xyz, PhysicalSpinA, PhysicalQ, GravityFade, CurrentUniverseSign, isoutgoing, geo);
        if (CurrentUniverseSign > 0.0 && geo.r < TerminationR && !bIsNakedSingularity && TerminationR != -1.0 && iWhitehole==0) { bShouldContinueMarchRay = false; bWaitCalBack = false; break; }
        if (Count > int(float(MaxStep)*iQuality*(1.0+0.3*iQuality))) { bShouldContinueMarchRay = false; bWaitCalBack = false; if(bIsNakedSingularity&&RadialTurningCounts <= 2) bWaitCalBack = true; break; }

        State s0; s0.X = X; s0.P = P_cov; State k1 = GetDerivativesAnalytic(s0, PhysicalSpinA, PhysicalQ, GravityFade, isoutgoing, geo);
        float CurrentDr = dot(geo.grad_r, k1.X.xyz); shiftinout = false;
        if (Count > 0 && CurrentDr * LastDr < 0.0) RadialTurningCounts++;
        if (Count==0) lastR = geo.r;

        {
            vec4 P_contra = RaiseIndex(P_cov, geo); float current_Sum = dot(abs(P_contra), vec4(1.0));
            vec4 test_X = X; vec4 test_P = P_cov; transformKerrSchild_YSpin(test_X, CurrentUniverseSign, test_P, CONST_M, PhysicalSpinA, PhysicalQ, isoutgoing);
            KerrGeometry test_geo; ComputeGeometryScalars(test_X.xyz, PhysicalSpinA, PhysicalQ, GravityFade, CurrentUniverseSign, !isoutgoing, test_geo);
            if (current_Sum > 2.0 * dot(abs(RaiseIndex(test_P, test_geo)), vec4(1.0))) {
                X = test_X; P_cov = test_P; isoutgoing = !isoutgoing; geo = test_geo;
                s0.X = X; s0.P = P_cov; k1 = GetDerivativesAnalytic(s0, PhysicalSpinA, PhysicalQ, GravityFade, isoutgoing, geo); CurrentDr = dot(geo.grad_r, k1.X.xyz); shiftinout = true;
            }
        }
        LastDr = CurrentDr;
        if(geo.r < InnerHorizonR && lastR > InnerHorizonR) bEscapeInHorizon = true;
        if(geo.r < EventHorizonR && lastR > EventHorizonR) bEscapeOutHorizon = true;
        if(iWhitehole == 1 && !bIsNakedSingularity && geo.r < InnerHorizonR && lastR > InnerHorizonR) universeoffset++;

        if (iWhitehole==0 && RadialTurningCounts > 2 ) { bShouldContinueMarchRay = false; bWaitCalBack = false; break;}
        else if((bIsNakedSingularity&&RadialTurningCounts > 4) || (!bIsNakedSingularity&&universeoffset>3)) { bShouldContinueMarchRay = false; bWaitCalBack = false; break; }

        if(iGrid==0 && iWhitehole==0) {
            if(geo.r > InnerHorizonR && lastR < InnerHorizonR) bIntoInHorizon = true;
            if(geo.r > EventHorizonR && lastR < EventHorizonR) bIntoOutHorizon = true;
            if (CurrentUniverseSign > 0.0 && !bIsNakedSingularity) {
                if (geo.r < min(iInterRadiusRs, min(min(CameraStartR - 0.001, TerminationR + 0.2), ProgradePhotonRadius - 0.001))) {
                    if (dot(geo.grad_r, k1.X.xyz) > 1e-4) { bShouldContinueMarchRay = false; bWaitCalBack = false; break; }
                }
            }
        }

        float rho = length(X.xz); float DistRing = sqrt(X.y * X.y + pow(rho - abs(PhysicalSpinA), 2.0));
        float dLambda = max(0.5 * (bIsNakedSingularity ? 1.0 : mix(max(abs(iSpin),0.1), 1.0, clamp((geo.r - InnerHorizonR) / (0.5 - InnerHorizonR), 0.0, 1.0))) * (1.0 / (1.0 + 1.0 * ((PhysicalQ * PhysicalQ) / (geo.r2 + 0.01)))) * min(DistRing / (length(k1.X) + 1e-9), length(P_cov) / (length(k1.P) + 1e-15)), 1e-7);

        vec4 LastX = X; vec4 LastP_cov=P_cov; LastX_ingoing = X_ingoing; LastP_cov_ingoing = P_cov_ingoing;
        GravityFade = CubicInterpolate(max(min(1.0 - ( DistanceToBlackHole - 100.0) / (RaymarchingBoundary - 100.0), 1.0), 0.0));

        if (RaiseIndex(P_cov, geo).w > 10000.0*iQuality && !bIsNakedSingularity && CurrentUniverseSign > 0.0) { bShouldContinueMarchRay = false; bWaitCalBack = false; break; }
        StepGeodesicRK4_Optimized(X, P_cov, E_conserved, -dLambda/iQuality, PhysicalSpinA, PhysicalQ, GravityFade, CurrentUniverseSign, isoutgoing, geo, k1);
        float deltar = geo.r - lastR;

        X_ingoing = X; P_cov_ingoing = P_cov;
        if (isoutgoing) transformKerrSchild_YSpin(X_ingoing, CurrentUniverseSign, P_cov_ingoing, CONST_M, PhysicalSpinA, PhysicalQ, isoutgoing);

        vec3 StepVec_ingoing = X_ingoing.xyz - LastX_ingoing.xyz; float ActualStepLength_ingoing = length(StepVec_ingoing);
        if( geo.r < 1.6 + pow(abs(iSpin), 0.666666)) ThetaInShell += ActualStepLength_ingoing / (0.5*lastR + 0.5*geo.r) / (1.0 + 1000.0*pow(deltar / max(ActualStepLength_ingoing, 1e-9), 2.0)) * clamp(1.0 + iBoostRot * dot(-StepVec_ingoing, vec3(X_ingoing.z, 0.0, -X_ingoing.x)) / ActualStepLength_ingoing / length(X_ingoing.xz) * clamp(iSpin, -1.0, 1.0), 0.0, 2.0) * clamp(11.0 - 10.0*(iSpin*iSpin + iQ*iQ), 0.0, 1.0);
        lastR = geo.r;

        if (LastX.y * X.y < 0.0) { if (length(mix(LastX.xz, X.xz, LastX.y / (LastX.y - X.y))) < abs(PhysicalSpinA)) CurrentUniverseSign *= -1.0; }

#ifndef SKY_GEOMETRY_ONLY
        if (CurrentUniverseSign > 0.0 && iBlackHoleMassSol > 0.0 && int(33+iInWhichUniverse-universeoffset)%3==0) {
           if(IsAccretionDiskVisible(iInterRadiusRs, iOuterRadiusRs, iThinRs, iHopper, iBrightmut, iDarkmut)) Result = DiskColor(Result, X, LastX, P_cov, LastP_cov, E_conserved, iInterRadiusRs, iOuterRadiusRs, iThinRs, iHopper, iBrightmut, iDarkmut, iReddening, iSaturation, DiskArgument, iBlackbodyIntensityExponent, iRedShiftColorExponent, iRedShiftIntensityExponent, PeakTemperature, ShiftMax, PhysicalSpinA, PhysicalQ, isoutgoing, ThetaInShell, RayMarchPhase, WP_CamX, WP_CamY, StokesQU);
           if(IsJetVisible(iAccretionRate, iJetBrightmut)) Result = JetColor(Result, X, LastX, P_cov, LastP_cov, E_conserved, iInterRadiusRs, iOuterRadiusRs, iJetRedShiftIntensityExponent, iJetBrightmut, iReddening, iJetSaturation, iAccretionRate, iJetShiftMax, clamp(PhysicalSpinA, -0.049, 0.049), PhysicalQ, isoutgoing, RayMarchPhase);
        }

        if(iGrid==1) Result = GridColor(Result, X, LastX, P_cov, E_conserved, PhysicalSpinA, PhysicalQ, isoutgoing, CurrentUniverseSign);
        else if(iGrid==2) Result = GridColorSimple(Result, X, LastX, PhysicalSpinA, PhysicalQ, isoutgoing, CurrentUniverseSign);
#endif

        if (Result.a > 0.99) { bShouldContinueMarchRay = false; bWaitCalBack = false; break; }
        Count++;
    }

    res.CurrentSign = CurrentUniverseSign; res.AccumColor = Result;

    float PolIntensity = length(StokesQU);
    if (iPolarization==1) {
        res.AccumColor = vec4(clamp(abs(fract((0.5 * atan(StokesQU.y, StokesQU.x) + kPi/2.0) / kPi + vec3(3.0, 2.0, 1.0)/3.0) * 6.0 - 3.0) - 1.0, 0.0, 1.0) * PolIntensity, Result.a);
    } else if (iPolarization==2) {
        res.AccumColor.rgb *= 0.5 + 0.5 * (StokesQU.x * cos(2.0 * iPolarizationAngle) + StokesQU.y * sin(2.0 * iPolarizationAngle)) / max(PolIntensity, 1e-12);
    }

    if (bDeferredShadowCulling && !bIsNakedSingularity) {
        if (length(X.xyz) <= TerminationR + 0.1 || !bShouldContinueMarchRay) { res.AccumColor.a = 1.0; res.Status = 3.0; return res; }
    }

    if (Result.a > 0.99) { res.Status = 3.0; res.EscapeDir = vec3(0.0); res.FreqShift = 0.0; }
    else if (bWaitCalBack) {
        KerrGeometry geo_sky; ComputeGeometryScalars(X_ingoing.xyz, PhysicalSpinA, PhysicalQ, GravityFade, CurrentUniverseSign, false, geo_sky);
        res.EscapeDir = LocalToWorldRot * normalize(-RaiseIndex(P_cov_ingoing, geo_sky).xyz);
        if (DistanceToBlackHole > RaymarchingBoundary ) res.EscapeDir = LocalToWorldRot * normalize(-P_cov_ingoing.xyz);
        if (any(isnan(res.EscapeDir)) || any(isinf(res.EscapeDir))) res.EscapeDir = LocalToWorldRot * normalize(RayDir);
        res.FreqShift = clamp(1.0 / max(1e-14, abs(E_conserved)), 1.0/iBackShiftMax, iBackShiftMax);

        if (CurrentUniverseSign > 0.0) res.Status = 1.0; else res.Status = 2.0;
        if (iWhitehole == 1 && !bIsNakedSingularity && universeoffset>0) {
            if (res.Status == 1.0) res.Status = 1.0+3.0*float(universeoffset);
            else if (res.Status == 2.0) res.Status = 2.0+3.0*float(universeoffset);
        }
    } else { res.Status = 0.0; res.EscapeDir = vec3(0.0); res.FreqShift = 0.0; }
    res.Status += (E_conserved >= 0.0) ? 0.0 : 0.2;

    return res;
}
