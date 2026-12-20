package org.firstinspires.ftc.teamcode.dendefenders;

import static org.firstinspires.ftc.teamcode.dendefenders.DenConstants.*;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

/** DEN DEFENDERS #24202 — two-motor tank drive (one motor per side). */
public class DenDrive {
    private final DcMotor left;
    private final DcMotor right;

    public DenDrive(HardwareMap hw) {
        left  = hw.get(DcMotor.class, LEFT_DRIVE);
        right = hw.get(DcMotor.class, RIGHT_DRIVE);

        left.setDirection(LEFT_DRIVE_REVERSED ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
        right.setDirection(RIGHT_DRIVE_REVERSED ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);

        for (DcMotor m : new DcMotor[]{left, right}) {
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); // stops crisply when aiming
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            m.setPower(0);
        }
    }

    /**
     * @param forward + drives forward
     * @param turn    + turns LEFT (counter-clockwise)
     */
    public void arcade(double forward, double turn) {
        double l = forward - turn;
        double r = forward + turn;
        double max = Math.max(1.0, Math.max(Math.abs(l), Math.abs(r)));
        left.setPower(l / max);
        right.setPower(r / max);
    }

    public void stop() {
        left.setPower(0);
        right.setPower(0);
    }
}
