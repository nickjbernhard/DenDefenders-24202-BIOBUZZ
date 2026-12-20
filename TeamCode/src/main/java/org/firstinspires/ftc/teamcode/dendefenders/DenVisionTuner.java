package org.firstinspires.ftc.teamcode.dendefenders;

import static org.firstinspires.ftc.teamcode.dendefenders.DenConstants.*;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

/**
 * DEN DEFENDERS #24202 — Vision + Shot Tuner (practice only)
 *
 * Use this to:
 *   1. Confirm which tag IDs are red vs blue (fixes DenConstants if wrong).
 *   2. Find TARGET_RANGE_IN: drive to a spot, press A to fire. When shots
 *      score every time, write down the "range" shown — that's your number.
 *   3. Check the "upright" column flips correctly when the HIVE tips,
 *      then turn on REQUIRE_UPRIGHT_CELL.
 *
 * Controls: drive/strafe with left stick, turn with right stick, A = fire, right/left trigger = intake,
 *           X/B = Blue/Red alliance.
 */
@TeleOp(name = "24202 Vision + Shot Tuner", group = "Den Defenders 24202")
public class DenVisionTuner extends LinearOpMode {

    @Override
    public void runOpMode() {
        DenRobot robot = new DenRobot(hardwareMap);
        telemetry.addLine("Arm LOADED? Press START.");
        telemetry.update();
        waitForStart();

        boolean lastA = false;
        while (opModeIsActive()) {
            if (gamepad1.x) robot.vision.setAlliance(DenVision.Alliance.BLUE);
            if (gamepad1.b) robot.vision.setAlliance(DenVision.Alliance.RED);

            robot.drive.drive(-gamepad1.left_stick_y * 0.5, gamepad1.left_stick_x * 0.5,
                              -gamepad1.right_stick_x * 0.4); // slow for tuning
            if (gamepad1.a && !lastA) robot.catapult.fire();
            lastA = gamepad1.a;
            if (gamepad1.right_trigger > 0.2)     robot.intake.in();
            else if (gamepad1.left_trigger > 0.2) robot.intake.out();
            else                                  robot.intake.stop();

            robot.update();

            telemetry.addData("Alliance", robot.vision.getAlliance());
            telemetry.addData("TARGET_RANGE_IN now", "%.1f", TARGET_RANGE_IN);
            AprilTagDetection target = robot.vision.getTarget();
            telemetry.addData("Auto-aim would pick", target == null ? "nothing" : ("tag " + target.id));
            telemetry.addLine("id  ours  upright  range  bearing  roll");
            for (AprilTagDetection d : robot.vision.getAllDetections()) {
                if (d.ftcPose == null) {
                    telemetry.addLine(d.id + "  (no pose — not in tag library)");
                    continue;
                }
                telemetry.addLine(String.format("%d  %s  %s  %.1f  %.1f  %.0f",
                        d.id,
                        robot.vision.isOurAlliance(d.id) ? "Y" : "n",
                        DenVision.isUpright(d) ? "Y" : "n",
                        d.ftcPose.range, d.ftcPose.bearing, d.ftcPose.roll));
            }
            telemetry.addData("Catapult", "%s @ %d", robot.catapult.getState(), robot.catapult.getPosition());
            telemetry.update();
        }
        robot.stopAll();
    }
}
