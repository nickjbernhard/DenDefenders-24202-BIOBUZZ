package org.firstinspires.ftc.teamcode.dendefenders;

import static org.firstinspires.ftc.teamcode.dendefenders.DenConstants.*;

import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

/**
 * DEN DEFENDERS #24202 — automatic aim and shoot.
 *
 *  start(n) ─► ALIGNING ─(lined up & steady)─► FIRING ─(arm back)─► FEEDING ─┐
 *                 ▲                                │ (last shot)              │
 *                 └────────────────────────────────┼──────────────────────────┘
 *                                                  ▼
 *                                                DONE      (FAILED if it can't line up in time)
 *
 * ALIGNING: turn until the tag is centered (bearing ≈ 0) and drive until
 * the range equals TARGET_RANGE_IN. Both use a "P controller":
 *     power = error × KP     (bigger error → faster, small error → slow)
 */
public class DenAutoAim {
    public enum State { IDLE, ALIGNING, FIRING, FEEDING, DONE, FAILED }

    private final DenRobot robot;
    private final ElapsedTime stateTimer  = new ElapsedTime();
    private final ElapsedTime settleTimer = new ElapsedTime();

    private State state = State.IDLE;
    private int shotsRemaining = 0;
    private boolean settling = false;
    private boolean shotStarted = false;
    private double searchTurnPower = 0; // TeleOp: 0 (driver finds the HIVE). Auto: slow spin.

    // For telemetry
    private boolean seesTarget = false;
    private int targetId = -1;
    private double lastBearing = 0, lastRange = 0;

    public DenAutoAim(DenRobot robot) { this.robot = robot; }

    public void start(int shots) {
        shotsRemaining = Math.max(1, shots);
        setState(State.ALIGNING);
    }

    public void cancel() {
        if (isRunning()) {
            robot.drive.stop();
            robot.intake.stop();
        }
        state = State.IDLE;
    }

    public void setSearchTurnPower(double p) { searchTurnPower = p; }

    public boolean isRunning() {
        return state == State.ALIGNING || state == State.FIRING || state == State.FEEDING;
    }
    public State getState() { return state; }

    /** Called by DenRobot.update() every loop. Does nothing unless running. */
    public void update() {
        switch (state) {
            case ALIGNING: align();  break;
            case FIRING:   firing(); break;
            case FEEDING:  feeding(); break;
            default: break;
        }
    }

    private void align() {
        if (stateTimer.seconds() > AIM_TIMEOUT_S) {
            robot.drive.stop();
            setState(State.FAILED);
            return;
        }

        AprilTagDetection target = robot.vision.getTarget();
        seesTarget = target != null;
        if (target == null) {
            settling = false;
            robot.drive.arcade(0, searchTurnPower);
            return;
        }

        targetId    = target.id;
        lastBearing = target.ftcPose.bearing;
        lastRange   = target.ftcPose.range;
        double rangeError = lastRange - TARGET_RANGE_IN; // + means too far away

        boolean lined = Math.abs(lastBearing) <= BEARING_TOLERANCE_DEG
                     && Math.abs(rangeError)  <= RANGE_TOLERANCE_IN;

        if (lined) {
            robot.drive.stop();
            if (!settling) { settling = true; settleTimer.reset(); }
            else if (settleTimer.seconds() >= SETTLE_TIME_S) setState(State.FIRING);
            return;
        }

        settling = false;
        double turn = pPower(lastBearing, TURN_KP, BEARING_TOLERANCE_DEG, MIN_TURN_POWER, MAX_TURN_POWER);
        double fwd  = pPower(rangeError,  DRIVE_KP, RANGE_TOLERANCE_IN, MIN_DRIVE_POWER, MAX_DRIVE_POWER);
        if (CAMERA_FACES_BACKWARD) fwd = -fwd; // target is behind us, so "closer" means backing up
        robot.drive.arcade(fwd, turn);
    }

    private void firing() {
        robot.drive.stop();
        if (!shotStarted) {
            shotStarted = robot.catapult.fire(); // waits here if the arm was still resetting
            return;
        }
        if (robot.catapult.isReady()) {
            shotsRemaining--;
            setState(shotsRemaining > 0 ? State.FEEDING : State.DONE);
        }
    }

    private void feeding() {
        robot.intake.in();
        if (stateTimer.seconds() >= FEED_TIME_S) {
            robot.intake.stop();
            setState(State.ALIGNING); // re-aim: the shot may have nudged the robot
        }
    }

    private void setState(State s) {
        state = s;
        stateTimer.reset();
        settling = false;
        shotStarted = false;
    }

    /** P controller with a dead zone, a minimum (to beat friction) and a maximum (to stay controllable). */
    private static double pPower(double error, double kP, double tolerance, double min, double max) {
        if (Math.abs(error) <= tolerance) return 0;
        double magnitude = Math.min(max, Math.max(min, Math.abs(error * kP)));
        return Math.copySign(magnitude, error);
    }

    public void addTelemetry(Telemetry t) {
        t.addData("Aim state", state);
        t.addData("Shots left", shotsRemaining);
        t.addData("Sees target", seesTarget ? ("yes, tag " + targetId) : "no");
        t.addData("Bearing (deg)", "%.1f", lastBearing);
        t.addData("Range (in)", "%.1f  (want %.1f)", lastRange, TARGET_RANGE_IN);
    }
}
