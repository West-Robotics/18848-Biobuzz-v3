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

    private val start = poseFactory.of(56.0, 8.0, 90.0)
    private val path1Target = poseFactory.of(33.1886, 24.0732, 180.0)
    private val point2Start = poseFactory.of(33.1886, 24.0732, 180.0)
    private val point2Target = poseFactory.of(9.1396, 101.3265, 180.0)

    // Paths
    private lateinit var path1: Path
    private lateinit var path2: Path

    // Autonomous States
    private enum class AutoState {
        INITIAL_SPIN_UP,
        INITIAL_SHOOT,
        STOP_INITIAL_MECHANISMS,
        FOLLOW_PATH_1,
        FOLLOW_PATH_2,
        FINISHED
    }

    private var currentState = AutoState.INITIAL_SPIN_UP

    override fun init() {
        follower = Constants.create(hardwareMap)
        follower.setPose(start)

        intake = Intake(hardwareMap)
        flywheel1 = flywheel(hardwareMap)
        flywheel2 = Flywheel2(hardwareMap)
        gate = Gate(hardwareMap)
        radius = Radius(hardwareMap)
        indicator = Indicator(hardwareMap)

        // Build Paths using Pedro Pathing API with heading interpolators
        path1 = Paths.line(start, path1Target).linear(start, path1Target)
        path2 = Paths.line(point2Start, point2Target).linear(point2Start, point2Target)

        telemetry.addLine("CookedAuto Initialized")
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
                flywheel1.targetRpm = pollenRpm
                flywheel2.targetRpm = pollenRpm
                intake.power = 0.0
                gate.goHome()

                if (stateTimer.seconds() >= spinUpTimeSec) {
                    currentState = AutoState.INITIAL_SHOOT
                    stateTimer.reset()
                }
            }

            AutoState.INITIAL_SHOOT -> {
                flywheel1.targetRpm = pollenRpm
                flywheel2.targetRpm = pollenRpm
                intake.power = intakePower
                gate.goTarget()

                if (stateTimer.seconds() >= shootTimeSec) {
                    currentState = AutoState.STOP_INITIAL_MECHANISMS
                    stateTimer.reset()
                }
            }

            AutoState.STOP_INITIAL_MECHANISMS -> {
                intake.power = 0.0
                flywheel1.targetRpm = 0.0
                flywheel2.targetRpm = 0.0
                gate.goHome()

                follower.follow(path1)
                stateTimer.reset()
                currentState = AutoState.FOLLOW_PATH_1
            }

            AutoState.FOLLOW_PATH_1 -> {
                gate.goHome()
                intake.power = 0.0

                if (stateTimer.seconds() > 0.25 && !follower.isBusy()) {
                    follower.follow(path2)
                    stateTimer.reset()
                    currentState = AutoState.FOLLOW_PATH_2
                }
            } 

            AutoState.FOLLOW_PATH_2 -> {
                gate.goHome()
                intake.power = intakePower

                if (stateTimer.seconds() > 0.25 && !follower.isBusy()) {
                    intake.power = 0.0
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
