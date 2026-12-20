package org.firstinspires.ftc.teamcode.dendefenders;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * DEN DEFENDERS #24202 — Driver Control
 *
 * INIT:  X = Blue alliance, B = Red alliance
 *
 * gamepad1
 *   Left stick Y ........ drive forward / back
 *   Left stick X ........ strafe (slide sideways)
 *   Right stick X ....... turn
 *   Right bumper (HOLD) . AUTO AIM + SHOOT one ball (let go to cancel)
 *   A ................... manual fire
 *   Right trigger ....... intake in
 *   Left trigger ........ intake out
 */
@TeleOp(name = "24202 Den Defenders TeleOp", group = "Den Defenders 24202")
public class DenTeleOp extends LinearOpMode {

    @Override
    public void runOpMode() {
        DenRobot robot = new DenRobot(hardwareMap);

        while (opModeInInit()) {
            if (gamepad1.x) robot.vision.setAlliance(DenVision.Alliance.BLUE);
            if (gamepad1.b) robot.vision.setAlliance(DenVision.Alliance.RED);
            telemetry.addLine("Den Defenders 24202 — arm must be LOADED now");
            telemetry.addData("Alliance (X=Blue, B=Red)", robot.vision.getAlliance());
            telemetry.update();
        }

        boolean lastBumper = false;
        boolean lastA = false;

        while (opModeIsActive()) {
            boolean bumper = gamepad1.right_bumper;

            // ---- Auto aim: starts on press, cancels on release ----
            if (bumper && !lastBumper) robot.autoAim.start(1);
            if (!bumper && robot.autoAim.isRunning()) robot.autoAim.cancel();
            lastBumper = bumper;

            robot.update();

            if (!robot.autoAim.isRunning()) {
                // ---- Driver in control ----
                // Stick Y is negative when pushed forward, so flip it.
                // Turn is flipped too: pushing right should turn right (clockwise).
                robot.drive.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, -gamepad1.right_stick_x);

                if (gamepad1.a && !lastA) robot.catapult.fire();

                if (gamepad1.right_trigger > 0.2)      robot.intake.in();
                else if (gamepad1.left_trigger > 0.2)  robot.intake.out();
                else                                   robot.intake.stop();
            }
            lastA = gamepad1.a;

            telemetry.addData("Alliance", robot.vision.getAlliance());
            telemetry.addData("Catapult", "%s  @ %d", robot.catapult.getState(), robot.catapult.getPosition());
            robot.autoAim.addTelemetry(telemetry);
            telemetry.update();
        }

        robot.stopAll();
    }
}
