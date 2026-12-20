package org.firstinspires.ftc.teamcode.dendefenders;

import static org.firstinspires.ftc.teamcode.dendefenders.DenConstants.*;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * DEN DEFENDERS #24202 — intake on one DC motor.
 * (This replaced the original continuous-rotation servo intake.)
 */
public class DenIntake {
    private final DcMotor motor;

    public DenIntake(HardwareMap hw) {
        motor = hw.get(DcMotor.class, INTAKE);
        motor.setDirection(INTAKE_REVERSED ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
        // FLOAT lets the rollers coast to a stop instead of jamming a ball
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setPower(0);
    }

    public void in()   { motor.setPower(INTAKE_IN_POWER); }
    public void out()  { motor.setPower(-INTAKE_OUT_POWER); }
    public void stop() { motor.setPower(0); }
}
