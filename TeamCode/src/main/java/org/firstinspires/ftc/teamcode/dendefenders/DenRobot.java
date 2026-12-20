package org.firstinspires.ftc.teamcode.dendefenders;

import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * DEN DEFENDERS #24202 — the whole robot in one object.
 * Every OpMode starts with:  DenRobot robot = new DenRobot(hardwareMap);
 */
public class DenRobot {
    public final DenDrive    drive;
    public final DenCatapult catapult;
    public final DenIntake   intake;
    public final DenVision   vision;
    public final DenAutoAim  autoAim;

    public DenRobot(HardwareMap hw) {
        drive    = new DenDrive(hw);
        catapult = new DenCatapult(hw);
        intake   = new DenIntake(hw);
        vision   = new DenVision(hw);
        autoAim  = new DenAutoAim(this);
    }

    /** Call once every loop after START. */
    public void update() {
        catapult.update();
        autoAim.update();
    }

    public void stopAll() {
        autoAim.cancel();
        drive.stop();
        intake.stop();
        catapult.stop();
        vision.close();
    }
}
