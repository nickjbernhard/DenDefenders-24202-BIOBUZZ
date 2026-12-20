# Instructions for Claude — Den Defenders #24202

- This repo holds ONLY Den Defenders (#24202) code. Never add Canine Crew (#24549) code here.
- All robot code lives in `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/dendefenders/`.
- Tunable numbers go in `DenConstants.java`, not scattered through other files.
- Code is read by middle school students: keep comments plain and explain the "why".
- After every code change made in a Claude session, commit with a clear message and
  push to `main` so the repository stays up to date.

## FTC SDK
- This repo contains FIRST's official FtcRobotController SDK (remote `upstream`,
  https://github.com/FIRST-Tech-Challenge/FtcRobotController, branch `master`).
- Don't edit files in `FtcRobotController/` or the Gradle build files unless a team member asks.
- To update the SDK: `git fetch upstream` then `git merge upstream/master`.
  If README.md conflicts, keep the team's README (ours).
