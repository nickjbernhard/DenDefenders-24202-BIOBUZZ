package org.firstinspires.ftc.teamcode.dendefenders;

import static org.firstinspires.ftc.teamcode.dendefenders.DenConstants.*;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * DEN DEFENDERS #24202 — Autonomous: aim at our HIVE and shoot AUTO_SHOTS balls.
 *
 * INIT: X = Blue alliance, B = Red alliance.
 * Set the robot down so the webcam can see the HIVE (or set AUTO_SEARCH_TURN_POWER
 * so it spins slowly to find it).
 */
@Autonomous(name = "24202 Den Defenders Auto Shoot", group = "Den Defenders 24202")
public class DenAutoShoot extends LinearOpMode {

    @Override
    public void runOpMode() {
        DenRobot robot = new DenRobot(hardwareMap);

        while (opModeInInit()) {
            if (gamepad1.x) robot.vision.setAlliance(DenVision.Alliance.BLUE);
            if (gamepad1.b) robot.vision.setAlliance(DenVision.Alliance.RED);
            telemetry.addLine("Den Defenders 24202 AUTO — arm must be LOADED now");
            telemetry.addData("Alliance (X=Blue, B=Red)", robot.vision.getAlliance());
            telemetry.addData("Sees our HIVE", robot.vision.getTarget() != null);
            telemetry.update();
        }

        ElapsedTime matchTimer = new ElapsedTime();
        robot.autoAim.setSearchTurnPower(AUTO_SEARCH_TURN_POWER);
        robot.autoAim.start(AUTO_SHOTS);

        // ---- Shoot ----
        while (opModeIsActive() && robot.autoAim.isRunning() && matchTimer.seconds() < AUTO_TIME_LIMIT_S) {
            robot.update();
            robot.autoAim.addTelemetry(telemetry);
            telemetry.update();
        }
        robot.autoAim.cancel();
        robot.drive.stop();

        // ---- Optional: drive away ----
        if (AUTO_LEAVE_TIME_S > 0) {
            ElapsedTime leaveTimer = new ElapsedTime();
            while (opModeIsActive() && leaveTimer.seconds() < AUTO_LEAVE_TIME_S
                    && matchTimer.seconds() < AUTO_TIME_LIMIT_S) {
                robot.drive.arcade(AUTO_LEAVE_POWER, 0);
                robot.update();
            }
            robot.drive.stop();
        }

        // Keep the catapult holding until the match ends
        while (opModeIsActive()) {
            robot.update();
            telemetry.addData("Auto", "finished: %s", robot.autoAim.getState());
            telemetry.update();
        }
        robot.stopAll();
    }
}
