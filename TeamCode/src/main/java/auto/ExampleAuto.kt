package auto

import com.pedropathing.api.Paths
import com.pedropathing.api.PoseFactory
import com.pedropathing.follower.Follower
import com.pedropathing.math.Pose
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

@Autonomous(name = "Pedro Auto", group = "Autonomous")
class ExampleAuto : OpMode() {

    // Configurable Mechanism Settings & Timings
    private val pollenRpm = 4500.0
    private val intakePower = 0.8
    private val spinUpTimeSec = 2.0
    private val shootTimeSec = 3.0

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

    private val pathScale = 1.5 // Multiplier to scale path distances

    private val startPose = poseFactory.of(56.579, 13.3265, 90.0)
    private val target1Pose = scalePose(startPose, poseFactory.of(8.0614, 13.0728, 270.0), pathScale)
    private val target2Pose = scalePose(startPose, poseFactory.of(14.0628, 18.802, 270.0), pathScale)
    private val target3Pose = scalePose(startPose, poseFactory.of(13.9359, 46.1509, 180.0), pathScale)
    private val target4Pose = scalePose(startPose, poseFactory.of(8.6115, 45.9396, 180.0), pathScale)
    private val target5Pose = scalePose(startPose, poseFactory.of(13.1214, 45.881, 179.2552), pathScale)
    private val target6Pose = scalePose(startPose, poseFactory.of(9.3433, 106.6107, 180.0), pathScale)

    private fun scalePose(start: Pose, target: Pose, scale: Double): Pose {
        val dx = (target.x() - start.x()) * scale
        val dy = (target.y() - start.y()) * scale
        return poseFactory.of(start.x() + dx, start.y() + dy, Math.toDegrees(target.heading()))
    }

    // Paths
    private lateinit var path1: Path
    private lateinit var path2: Path
    private lateinit var path3: Path
    private lateinit var path4: Path
    private lateinit var path5: Path
    private lateinit var path6: Path

    // Autonomous States
    private enum class AutoState {
        SHOOT_POLLEN,
        STOP_MECHANISMS,
        FOLLOW_PATH_1,
        FOLLOW_PATH_2,
        FOLLOW_PATH_3,
        FOLLOW_PATH_4,
        FOLLOW_PATH_5,
        FOLLOW_PATH_6,
        FINISHED
    }

    private var currentState = AutoState.SHOOT_POLLEN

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
        path5 = Paths.line(target4Pose, target5Pose).reverseTangent()
        path6 = Paths.line(target5Pose, target6Pose).linear(target5Pose, target6Pose)

        telemetry.addLine("Pedro Auto Initialized")
        telemetry.update()
    }

    override fun start() {
        stateTimer.reset()
        currentState = AutoState.SHOOT_POLLEN

        radius.pollen()
        indicator.setPollenColor()
    }

    override fun loop() {
        follower.update()

        when (currentState) {
            AutoState.SHOOT_POLLEN -> {
                flywheel1.targetRpm = pollenRpm
                flywheel2.targetRpm = pollenRpm
                intake.power = intakePower

                if (stateTimer.seconds() >= spinUpTimeSec) {
                    gate.goTarget()
                }

                if (stateTimer.seconds() >= (spinUpTimeSec + shootTimeSec)) {
                    currentState = AutoState.STOP_MECHANISMS
                    stateTimer.reset()
                }
            }

            AutoState.STOP_MECHANISMS -> {
                intake.power = 0.0
                flywheel1.targetRpm = 0.0
                flywheel2.targetRpm = 0.0
                gate.goHome()

                // Start path 1
                follower.follow(path1)
                currentState = AutoState.FOLLOW_PATH_1
            }

            AutoState.FOLLOW_PATH_1 -> {
                if (!follower.isBusy()) {
                    follower.follow(path2)
                    currentState = AutoState.FOLLOW_PATH_2
                }
            }

            AutoState.FOLLOW_PATH_2 -> {
                if (!follower.isBusy()) {
                    follower.follow(path3)
                    currentState = AutoState.FOLLOW_PATH_3
                }
            }

            AutoState.FOLLOW_PATH_3 -> {
                if (!follower.isBusy()) {
                    follower.follow(path4)
                    currentState = AutoState.FOLLOW_PATH_4
                }
            }

            AutoState.FOLLOW_PATH_4 -> {
                if (!follower.isBusy()) {
                    follower.follow(path5)
                    currentState = AutoState.FOLLOW_PATH_5
                }
            }

            AutoState.FOLLOW_PATH_5 -> {
                if (!follower.isBusy()) {
                    follower.follow(path6)
                    currentState = AutoState.FOLLOW_PATH_6
                }
            }

            AutoState.FOLLOW_PATH_6 -> {
                if (!follower.isBusy()) {
                    currentState = AutoState.FINISHED
                }
            }

            AutoState.FINISHED -> {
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
