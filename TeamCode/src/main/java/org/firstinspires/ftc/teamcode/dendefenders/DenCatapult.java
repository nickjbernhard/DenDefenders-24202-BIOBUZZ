package org.firstinspires.ftc.teamcode.dendefenders;

import static org.firstinspires.ftc.teamcode.dendefenders.DenConstants.*;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * DEN DEFENDERS #24202 — catapult on one encoder motor.
 *
 * Call fire() once to start a shot, and update() EVERY loop.
 * The catapult never blocks the program, so the robot can keep driving.
 *
 *   READY ──fire()──► FIRING ──(at fire position)──► RESETTING ──(at load position)──► READY
 *   (CYCLE mode skips RESETTING: one full turn brings the arm back to loaded.)
 */
public class DenCatapult {
    public enum State { READY, FIRING, RESETTING }

    private final DcMotor motor;
    private final ElapsedTime moveTimer = new ElapsedTime();
    private State state = State.READY;
    private int loadTarget = CATAPULT_LOAD_TICKS;
    private boolean started = false;

    public DenCatapult(HardwareMap hw) {
        motor = hw.get(DcMotor.class, CATAPULT);
        motor.setDirection(CATAPULT_REVERSED ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER); // arm must be LOADED at init
        motor.setTargetPosition(loadTarget);
        motor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        motor.setPower(0); // no movement during INIT
    }

    /** Start a shot. Returns false (and does nothing) if a shot is already in progress. */
    public boolean fire() {
        if (state != State.READY) return false;
        started = true; // so update() doesn't overwrite this move with the hold command
        if (CATAPULT_MODE == CatapultMode.CYCLE) {
            loadTarget += CATAPULT_TICKS_PER_SHOT;
            moveTo(loadTarget, CATAPULT_FIRE_POWER);
        } else {
            moveTo(CATAPULT_FIRE_TICKS, CATAPULT_FIRE_POWER);
        }
        state = State.FIRING;
        return true;
    }

    /** Call every loop after START. */
    public void update() {
        if (!started) {           // first loop after START: begin holding the arm down
            started = true;
            moveTo(loadTarget, CATAPULT_HOLD_POWER);
        }
        boolean arrived = Math.abs(motor.getCurrentPosition() - motor.getTargetPosition()) <= CATAPULT_TOLERANCE_TICKS;
        boolean timedOut = moveTimer.seconds() > CATAPULT_MOVE_TIMEOUT_S;

        switch (state) {
            case FIRING:
                if (arrived || timedOut) {
                    if (CATAPULT_MODE == CatapultMode.CYCLE) {
                        motor.setPower(CATAPULT_HOLD_POWER);
                        state = State.READY;
                    } else {
                        moveTo(loadTarget, CATAPULT_RESET_POWER);
                        state = State.RESETTING;
                    }
                }
                break;
            case RESETTING:
                if (arrived || timedOut) {
                    motor.setPower(CATAPULT_HOLD_POWER);
                    state = State.READY;
                }
                break;
            case READY:
            default:
                break;
        }
    }

    private void moveTo(int target, double power) {
        motor.setTargetPosition(target);
        motor.setPower(power);
        moveTimer.reset();
    }

    public boolean isReady()   { return state == State.READY; }
    public State   getState()  { return state; }
    public int     getPosition() { return motor.getCurrentPosition(); }

    public void stop() { motor.setPower(0); }
}
