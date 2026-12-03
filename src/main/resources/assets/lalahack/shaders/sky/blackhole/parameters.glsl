#define iFovRadians  (60.0 * 0.01745329)
#define iDEBUG                  0
#define iPrepass                0
#define iWhitehole              0
#define iInWhichUniverse        0
#define iGrid                   0
#define iEnableHeatHaze         1
#define iEnableShadowCulling    0
#define iObserverMode           0
#define iPolarization           0
#define iQuality                1.0

#define iBlackHoleTime          (2.0*iTime)
#define iBlackHoleMassSol       (1e7)
#define iSpin                   0.997114514
#define iQ                      0.0

#define iMu                     1.0
#define iAccretionRate          (5e-4)

#define iBackShiftMax           2.0
#define iInterRadiusRs          2.0
#define iOuterRadiusRs          20.0
#define iThinRs                 0.75
#define iHopper                 0.24
#define iBrightmut              1.0
#define iDarkmut                0.5
#define iReddening              0.3
#define iSaturation             0.5
#define iBlackbodyIntensityExponent 0.5
#define iRedShiftColorExponent      3.0
#define iRedShiftIntensityExponent  4.0

#define iPolarizationAngle      0.0
#define iHeatHaze               1.0
#define iBackgroundBrightmut    1.0

#define iPhotonRingBoost             7.0
#define iPhotonRingColorTempBoost    2.0
#define iBoostRot                    0.75

#define iJetRedShiftIntensityExponent 2.0
#define iJetBrightmut           1.0
#define iJetSaturation          0.0
#define iJetShiftMax            3.0

#define iBlendWeight            0.5
#define iCameraVelocity         vec3(0.0)

#define HAZE_STRENGTH           0.3
#define HAZE_SCALE              5.2
#define HAZE_DENSITY_THRESHOLD  0.1
#define HAZE_LAYER_THICKNESS    0.8
#define HAZE_RADIAL_EXPAND      0.8
#define HAZE_ROT_SPEED          0.1
#define HAZE_FLOW_SPEED         0.15
#define HAZE_PROBE_STEPS        12
#define HAZE_STEP_SIZE          0.06
#define HAZE_DEBUG_MASK         0
#define HAZE_DEBUG_VECTOR       0
#define HAZE_DISK_DENSITY_REF   (iBrightmut * 30.0)
#define HAZE_JET_DENSITY_REF    (iJetBrightmut * 1.0)
#define SHADOW_SIZE_MULTIPLIER  0.995
