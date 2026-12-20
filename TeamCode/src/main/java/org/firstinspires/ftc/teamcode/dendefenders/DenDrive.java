package org.firstinspires.ftc.teamcode.dendefenders;

import static org.firstinspires.ftc.teamcode.dendefenders.DenConstants.*;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * DEN DEFENDERS #24202 — four-motor mecanum drive.
 *
 * Mecanum wheels have rollers at 45°, so by spinning the four wheels in
 * different combinations the robot can drive forward, slide sideways
 * (strafe), and turn — all at the same time.
 *
 *   front of robot
 *   FL \\   // FR      Seen from ABOVE, the rollers should make an "X".
 *   BL //   \\ BR      If strafing goes diagonal, a wheel is on the wrong corner.
 */
public class DenDrive {
    private final DcMotor frontLeft, frontRight, backLeft, backRight;

    public DenDrive(HardwareMap hw) {
        frontLeft  = hw.get(DcMotor.class, FRONT_LEFT_DRIVE);
        frontRight = hw.get(DcMotor.class, FRONT_RIGHT_DRIVE);
        backLeft   = hw.get(DcMotor.class, BACK_LEFT_DRIVE);
        backRight  = hw.get(DcMotor.class, BACK_RIGHT_DRIVE);

        setDirection(frontLeft,  FRONT_LEFT_REVERSED);
        setDirection(frontRight, FRONT_RIGHT_REVERSED);
        setDirection(backLeft,   BACK_LEFT_REVERSED);
        setDirection(backRight,  BACK_RIGHT_REVERSED);

        for (DcMotor m : new DcMotor[]{frontLeft, frontRight, backLeft, backRight}) {
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); // stops crisply when aiming
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            m.setPower(0);
        }
    }

    private static void setDirection(DcMotor m, boolean reversed) {
        m.setDirection(reversed ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
    }

    /**
     * Drive the robot. All inputs are -1 to 1.
     * @param forward + drives forward
     * @param strafe  + slides RIGHT
     * @param turn    + turns LEFT (counter-clockwise)
     */
    public void drive(double forward, double strafe, double turn) {
        strafe *= STRAFE_CORRECTION; // mecanum wheels strafe slower than they drive forward

        double fl = forward + strafe - turn;
        double fr = forward - strafe + turn;
        double bl = forward - strafe - turn;
        double br = forward + strafe + turn;

        // If any wheel would get more than 100% power, scale ALL of them down
        // together. That keeps the robot moving in the direction you asked for.
        double max = Math.max(1.0, Math.max(Math.max(Math.abs(fl), Math.abs(fr)),
                                            Math.max(Math.abs(bl), Math.abs(br))));
        frontLeft.setPower(fl / max);
        frontRight.setPower(fr / max);
        backLeft.setPower(bl / max);
        backRight.setPower(br / max);
    }

    /** Forward and turn only (no strafe). Used by auto-aim. */
    public void arcade(double forward, double turn) {
        drive(forward, 0, turn);
    }

    public void stop() {
        drive(0, 0, 0);
    }
}
