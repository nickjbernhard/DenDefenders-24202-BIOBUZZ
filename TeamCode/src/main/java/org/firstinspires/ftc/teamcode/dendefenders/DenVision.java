package org.firstinspires.ftc.teamcode.dendefenders;

import static org.firstinspires.ftc.teamcode.dendefenders.DenConstants.*;

import android.util.Size;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagGameDatabase;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

/**
 * DEN DEFENDERS #24202 — webcam + AprilTag processor.
 *
 * getTarget() returns the closest HIVE tag for OUR alliance, or null.
 * Useful numbers on a detection (inches / degrees):
 *   ftcPose.range   – straight-line distance from camera to the target
 *   ftcPose.bearing – how far left (+) or right (−) of center the target is
 *   ftcPose.roll    – used to check whether the CELL is facing up
 */
public class DenVision {
    public enum Alliance { RED, BLUE }

    private final AprilTagProcessor tags;
    private final VisionPortal portal;
    private Alliance alliance = Alliance.RED;

    public DenVision(HardwareMap hw) {
        tags = new AprilTagProcessor.Builder()
                .setTagLibrary(AprilTagGameDatabase.getCurrentGameTagLibrary())
                .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
                .build();
        tags.setDecimation(2); // faster detection; tags are still readable at shooting range

        portal = new VisionPortal.Builder()
                .setCamera(hw.get(WebcamName.class, WEBCAM))
                .setCameraResolution(new Size(640, 480))
                .addProcessor(tags)
                .build();
    }

    public void setAlliance(Alliance a) { alliance = a; }
    public Alliance getAlliance()        { return alliance; }

    public List<AprilTagDetection> getAllDetections() { return tags.getDetections(); }

    public boolean isOurAlliance(int id) {
        return alliance == Alliance.RED
                ? id >= RED_TAG_MIN  && id <= RED_TAG_MAX
                : id >= BLUE_TAG_MIN && id <= BLUE_TAG_MAX;
    }

    public static boolean isUpright(AprilTagDetection d) {
        return d.ftcPose != null && Math.abs(d.ftcPose.roll) < 90;
    }

    /** Closest tag we are allowed to shoot at, or null if none is visible. */
    public AprilTagDetection getTarget() {
        AprilTagDetection best = null;
        for (AprilTagDetection d : tags.getDetections()) {
            if (d.metadata == null || d.ftcPose == null) continue; // unknown tag, no pose
            if (!isOurAlliance(d.id)) continue;
            if (REQUIRE_UPRIGHT_CELL && !isUpright(d)) continue;
            if (best == null || d.ftcPose.range < best.ftcPose.range) best = d;
        }
        return best;
    }

    public void close() { portal.close(); }
}
