package org.firstinspires.ftc.teamcode.dendefenders;

import static org.firstinspires.ftc.teamcode.dendefenders.DenConstants.*;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * DEN DEFENDERS #24202 — intake on one continuous-rotation servo.
 * (If your intake servo is a normal position servo instead, tell a mentor:
 *  change CRServo to Servo and use setPosition() in these methods.)
 */
public class DenIntake {
    private final CRServo servo;

    public DenIntake(HardwareMap hw) {
        servo = hw.get(CRServo.class, INTAKE);
        servo.setPower(0);
    }

    public void in()   { servo.setPower(INTAKE_IN_POWER); }
    public void out()  { servo.setPower(INTAKE_OUT_POWER); }
    public void stop() { servo.setPower(0); }
}
