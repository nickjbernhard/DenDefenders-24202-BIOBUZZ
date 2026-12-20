package org.firstinspires.ftc.teamcode.dendefenders;

/**
 * DEN DEFENDERS #24202 — BIOBUZZ 2026-27
 *
 * Every number the team will tune lives in this one file.
 * Change a value, re-deploy, test. Write down what worked.
 */
public final class DenConstants {
    private DenConstants() {}

    // =====================================================================
    // HARDWARE NAMES — must match the Robot Configuration on the Control Hub
    // =====================================================================
    public static final String FRONT_LEFT_DRIVE  = "frontLeft";
    public static final String FRONT_RIGHT_DRIVE = "frontRight";
    public static final String BACK_LEFT_DRIVE   = "backLeft";
    public static final String BACK_RIGHT_DRIVE  = "backRight";
    public static final String CATAPULT          = "catapult";
    public static final String INTAKE            = "intake";   // a DC motor
    public static final String WEBCAM            = "Webcam 1";

    // =====================================================================
    // MECANUM DRIVE
    // Test: prop the robot up, push the left stick forward. ALL FOUR wheels
    // should spin forward. Flip the setting for any wheel that spins backward.
    // (Usually the two LEFT motors are reversed, because they are mounted
    //  facing the opposite way from the right motors.)
    // =====================================================================
    public static boolean FRONT_LEFT_REVERSED  = true;
    public static boolean BACK_LEFT_REVERSED   = true;
    public static boolean FRONT_RIGHT_REVERSED = false;
    public static boolean BACK_RIGHT_REVERSED  = false;

    /**
     * Mecanum wheels slip a little when strafing, so sideways is slower than
     * forward. Raise it if strafing feels weak; lower it if strafing is too jumpy. Keep it 1.0–1.2.
     */
    public static double STRAFE_CORRECTION = 1.1;

    // =====================================================================
    // CATAPULT (one motor with an encoder)
    //
    // IMPORTANT: put the arm in its LOADED position before pressing INIT.
    // The encoder is zeroed there, so every position below is measured from it.
    //
    // SWING mode: arm swings out to FIRE_TICKS, then comes back to LOAD_TICKS.
    // CYCLE mode: arm/cam turns one way only, TICKS_PER_SHOT per shot
    //             (use this if the catapult winds and releases in one revolution).
    // =====================================================================
    public enum CatapultMode { SWING, CYCLE }
    public static CatapultMode CATAPULT_MODE = CatapultMode.SWING;

    public static boolean CATAPULT_REVERSED = false;
    public static int     CATAPULT_LOAD_TICKS = 0;
    public static int     CATAPULT_FIRE_TICKS = 300;     // SWING mode: how far the arm throws
    public static int     CATAPULT_TICKS_PER_SHOT = 538; // CYCLE mode: one revolution at the output shaft
                                                         // (goBILDA 312 rpm ≈ 537.7, REV HD Hex 40:1 = 1120)
    public static double  CATAPULT_FIRE_POWER  = 1.0;
    public static double  CATAPULT_RESET_POWER = 0.4;
    public static double  CATAPULT_HOLD_POWER  = 0.3;    // holds the arm down while loaded
    public static int     CATAPULT_TOLERANCE_TICKS = 15;
    public static double  CATAPULT_MOVE_TIMEOUT_S  = 1.5; // safety: give up on a move after this long

    // =====================================================================
    // INTAKE (one DC motor)
    // If "intake in" spits balls out, flip INTAKE_REVERSED.
    // Powers are 0 to 1. Lower them if balls jam or get thrown.
    // =====================================================================
    public static boolean INTAKE_REVERSED  = false;
    public static double  INTAKE_IN_POWER  = 1.0;
    public static double  INTAKE_OUT_POWER = 0.8;

    // =====================================================================
    // VISION — HIVE AprilTags
    // Tag IDs below are what other teams report for BIOBUZZ (red 30-37,
    // blue 38-45). CONFIRM them with the "24202 Vision + Shot Tuner" OpMode
    // before the first competition.
    // =====================================================================
    public static int RED_TAG_MIN  = 30;
    public static int RED_TAG_MAX  = 37;
    public static int BLUE_TAG_MIN = 38;
    public static int BLUE_TAG_MAX = 45;

    /** True if the webcam looks out the BACK of the robot (same way the catapult throws). */
    public static boolean CAMERA_FACES_BACKWARD = false;

    /**
     * Only aim at a CELL that is facing up (scorable). FTC's docs say an upright
     * cluster reports roll between -90 and 90. Leave false until the Vision
     * Tuner shows the "upright" column behaving correctly, then set true.
     */
    public static boolean REQUIRE_UPRIGHT_CELL = false;

    // =====================================================================
    // AUTO-AIM
    // Tuning order: TARGET_RANGE_IN first, then TURN_KP, then DRIVE_KP.
    // =====================================================================
    /** Distance (inches, camera to target) where a shot scores. Find it with the Vision Tuner. */
    public static double TARGET_RANGE_IN       = 48.0;
    public static double RANGE_TOLERANCE_IN    = 2.0;
    public static double BEARING_TOLERANCE_DEG = 2.0;

    public static double TURN_KP   = 0.02;  // power per degree of bearing error
    public static double DRIVE_KP  = 0.03;  // power per inch of range error
    public static double MIN_TURN_POWER  = 0.08; // just enough to make the robot move
    public static double MIN_DRIVE_POWER = 0.08;
    public static double MAX_TURN_POWER  = 0.40;
    public static double MAX_DRIVE_POWER = 0.40;

    /** Robot must stay lined up this long before firing (lets it stop wobbling). */
    public static double SETTLE_TIME_S = 0.25;
    /** Give up aiming after this long without lining up. */
    public static double AIM_TIMEOUT_S = 4.0;
    /** How long the intake runs to load the next ball between shots. */
    public static double FEED_TIME_S   = 0.8;

    // =====================================================================
    // AUTONOMOUS
    // =====================================================================
    public static int    AUTO_SHOTS = 3;
    /** Slow spin to look for the HIVE if no tag is seen. Positive = turn left. 0 = don't search. */
    public static double AUTO_SEARCH_TURN_POWER = 0.15;
    /** After shooting, drive forward this long (seconds). 0 = stay put. */
    public static double AUTO_LEAVE_TIME_S  = 0.0;
    public static double AUTO_LEAVE_POWER   = 0.4;
    public static double AUTO_TIME_LIMIT_S  = 28.0;
}
