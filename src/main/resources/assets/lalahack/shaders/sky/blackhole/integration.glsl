void transformKerrSchild_YSpin(inout vec4 X, in float r_sign, inout vec4 P, float M, float a, float Q, bool out_to_in) {
    float x = X.x, y = X.y, z = X.z, t = X.w;
    float px = P.x, py = P.y, pz = P.z, pt = P.w;
    float a2 = a * a; float M2 = M * M; float Q2 = Q * Q;

    float R2 = x*x + y*y + z*z; float u = R2 - a2; float v = 4.0 * a2 * y * y;
    float r2; if (u >= 0.0) r2 = 0.5 * (u + sqrt(u*u + v)); else r2 = 0.5 * v / max(1e-20, sqrt(u*u + v) - u);
    float r = r_sign * sqrt(max(r2, 0.0));

    float Delta = r*r - 2.0*M*r + a2 + Q2;
    float safe_Delta = sign(Delta) * max(abs(Delta), 1e-16); if (safe_Delta == 0.0) safe_Delta = 1e-16;

    float r3 = r * r * r; float D = r3 * r + a2 * y * y; float safe_D = max(D, 1e-12);

    vec3 grad_r = vec3(r3 * x / safe_D, r * (r*r + a2) * y / safe_D, r3 * z / safe_D);

    float delta_disc = M2 - a2 - Q2; float F_r = 0.0; float g_r = 0.0; float abs_Delta_safe = max(abs(Delta), 1e-16);

    if (delta_disc > 1e-16) {
        float K = sqrt(delta_disc); float r_plus = M + K; float r_minus = M - K;
        float frac = abs(r - r_plus) / max(abs(r - r_minus), 1e-16);
        F_r = 2.0 * M * log(abs_Delta_safe) + ((2.0 * M2 - Q2) / K) * log(max(frac, 1e-16));
        g_r = (a / K) * log(max(frac, 1e-16));
    } else if (delta_disc < -1e-16) {
        float K = sqrt(-delta_disc); float atan_arg = atan((r - M) / K);
        F_r = 2.0 * M * log(abs_Delta_safe) + (2.0 * (2.0 * M2 - Q2) / K) * atan_arg;
        g_r = (2.0 * a / K) * atan_arg;
    } else {
        float rM = r - M; float safe_rM = sign(rM) * max(abs(rM), 1e-16); if (safe_rM == 0.0) safe_rM = 1e-16;
        F_r = 4.0 * M * log(max(abs(rM), 1e-16)) - 2.0 * (2.0 * M2 - Q2) / safe_rM;
        g_r = -2.0 * a / safe_rM;
    }
    g_r += 2.0 * atan(a, r);

    float F_prime = 2.0 * (2.0 * M * r - Q2) / safe_Delta;
    float g_prime = 2.0 * a / safe_Delta - 2.0 * a / (r * r + a * a);
    float Ly = z * px - x * pz;
    float K_p = F_prime * pt + g_prime * Ly;
    float dir = out_to_in ? -1.0 : 1.0;

    float angle = -dir * g_r; float time_shift = -dir * F_r;
    vec3 P_tilde = vec3(px, py, pz) + dir * grad_r * K_p;

    float cos_a = cos(angle); float sin_a = sin(angle);
    X.x = x * cos_a + z * sin_a; X.y = y; X.z = z * cos_a - x * sin_a; X.w = t + time_shift;
    P.x = P_tilde.z * sin_a + P_tilde.x * cos_a; P.y = P_tilde.y; P.z = - P_tilde.x * sin_a + P_tilde.z * cos_a; P.w = pt;
}

vec2 GetWalkerPenrose(vec4 X, vec4 P_cov, vec4 F_cov, float Physicala, float PhysicalQ, float r) {
    if (abs(r) < 1e-6) return vec2(0.0);
    float a = Physicala; float Q = PhysicalQ; float a2 = a * a; float r2 = r * r; float r2a2 = r2 + a2; float sqrt_r2a2 = sqrt(r2a2);
    float x = X.x, y = X.y, z = X.z;
    float R2 = x * x + z * z; float R = sqrt(R2);
    float sinTheta = R / sqrt_r2a2; float cosTheta = clamp(y / r, -1.0, 1.0); float sinTheta2 = sinTheta * sinTheta;
    bool onAxis = (R < 1e-12);
    float Delta = r2 - r + a2 + Q * Q; float Sigma = r2 + a2 * cosTheta * cosTheta;
    float invSigma = 1.0 / max(1e-20, Sigma); float invDelta = 1.0 / max(1e-20, Delta);

    float P_t = P_cov.w; float P_x = P_cov.x, P_y = P_cov.y, P_z = P_cov.z;
    float P_r_BL = (r2a2) * invDelta * P_t + (x * r / r2a2) * P_x + (y / r) * P_y + (z * r / r2a2) * P_z;
    float P_phi_BL = x * P_z - z * P_x;
    float P_theta_BL = onAxis ? 0.0 : (cosTheta * sqrt_r2a2 * ((x * P_x + z * P_z) / R) - r * sinTheta * P_y);

    float f_t = F_cov.w; float f_x = F_cov.x, f_y = F_cov.y, f_z = F_cov.z;
    float f_r_BL = (r2a2) * invDelta * f_t + (x * r / r2a2) * f_x + (y / r) * f_y + (z * r / r2a2) * f_z;
    float f_phi_BL = x * f_z - z * f_x;
    float f_theta_BL = onAxis ? 0.0 : (cosTheta * sqrt_r2a2 * ((x * f_x + z * f_z) / R) - r * sinTheta * f_y);

    float g_tphi = -a * (r - Q * Q) * invSigma * invDelta; float g_tt = -((r2a2) * (r2a2) - Delta * a2 * sinTheta2) * invSigma * invDelta;
    float g_rr = Delta * invSigma; float g_thth = invSigma;

    float P_t_con = g_tt * P_t + g_tphi * P_phi_BL; float P_r_con = g_rr * P_r_BL; float P_theta_con = g_thth * P_theta_BL;
    float f_t_con = g_tt * f_t + g_tphi * f_phi_BL; float f_r_con = g_rr * f_r_BL; float f_theta_con = g_thth * f_theta_BL;

    float P_phi_s1 = 0.0, P_phi_s2 = 0.0; float f_phi_s1 = 0.0, f_phi_s2 = 0.0;
    if (!onAxis) {
        float invR = 1.0 / R; float common_ = (Delta - a2 * sinTheta2) * invSigma * invDelta;
        P_phi_s2 = sinTheta2 * g_tphi * P_t + common_ * P_phi_BL;
        P_phi_s1 = sinTheta  * g_tphi * P_t + common_ * (sqrt_r2a2 * (x * P_z - z * P_x) * invR);
        f_phi_s2 = sinTheta2 * g_tphi * f_t + common_ * f_phi_BL;
        f_phi_s1 = sinTheta  * g_tphi * f_t + common_ * (sqrt_r2a2 * (x * f_z - z * f_x) * invR);
    }

    float tr = P_t_con * f_r_con - P_r_con * f_t_con;
    float ttheta = P_t_con * f_theta_con - P_theta_con * f_t_con;
    float rphi2 = P_r_con * f_phi_s2 - P_phi_s2 * f_r_con;
    float thetaphi1 = P_theta_con * f_phi_s1 - P_phi_s1 * f_theta_con;

    float K_re = r * tr + a2 * cosTheta * sinTheta * ttheta + a * r * rphi2 + a * (r2a2) * cosTheta * thetaphi1;
    float K_im = a * cosTheta * tr - a * r * sinTheta * ttheta + a2 * cosTheta * rphi2 - r * (r2a2) * thetaphi1;

    return vec2(K_re, K_im);
}

vec2 SolvePolarization(vec2 K_photon, vec2 K_right, vec2 K_up) {
    float det = K_right.x * K_up.y - K_right.y * K_up.x;
    if (abs(det) < 1e-25) return vec2(1.0, 0.0);
    float inv_det = 1.0 / det;
    float alpha = ( K_up.y * K_photon.x - K_up.x * K_photon.y) * inv_det;
    float beta  = (-K_right.y * K_photon.x + K_right.x * K_photon.y) * inv_det;
    vec2 result = vec2(alpha, beta);
    float mag = length(result);
    return (mag > 1e-19) ? (result / mag) : vec2(1.0, 0.0);
}

struct State { vec4 X; vec4 P; };

void ApplyHamiltonianCorrection(inout vec4 P, vec4 X, float E, float PhysicalSpinA, float PhysicalQ, float fade, float r_sign, bool isOutgoing) {
    P.w = -E; vec3 p = P.xyz;
    KerrGeometry geo; ComputeGeometryScalars(X.xyz, PhysicalSpinA, PhysicalQ, fade, r_sign, isOutgoing, geo);
    float L_dot_p_s = dot(geo.l_up.xyz, p); float Pt = P.w;
    float p2 = dot(p, p);
    float Coeff_A = p2 - geo.f * L_dot_p_s * L_dot_p_s;
    float Coeff_B = 2.0 * geo.f * L_dot_p_s * Pt;
    float Coeff_C = -Pt * Pt * (1.0 + geo.f);
    float disc = Coeff_B * Coeff_B - 4.0 * Coeff_A * Coeff_C;
    if (disc >= 0.0) {
        float sqrtDisc = sqrt(disc); float denom = 2.0 * Coeff_A;
        if (abs(denom) > 1e-9) {
            float k1 = (-Coeff_B + sqrtDisc) / denom; float k2 = (-Coeff_B - sqrtDisc) / denom;
            float k = (abs(k1 - 1.0) < abs(k2 - 1.0)) ? k1 : k2;
            P.xyz *= mix(k, 1.0, clamp(abs(k - 1.0) / 0.1 - 1.0, 0.0, 1.0));
        }
    }
}

State GetDerivativesAnalytic(State S, float PhysicalSpinA, float PhysicalQ, float fade, bool isOutgoing, inout KerrGeometry geo) {
    State deriv;
    ComputeGeometryGradients(S.X.xyz, PhysicalSpinA, PhysicalQ, fade, geo);
    float l_dot_P = dot(geo.l_up.xyz, S.P.xyz) + geo.l_up.w * S.P.w;
    vec4 P_flat = vec4(S.P.xyz, -S.P.w);
    deriv.X = P_flat - geo.f * l_dot_P * geo.l_up;
    vec3 grad_A = (-2.0 * geo.r * geo.inv_r2_a2) * geo.inv_r2_a2 * geo.grad_r;
    float dirSign = isOutgoing ? -1.0 : 1.0;
    float rx_az = dirSign * geo.r * S.X.x - PhysicalSpinA * S.X.z;
    float rz_ax = dirSign * geo.r * S.X.z + PhysicalSpinA * S.X.x;
    vec3 d_num_lx = dirSign * S.X.x * geo.grad_r; d_num_lx.x += dirSign * geo.r; d_num_lx.z -= PhysicalSpinA;
    vec3 grad_lx = geo.inv_r2_a2 * d_num_lx + rx_az * grad_A;
    vec3 grad_ly = dirSign * (geo.r * geo.inv_den_f) * vec3(-S.X.x * S.X.y, geo.r2 - S.X.y * S.X.y, -S.X.z * S.X.y);
    vec3 d_num_lz = dirSign * S.X.z * geo.grad_r; d_num_lz.z += dirSign * geo.r; d_num_lz.x += PhysicalSpinA;
    vec3 grad_lz = geo.inv_r2_a2 * d_num_lz + rz_ax * grad_A;
    vec3 P_dot_grad_l = S.P.x * grad_lx + S.P.y * grad_ly + S.P.z * grad_lz;
    vec3 Force = 0.5 * ( (l_dot_P * l_dot_P) * geo.grad_f + (2.0 * geo.f * l_dot_P) * P_dot_grad_l );
    deriv.P = vec4(Force, 0.0);
    return deriv;
}

float GetIntermediateSign(vec4 StartX, vec4 CurrentX, float CurrentSign, float PhysicalSpinA) {
    if (StartX.y * CurrentX.y < 0.0) {
        float t = StartX.y / (StartX.y - CurrentX.y);
        float rho_cross = length(mix(StartX.xz, CurrentX.xz, t));
        if (rho_cross < abs(PhysicalSpinA)) return -CurrentSign;
    }
    return CurrentSign;
}

void StepGeodesicRK4_Optimized(inout vec4 X, inout vec4 P, float E, float dt, float PhysicalSpinA, float PhysicalQ, float fade, float r_sign, bool isOutgoing, KerrGeometry geo0, State k1) {
    State s0; s0.X = X; s0.P = P;
    State s1; s1.X = s0.X + 0.5 * dt * k1.X; s1.P = s0.P + 0.5 * dt * k1.P;
    float sign1 = GetIntermediateSign(s0.X, s1.X, r_sign, PhysicalSpinA);
    KerrGeometry geo1; ComputeGeometryScalars(s1.X.xyz, PhysicalSpinA, PhysicalQ, fade, sign1, isOutgoing, geo1);
    State k2 = GetDerivativesAnalytic(s1, PhysicalSpinA, PhysicalQ, fade, isOutgoing, geo1);

    State s2; s2.X = s0.X + 0.5 * dt * k2.X; s2.P = s0.P + 0.5 * dt * k2.P;
    float sign2 = GetIntermediateSign(s0.X, s2.X, r_sign, PhysicalSpinA);
    KerrGeometry geo2; ComputeGeometryScalars(s2.X.xyz, PhysicalSpinA, PhysicalQ, fade, sign2, isOutgoing, geo2);
    State k3 = GetDerivativesAnalytic(s2, PhysicalSpinA, PhysicalQ, fade, isOutgoing, geo2);

    State s3; s3.X = s0.X + dt * k3.X; s3.P = s0.P + dt * k3.P;
    float sign3 = GetIntermediateSign(s0.X, s3.X, r_sign, PhysicalSpinA);
    KerrGeometry geo3; ComputeGeometryScalars(s3.X.xyz, PhysicalSpinA, PhysicalQ, fade, sign3, isOutgoing, geo3);
    State k4 = GetDerivativesAnalytic(s3, PhysicalSpinA, PhysicalQ, fade, isOutgoing, geo3);

    vec4 finalX = s0.X + (dt / 6.0) * (k1.X + 2.0 * k2.X + 2.0 * k3.X + k4.X);
    vec4 finalP = s0.P + (dt / 6.0) * (k1.P + 2.0 * k2.P + 2.0 * k3.P + k4.P);

    float finalSign = GetIntermediateSign(s0.X, finalX, r_sign, PhysicalSpinA);
    if(finalSign > 0.0) ApplyHamiltonianCorrection(finalP, finalX, E, PhysicalSpinA, PhysicalQ, fade, finalSign, isOutgoing);
    X = finalX; P = finalP;
}
