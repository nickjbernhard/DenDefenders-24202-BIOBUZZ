# Den Defenders #24202 — Robot Code (BIOBUZZ 2026-27)

Separate from Canine Crew's code. Everything lives in the `dendefenders` package.

## Install
1. Copy this whole `dendefenders` folder into
   `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/`
2. Build and deploy from Android Studio.

## Robot Configuration (Driver Station → Configure Robot)
| Device | Type | Name |
|---|---|---|
| Front-left drive motor | your motor type | `frontLeft` |
| Front-right drive motor | your motor type | `frontRight` |
| Back-left drive motor | your motor type | `backLeft` |
| Back-right drive motor | your motor type | `backRight` |
| Catapult motor (encoder plugged in!) | your motor type | `catapult` |
| Intake motor | your motor type | `intake` |
| Webcam | Webcam | `Webcam 1` |

## OpModes
- **24202 Den Defenders TeleOp** — driver control. Hold **right bumper** to auto-aim and shoot.
- **24202 Den Defenders Auto Shoot** — aims at our HIVE and fires `AUTO_SHOTS` balls.
- **24202 Vision + Shot Tuner** — practice tool for tag IDs and shot distance.

Pick alliance during INIT: **X = Blue, B = Red**.
**Always put the catapult arm in the LOADED position before pressing INIT.**

## How auto-aim works
1. Webcam finds the closest HIVE AprilTag for our alliance.
2. Robot turns until the tag is centered (bearing ≈ 0°).
3. Robot drives forward/back until the distance equals `TARGET_RANGE_IN`.
4. Once it stays lined up for `SETTLE_TIME_S`, the catapult fires.
5. In Auto, the intake feeds the next ball and it repeats.

## Tuning checklist (all numbers in `DenConstants.java`)
1. **Drive directions** — prop the robot up and push the left stick forward. Every wheel
   should spin forward; flip `*_REVERSED` for any that don't. Then check strafing:
   left stick right should slide the robot right. If it goes diagonally, check that the
   rollers make an "X" when seen from above.
2. **Intake** — if "intake in" pushes balls out, flip `INTAKE_REVERSED`.
3. **Catapult** — choose `SWING` or `CYCLE`, then set `CATAPULT_FIRE_TICKS` (or
   `CATAPULT_TICKS_PER_SHOT`). Watch the encoder number in the Tuner while moving the arm by hand.
4. **Camera** — set `CAMERA_FACES_BACKWARD` if the webcam looks out the back.
5. **Tag IDs** — open the Tuner, point at each HIVE CELL, confirm red/blue ID ranges.
6. **Shot distance** — in the Tuner, find the spot where shots score, copy the `range`
   into `TARGET_RANGE_IN`.
7. **Aim speed** — robot wobbles back and forth → lower `TURN_KP`/`DRIVE_KP`.
   Robot stops short and never fires → raise `MIN_TURN_POWER`/`MIN_DRIVE_POWER`.
8. **Upright CELL** — once the Tuner's "upright" column is right, set `REQUIRE_UPRIGHT_CELL = true`.

## Notes for mentors
- This code was written without a compiler or robot handy; expect a first build to
  possibly need small fixes.
- FTC SDK v12+ can report HIVE tags as **cluster** detections. This code reads
  the standard `id` / `ftcPose` fields. If your SDK version changes how detections
  come back, only `DenVision.getTarget()` needs updating.
- Motion blur makes tags hard to read while turning; if detection drops out while
  aiming, lower `MAX_TURN_POWER` or see the `ConceptAprilTagOptimizeExposure` sample.
