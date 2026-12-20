# Den Defenders — FTC Team #24202 — BIOBUZZ 2026-27

Robot code for the Den Defenders, Career Academy Middle School, South Bend, IN.
(Canine Crew #24549's code is kept separately.)

## Robot
- Mecanum drive: four motors (drive, strafe and turn)
- Catapult: one motor with encoder
- Intake: one motor
- Webcam: AprilTag auto-aim at the HIVE

## Where the code goes
All team code is in
`TeamCode/src/main/java/org/firstinspires/ftc/teamcode/dendefenders/`.

This repo is a complete Android Studio project built on FIRST's official
[FtcRobotController SDK](https://github.com/FIRST-Tech-Challenge/FtcRobotController) (v12.0, BIOBUZZ).
To use it: clone or download this repo, open the folder in Android Studio,
plug into the Control Hub, and click Run.

See [the code README](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/dendefenders/README.md)
for the robot configuration names, OpModes, and the tuning checklist.

## Updating the FTC SDK
When FIRST releases a new SDK version, merge it from the official repo:
```
git remote add upstream https://github.com/FIRST-Tech-Challenge/FtcRobotController.git   # first time only
git fetch upstream
git merge upstream/master
```
