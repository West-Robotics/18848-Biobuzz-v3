package auto

import com.pedropathing.api.Paths
import com.pedropathing.api.PoseFactory
import com.pedropathing.follower.Follower
import com.pedropathing.paths.Path
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.OpMode
import com.qualcomm.robotcore.util.ElapsedTime
import org.firstinspires.ftc.teamcode.Flywheel2
import org.firstinspires.ftc.teamcode.Gate
import org.firstinspires.ftc.teamcode.Indicator
import org.firstinspires.ftc.teamcode.Intake
import org.firstinspires.ftc.teamcode.Radius
import org.firstinspires.ftc.teamcode.flywheel
import org.firstinspires.ftc.teamcode.pedro.Constants

@Autonomous(name = "Cooked Auto", group = "Autonomous")
class CookedAuto : OpMode() {

    private val pollenRpm = 4500.0
    private val intakePower = 0.8
    private val spinUpTimeSec = 3.0
    private val shootTimeSec = 2.0
    private val path2WaitTimeSec = 0.5
    private val path3WaitTimeSec = 0.5

    private lateinit var follower: Follower
    private val stateTimer = ElapsedTime()

    // Mechanisms
    private lateinit var intake: Intake
    private lateinit var flywheel1: flywheel
    private lateinit var flywheel2: Flywheel2
    private lateinit var gate: Gate
    private lateinit var radius: Radius
    private lateinit var indicator: Indicator

    private val poseFactory = PoseFactory.degrees()

    private val startPose = poseFactory.of(57.7369, 8.8106, 90.0)
    private val target1Pose = poseFactory.of(57.9685, 12.957, 90.0)
    private val target2Pose = poseFactory.of(15.0271, 12.9883, 270.0)
    private val target3Pose = poseFactory.of(8.868, 7.57, 270.0)
    private val target4Pose = poseFactory.of(15.105, 13.3597, 270.0)
    private val target5Pose = poseFactory.of(57.9025, 13.0756, 90.0)
    private val target6Pose = poseFactory.of(57.9533, 8.4554, 90.0)
    private val target7Pose = poseFactory.of(13.9359, 46.1509, 180.0)
    private val target8Pose = poseFactory.of(11.2747, 46.1712, 180.0)
    private val target9Pose = poseFactory.of(14.7425, 46.46, -175.2401)
    private val target10Pose = poseFactory.of(11.0802, 97.2314, 180.0)

    // Paths
    private lateinit var path1: Path
    private lateinit var path2: Path
    private lateinit var path3: Path
    private lateinit var path4: Path
    private lateinit var path5: Path
    private lateinit var path6: Path
    private lateinit var path7: Path
    private lateinit var path8: Path
    private lateinit var path9: Path
    private lateinit var path10: Path

    // Autonomous States
    private enum class AutoState {
        INITIAL_SPIN_UP,
        INITIAL_SHOOT,
        STOP_INITIAL_MECHANISMS,
        FOLLOW_PATH_1,
        FOLLOW_PATH_2,
        WAIT_AFTER_PATH_2,
        FOLLOW_PATH_3,
        WAIT_AFTER_PATH_3,
        FOLLOW_PATH_4,
        FOLLOW_PATH_5,
        FOLLOW_PATH_6,
        SECOND_SPIN_UP,
        SECOND_SHOOT,
        STOP_SECOND_SHOOT,
        FOLLOW_PATH_7,
        FOLLOW_PATH_8,
        FOLLOW_PATH_9,
        FOLLOW_PATH_10,
        FINISHED
    }

    private var currentState = AutoState.INITIAL_SPIN_UP

    override fun init() {
        follower = Constants.create(hardwareMap)
        follower.setPose(startPose)

        intake = Intake(hardwareMap)
        flywheel1 = flywheel(hardwareMap)
        flywheel2 = Flywheel2(hardwareMap)
        gate = Gate(hardwareMap)
        radius = Radius(hardwareMap)
        indicator = Indicator(hardwareMap)

        // Build Paths using Pedro Pathing API with heading interpolators
        path1 = Paths.line(startPose, target1Pose).linear(startPose, target1Pose)
        path2 = Paths.line(target1Pose, target2Pose).linear(target1Pose, target2Pose)
        path3 = Paths.line(target2Pose, target3Pose).linear(target2Pose, target3Pose)
        path4 = Paths.line(target3Pose, target4Pose).linear(target3Pose, target4Pose)
        path5 = Paths.line(target4Pose, target5Pose).linear(target4Pose, target5Pose)
        path6 = Paths.line(target5Pose, target6Pose).linear(target5Pose, target6Pose)
        path7 = Paths.line(target6Pose, target7Pose).linear(target6Pose, target7Pose)
        path8 = Paths.line(target7Pose, target8Pose).linear(target7Pose, target8Pose)
        path9 = Paths.line(target8Pose, target9Pose).reverseTangent()
        path10 = Paths.line(target9Pose, target10Pose).linear(target9Pose, target10Pose)

        telemetry.addLine("Pedro Auto Initialized")
        telemetry.update()
    }

    override fun start() {
        stateTimer.reset()
        currentState = AutoState.INITIAL_SPIN_UP

        radius.pollen()
        indicator.setPollenColor()
    }

    override fun loop() {
        follower.update()

        when (currentState) {
            AutoState.INITIAL_SPIN_UP -> {
                // Flywheels spin up to 4500 RPM, gate stays CLOSED, intake OFF
                flywheel1.targetRpm = pollenRpm
                flywheel2.targetRpm = pollenRpm
                intake.power = 0.0
                gate.goHome()

                // Wait 3 seconds for flywheels to get up to speed
                if (stateTimer.seconds() >= spinUpTimeSec) {
                    currentState = AutoState.INITIAL_SHOOT
                    stateTimer.reset()
                }
            }

            AutoState.INITIAL_SHOOT -> {
                // Flywheels stay at 4500 RPM, intake spins UP, gate OPENS to shoot
                flywheel1.targetRpm = pollenRpm
                flywheel2.targetRpm = pollenRpm
                intake.power = intakePower
                gate.goTarget()

                // Open & shoot for 2 seconds
                if (stateTimer.seconds() >= shootTimeSec) {
                    currentState = AutoState.STOP_INITIAL_MECHANISMS
                    stateTimer.reset()
                }
            }

            AutoState.STOP_INITIAL_MECHANISMS -> {
                // Stop flywheels & intake, CLOSE gate again
                intake.power = 0.0
                flywheel1.targetRpm = 0.0
                flywheel2.targetRpm = 0.0
                gate.goHome()

                // Start path 1
                follower.follow(path1)
                stateTimer.reset()
                currentState = AutoState.FOLLOW_PATH_1
            }

            AutoState.FOLLOW_PATH_1 -> {
                // Gate CLOSED, intake OFF during path 1
                gate.goHome()
                intake.power = 0.0

                if (stateTimer.seconds() > 0.25 && !follower.isBusy()) {
                    follower.follow(path2)
                    stateTimer.reset()
                    currentState = AutoState.FOLLOW_PATH_2
                }
            }

            AutoState.FOLLOW_PATH_2 -> {
                // Gate CLOSED, intake SPINNING during path 2
                gate.goHome()
                intake.power = intakePower

                if (stateTimer.seconds() > 0.25 && !follower.isBusy()) {
                    stateTimer.reset()
                    currentState = AutoState.WAIT_AFTER_PATH_2
                }
            }

            AutoState.WAIT_AFTER_PATH_2 -> {
                // Gate CLOSED, intake SPINNING during 0.5s pause
                gate.goHome()
                intake.power = intakePower

                if (stateTimer.seconds() >= path2WaitTimeSec) {
                    follower.follow(path3)
                    stateTimer.reset()
                    currentState = AutoState.FOLLOW_PATH_3
                }
            }

            AutoState.FOLLOW_PATH_3 -> {
                // Gate CLOSED, intake SPINNING during path 3
                gate.goHome()
                intake.power = intakePower

                if (stateTimer.seconds() > 0.25 && !follower.isBusy()) {
                    stateTimer.reset()
                    currentState = AutoState.WAIT_AFTER_PATH_3
                }
            }

            AutoState.WAIT_AFTER_PATH_3 -> {
                // Robot stationary 0.5s pause after path 3: Gate CLOSED, Intake ON, Flywheels OFF
                gate.goHome()
                intake.power = intakePower
                flywheel1.targetRpm = 0.0
                flywheel2.targetRpm = 0.0

                if (stateTimer.seconds() >= path3WaitTimeSec) {
                    intake.power = 0.0
                    follower.follow(path4)
                    stateTimer.reset()
                    currentState = AutoState.FOLLOW_PATH_4
                }
            }

            AutoState.FOLLOW_PATH_4 -> {
                // Path 4: Flywheel OFF, Gate CLOSED, Intake OFF
                gate.goHome()
                intake.power = 0.0
                flywheel1.targetRpm = 0.0
                flywheel2.targetRpm = 0.0

                if (stateTimer.seconds() > 0.25 && !follower.isBusy()) {
                    follower.follow(path5)
                    stateTimer.reset()
                    currentState = AutoState.FOLLOW_PATH_5
                }
            }

            AutoState.FOLLOW_PATH_5 -> {
                // Path 5: Flywheel OFF, Gate CLOSED, Intake ON
                gate.goHome()
                intake.power = intakePower
                flywheel1.targetRpm = 0.0
                flywheel2.targetRpm = 0.0

                if (stateTimer.seconds() > 0.25 && !follower.isBusy()) {
                    follower.follow(path6)
                    stateTimer.reset()
                    currentState = AutoState.FOLLOW_PATH_6
                }
            }

            AutoState.FOLLOW_PATH_6 -> {
                // Path 6: Flywheel OFF, Gate CLOSED, Intake ON
                gate.goHome()
                intake.power = intakePower
                flywheel1.targetRpm = 0.0
                flywheel2.targetRpm = 0.0

                if (stateTimer.seconds() > 0.25 && !follower.isBusy()) {
                    intake.power = 0.0
                    stateTimer.reset()
                    currentState = AutoState.SECOND_SPIN_UP
                }
            }

            AutoState.SECOND_SPIN_UP -> {
                // Flywheels spin up to 4500 RPM, gate stays CLOSED for 3s, intake OFF
                flywheel1.targetRpm = pollenRpm
                flywheel2.targetRpm = pollenRpm
                intake.power = 0.0
                gate.goHome()

                if (stateTimer.seconds() >= spinUpTimeSec) {
                    currentState = AutoState.SECOND_SHOOT
                    stateTimer.reset()
                }
            }

            AutoState.SECOND_SHOOT -> {
                // Flywheels at 4500 RPM, intake SPINNING, gate OPENS for 2s to shoot
                flywheel1.targetRpm = pollenRpm
                flywheel2.targetRpm = pollenRpm
                intake.power = intakePower
                gate.goTarget()

                if (stateTimer.seconds() >= shootTimeSec) {
                    currentState = AutoState.STOP_SECOND_SHOOT
                    stateTimer.reset()
                }
            }

            AutoState.STOP_SECOND_SHOOT -> {
                // Turn off flywheels & intake, CLOSE gate again
                intake.power = 0.0
                flywheel1.targetRpm = 0.0
                flywheel2.targetRpm = 0.0
                gate.goHome()

                // Start path 7
                follower.follow(path7)
                stateTimer.reset()
                currentState = AutoState.FOLLOW_PATH_7
            }

            AutoState.FOLLOW_PATH_7 -> {
                // Path 7: Everything OFF, Gate CLOSED
                gate.goHome()
                intake.power = 0.0
                flywheel1.targetRpm = 0.0
                flywheel2.targetRpm = 0.0

                if (stateTimer.seconds() > 0.25 && !follower.isBusy()) {
                    follower.follow(path8)
                    stateTimer.reset()
                    currentState = AutoState.FOLLOW_PATH_8
                }
            }

            AutoState.FOLLOW_PATH_8 -> {
                gate.goHome()
                intake.power = 0.0
                flywheel1.targetRpm = 0.0
                flywheel2.targetRpm = 0.0

                if (stateTimer.seconds() > 0.25 && !follower.isBusy()) {
                    follower.follow(path9)
                    stateTimer.reset()
                    currentState = AutoState.FOLLOW_PATH_9
                }
            }

            AutoState.FOLLOW_PATH_9 -> {
                gate.goHome()
                intake.power = 0.0
                flywheel1.targetRpm = 0.0
                flywheel2.targetRpm = 0.0

                if (stateTimer.seconds() > 0.25 && !follower.isBusy()) {
                    follower.follow(path10)
                    stateTimer.reset()
                    currentState = AutoState.FOLLOW_PATH_10
                }
            }

            AutoState.FOLLOW_PATH_10 -> {
                gate.goHome()
                intake.power = 0.0
                flywheel1.targetRpm = 0.0
                flywheel2.targetRpm = 0.0

                if (stateTimer.seconds() > 0.25 && !follower.isBusy()) {
                    currentState = AutoState.FINISHED
                }
            }

            AutoState.FINISHED -> {
                gate.goHome()
                intake.power = 0.0
                flywheel1.targetRpm = 0.0
                flywheel2.targetRpm = 0.0
            }
        }

        intake.write()
        flywheel1.write()
        flywheel2.write()
        gate.write()
        radius.write()
        indicator.write()

        val currentPose = follower.localizer.state().pose()
        telemetry.addData("Auto State", currentState)
        telemetry.addData("Robot X", "%.2f".format(currentPose.x()))
        telemetry.addData("Robot Y", "%.2f".format(currentPose.y()))
        telemetry.addData("Heading (deg)", "%.1f".format(Math.toDegrees(currentPose.heading())))
        telemetry.update()
    }
}
