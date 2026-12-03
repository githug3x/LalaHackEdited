float GetKeplerianAngularVelocity(float Radius, float Rs, float PhysicalSpinA, float PhysicalQ) {
    float M = 0.5 * Rs;
    float Mr_minus_Q2 = M * Radius - PhysicalQ * PhysicalQ;
    if (Mr_minus_Q2 < 0.0) return 0.0;
    float sqrt_Term = sqrt(Mr_minus_Q2);
    float denominator = Radius * Radius + PhysicalSpinA * sqrt_Term;
    return sqrt_Term / max(EPSILON, denominator);
}

float KerrSchildRadius(vec3 p, float PhysicalSpinA, float r_sign) {
    float r_sign_len = r_sign * length(p);
    if (PhysicalSpinA == 0.0) return r_sign_len;
    float a2 = PhysicalSpinA * PhysicalSpinA;
    float rho2 = dot(p.xz, p.xz);
    float y2 = p.y * p.y;
    float b = rho2 + y2 - a2;
    float det = sqrt(b * b + 4.0 * a2 * y2);
    float r2;
    if (b >= 0.0) r2 = 0.5 * (b + det);
    else r2 = (2.0 * a2 * y2) / max(1e-20, det - b);
    return r_sign * sqrt(r2);
}

float GetZamoOmega(float r, float a, float Q, float y) {
    float r2 = r * r; float a2 = a * a; float y2 = y * y;
    float cos2 = min(1.0, y2 / (r2 + 1e-9)); float sin2 = 1.0 - cos2;
    float Delta = r2 - r + a2 + Q * Q;
    float Sigma = r2 + a2 * cos2;
    float A_metric = (r2 + a2) * (r2 + a2) - Delta * a2 * sin2;
    return a * (r - Q * Q) / max(1e-9, A_metric);
}

vec2 IntersectKerrEllipsoid(vec3 O, vec3 D, float r, float a) {
    float r2 = r * r; float a2 = a * a;
    float A = r2 + a2; float B = r2;
    float qa = B * (D.x * D.x + D.z * D.z) + A * D.y * D.y;
    float qb = 2.0 * (B * (O.x * D.x + O.z * D.z) + A * O.y * D.y);
    float qc = B * (O.x * O.x + O.z * O.z) + A * O.y * O.y - A * B;
    if (abs(qa) < 1e-9) return vec2(-1.0);
    float disc = qb * qb - 4.0 * qa * qc;
    if (disc < 0.0) return vec2(-1.0);
    float sqrtDisc = sqrt(disc);
    return vec2((-qb - sqrtDisc) / (2.0 * qa), (-qb + sqrtDisc) / (2.0 * qa));
}

struct KerrGeometry {
    float r; float r2; float a2; float f;
    vec3 grad_r; vec3 grad_f;
    vec4 l_up; vec4 l_down;
    float inv_r2_a2; float inv_den_f; float num_f;
};

void ComputeGeometryScalars(vec3 X, float PhysicalSpinA, float PhysicalQ, float fade, float r_sign, bool isOutgoing, out KerrGeometry geo) {
    geo.a2 = PhysicalSpinA * PhysicalSpinA;
    float dirSign = isOutgoing ? -1.0 : 1.0;
    if (PhysicalSpinA == 0.0) {
        geo.r = r_sign * length(X);
        geo.r2 = geo.r * geo.r;
        float inv_r = 1.0 / geo.r;
        float inv_r2 = inv_r * inv_r;
        geo.l_up = vec4(dirSign * X * inv_r, -1.0);
        geo.l_down = vec4(dirSign * X * inv_r, 1.0);
        geo.num_f = (2.0 * CONST_M * geo.r - PhysicalQ * PhysicalQ);
        geo.f = (2.0 * CONST_M * inv_r - (PhysicalQ * PhysicalQ) * inv_r2) * fade;
        geo.inv_r2_a2 = inv_r2;
        geo.inv_den_f = inv_r2 * inv_r2;
        return;
    }
    geo.r = KerrSchildRadius(X, PhysicalSpinA, r_sign);
    geo.r2 = geo.r * geo.r;
    float r3 = geo.r2 * geo.r;
    float z_coord = X.y; float z2 = z_coord * z_coord;
    geo.inv_r2_a2 = 1.0 / (geo.r2 + geo.a2);

    float lx = (dirSign * geo.r * X.x - PhysicalSpinA * X.z) * geo.inv_r2_a2;
    float ly = (dirSign * X.y) / geo.r;
    float lz = (dirSign * geo.r * X.z + PhysicalSpinA * X.x) * geo.inv_r2_a2;

    geo.l_up = vec4(lx, ly, lz, -1.0);
    geo.l_down = vec4(lx, ly, lz, 1.0);
    geo.num_f = 2.0 * CONST_M * r3 - PhysicalQ * PhysicalQ * geo.r2;
    float den_f = geo.r2 * geo.r2 + geo.a2 * z2;
    geo.inv_den_f = 1.0 / max(1e-20, den_f);
    geo.f = (geo.num_f * geo.inv_den_f) * fade;
}

void ComputeGeometryGradients(vec3 X, float PhysicalSpinA, float PhysicalQ, float fade, inout KerrGeometry geo) {
    if (PhysicalSpinA == 0.0) {
        float inv_r = 1.0 / geo.r; float inv_r2 = inv_r * inv_r;
        geo.grad_r = X * inv_r;
        float df_dr = (-2.0 * CONST_M + 2.0 * PhysicalQ * PhysicalQ * inv_r) * inv_r2 * fade;
        geo.grad_f = df_dr * geo.grad_r;
        return;
    }
    float inv_denom_grad = geo.r * geo.inv_den_f;
    geo.grad_r = vec3(X.x * geo.r2, X.y * (geo.r2 + geo.a2), X.z * geo.r2) * inv_denom_grad;
    float z_coord = X.y; float z2 = z_coord * z_coord;
    float term_M  = -2.0 * CONST_M * geo.r2 * geo.r2 * geo.r;
    float term_Q  = 2.0 * PhysicalQ * PhysicalQ * geo.r2 * geo.r2;
    float term_Ma = 6.0 * CONST_M * geo.a2 * geo.r * z2;
    float term_Qa = -2.0 * PhysicalQ * PhysicalQ * geo.a2 * z2;
    float df_dr_num_reduced = term_M + term_Q + term_Ma + term_Qa;
    float df_dr = (geo.r * df_dr_num_reduced) * (geo.inv_den_f * geo.inv_den_f);
    float df_dy = -(geo.num_f * 2.0 * geo.a2 * z_coord) * (geo.inv_den_f * geo.inv_den_f);
    geo.grad_f = df_dr * geo.grad_r; geo.grad_f.y += df_dy; geo.grad_f *= fade;
}

vec4 RaiseIndex(vec4 P_cov, KerrGeometry geo) {
    vec4 P_flat = vec4(P_cov.xyz, -P_cov.w);
    float L_dot_P = dot(geo.l_up, P_cov);
    return P_flat - geo.f * L_dot_P * geo.l_up;
}
vec4 LowerIndex(vec4 P_contra, KerrGeometry geo) {
    vec4 P_flat = vec4(P_contra.xyz, -P_contra.w);
    float L_dot_P = dot(geo.l_down, P_contra);
    return P_flat + geo.f * L_dot_P * geo.l_down;
}

vec4 GetInitialMomentum(vec3 RayDir, vec4 X, int obsMode, float universesign, float PhysicalSpinA, float PhysicalQ, float GravityFade, bool isOutgoing) {
    KerrGeometry geo;
    ComputeGeometryScalars(X.xyz, PhysicalSpinA, PhysicalQ, GravityFade, universesign, isOutgoing, geo);
    vec4 U_up;
    float g_tt = -1.0 + geo.f;
    float time_comp = 1.0 / sqrt(max(1e-9, -g_tt));
    U_up = vec4(0.0, 0.0, 0.0, time_comp);
    if (obsMode == 1) {
        float r = geo.r; float r2 = geo.r2; float a = PhysicalSpinA; float a2 = geo.a2; float y_phys = X.y;
        float rho2 = r2 + a2 * (y_phys * y_phys) / (r2 + 1e-9);
        float Q2 = PhysicalQ * PhysicalQ;
        float MassChargeTerm = 2.0 * CONST_M * r - Q2;
        float Xi = sqrt(max(0.0, MassChargeTerm * (r2 + a2)));
        float DenomPhi = rho2 * (MassChargeTerm + Xi);
        float U_phi_KS = (abs(DenomPhi) > 1e-9) ? (-MassChargeTerm * a / DenomPhi) : 0.0;
        float U_r_KS = -Xi / max(1e-9, rho2);
        float inv_r2_a2 = 1.0 / (r2 + a2);
        float Ux_rad = (r * X.x - a * X.z) * inv_r2_a2 * U_r_KS;
        float Uz_rad = (r * X.z + a * X.x) * inv_r2_a2 * U_r_KS;
        float Uy_rad = (X.y / r) * U_r_KS;
        float Ux_tan =  X.z * U_phi_KS;
        float Uz_tan = -X.x * U_phi_KS;
        vec3 U_spatial = vec3(Ux_rad + Ux_tan, Uy_rad, Uz_rad + Uz_tan);
        float l_dot_u_spatial = dot(geo.l_down.xyz, U_spatial);
        float U_spatial_sq = dot(U_spatial, U_spatial);
        float A = -1.0 + geo.f; float B = 2.0 * geo.f * l_dot_u_spatial;
        float C = U_spatial_sq + geo.f * (l_dot_u_spatial * l_dot_u_spatial) + 1.0;
        float Det = max(0.0, B*B - 4.0 * A * C); float sqrtDet = sqrt(Det);
        float Ut = (abs(A) < 1e-7) ? (-C / max(1e-19, B)) : ((B < 0.0) ? (2.0 * C / (-B + sqrtDet)) : ((-B - sqrtDet) / (2.0 * A)));
        U_up = mix(vec4(0.0, 0.0, 0.0, time_comp), vec4(U_spatial, Ut), GravityFade);
    } else if (obsMode == 2 || obsMode == 3) {
        vec3 v_in = (obsMode == 2) ? iCameraVelocity : -iCameraVelocity;
        if (any(isnan(v_in)) || any(isinf(v_in))) v_in = vec3(0.0);
        vec4 V_up = vec4(v_in, 1.0); vec4 V_down = LowerIndex(V_up, geo);
        float V_sq = dot(V_up, V_down);
        if (V_sq < 0.0) U_up = V_up * inversesqrt(-V_sq);
        else return vec4(114514.0);
    }

    vec4 U_down = LowerIndex(U_up, geo);
    vec3 m_r = -normalize(X.xyz);
    vec3 WorldUp = vec3(0.0, 1.0, 0.0);
    if (abs(dot(m_r, WorldUp)) > 0.999) WorldUp = vec3(1.0, 0.0, 0.0);
    vec3 m_phi = normalize(cross(WorldUp, m_r));
    vec3 m_theta = cross(m_phi, m_r);
    float k_r = dot(RayDir, m_r); float k_theta = dot(RayDir, m_theta); float k_phi = dot(RayDir, m_phi);

vec4 e1 = vec4(m_r, 0.0);
    e1 += dot(e1, U_down) * U_up;
    vec4 e1_d = LowerIndex(e1, geo);
    float n1 = sqrt(max(1e-9, dot(e1, e1_d)));
    e1 /= n1; e1_d /= n1;

    vec4 e2 = vec4(m_theta, 0.0);
    e2 += dot(e2, U_down) * U_up;
    e2 -= dot(e2, e1_d) * e1;
    vec4 e2_d = LowerIndex(e2, geo);
    float n2 = sqrt(max(1e-9, dot(e2, e2_d)));
    e2 /= n2; e2_d /= n2;

    vec4 e3 = vec4(m_phi, 0.0);
    e3 += dot(e3, U_down) * U_up;
    e3 -= dot(e3, e1_d) * e1;
    e3 -= dot(e3, e2_d) * e2;
    vec4 e3_d = LowerIndex(e3, geo);
    float n3 = sqrt(max(1e-9, dot(e3, e3_d)));
    e3 /= n3;
    vec4 P_up = U_up - (k_r * e1 + k_theta * e2 + k_phi * e3);
    return LowerIndex(P_up, geo);
}

vec3 DebugInitialMomentum(vec4 P_cov, vec4 X, int obsMode, float universesign, float PhysicalSpinA, float PhysicalQ, float GravityFade, bool isOutgoing, vec3 CameraVelocity) {
    if (P_cov == vec4(114514.0)) return vec3(0.0);
    KerrGeometry geo; ComputeGeometryScalars(X.xyz, PhysicalSpinA, PhysicalQ, GravityFade, universesign, isOutgoing, geo);
    vec4 P_up = RaiseIndex(P_cov, geo); float norm_sq = dot(P_cov, P_up);

    vec4 U_up; float g_tt = -1.0 + geo.f; float time_comp = 1.0 / sqrt(max(1e-9, -g_tt)); U_up = vec4(0.0, 0.0, 0.0, time_comp);
    if (obsMode == 1) {
        float r = geo.r; float r2 = geo.r2; float a = PhysicalSpinA; float a2 = geo.a2; float y_phys = X.y;
        float rho2 = r2 + a2 * (y_phys * y_phys) / (r2 + 1e-9); float Q2 = PhysicalQ * PhysicalQ;
        float MassChargeTerm = 2.0 * CONST_M * r - Q2; float Xi = sqrt(max(0.0, MassChargeTerm * (r2 + a2))); float DenomPhi = rho2 * (MassChargeTerm + Xi);
        float U_phi_KS = (abs(DenomPhi) > 1e-9) ? (-MassChargeTerm * a / DenomPhi) : 0.0; float U_r_KS = -Xi / max(1e-9, rho2);
        float inv_r2_a2 = 1.0 / (r2 + a2);
        float Ux_rad = (r * X.x - a * X.z) * inv_r2_a2 * U_r_KS; float Uz_rad = (r * X.z + a * X.x) * inv_r2_a2 * U_r_KS; float Uy_rad = (X.y / r) * U_r_KS;
        float Ux_tan =  X.z * U_phi_KS; float Uz_tan = -X.x * U_phi_KS; vec3 U_spatial = vec3(Ux_rad + Ux_tan, Uy_rad, Uz_rad + Uz_tan);
        float l_dot_u_spatial = dot(geo.l_down.xyz, U_spatial); float U_spatial_sq = dot(U_spatial, U_spatial);
        float A = -1.0 + geo.f; float B = 2.0 * geo.f * l_dot_u_spatial; float C = U_spatial_sq + geo.f * (l_dot_u_spatial * l_dot_u_spatial) + 1.0;
        float Det = max(0.0, B*B - 4.0 * A * C); float Ut = (abs(A) < 1e-7) ? (-C / max(1e-19, B)) : ((B < 0.0) ? (2.0 * C / (-B + sqrt(Det))) : ((-B - sqrt(Det)) / (2.0 * A)));
        U_up = mix(vec4(0.0, 0.0, 0.0, time_comp), vec4(U_spatial, Ut), GravityFade);
    } else if (obsMode == 2) {
        vec3 v_in = CameraVelocity; if (any(isnan(v_in)) || any(isinf(v_in))) v_in = vec3(0.0);
        vec4 V_up = vec4(v_in, 1.0); vec4 V_down = LowerIndex(V_up, geo);
        if (dot(V_up, V_down) < 0.0) U_up = V_up * inversesqrt(-dot(V_up, V_down));
    }
    vec4 U_down = LowerIndex(U_up, geo);
    vec3 m_r = -normalize(X.xyz); vec3 WorldUp = vec3(0.0, 1.0, 0.0); if (abs(dot(m_r, WorldUp)) > 0.999) WorldUp = vec3(1.0, 0.0, 0.0);
    vec3 m_phi = normalize(cross(WorldUp, m_r)); vec3 m_theta = cross(m_phi, m_r);
    vec4 e1 = vec4(m_r, 0.0); e1 += dot(e1, U_down) * U_up; vec4 e1_d = LowerIndex(e1, geo); e1 /= sqrt(max(1e-9, dot(e1, e1_d))); e1_d /= sqrt(max(1e-9, dot(e1, e1_d)));
    vec4 e2 = vec4(m_theta, 0.0); e2 += dot(e2, U_down) * U_up; e2 -= dot(e2, e1_d) * e1; vec4 e2_d = LowerIndex(e2, geo); e2 /= sqrt(max(1e-9, dot(e2, e2_d))); e2_d /= sqrt(max(1e-9, dot(e2, e2_d)));
    vec4 e3 = vec4(m_phi, 0.0); e3 += dot(e3, U_down) * U_up; e3 -= dot(e3, e1_d) * e1; e3 -= dot(e3, e2_d) * e2; vec4 e3_d = LowerIndex(e3, geo); e3 /= sqrt(max(1e-9, dot(e3, e3_d)));

    vec3 p_local = vec3(dot(P_cov, e1), dot(P_cov, e2), dot(P_cov, e3)); vec3 local_dir = normalize(p_local);
    float valid_r = (abs(norm_sq) < 1e-4) ? 1.0 : 0.0;
    return vec3(valid_r, local_dir.x * 0.5 + 0.5, local_dir.y * 0.5 + 0.5);
}
