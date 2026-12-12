package auto

import com.pedropathing.api.Paths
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

    // Configurable Mechanism Settings & Timings (Adjust these as needed!)
    private val pollenRpm = 4500.0
    private val intakePower = 0.8
    private val spinUpTimeSec = 2.0  // Time to spin flywheels before opening gate
    private val shootTimeSec = 3.0   // Time gate stays open to shoot

    private lateinit var follower: Follower
    private val stateTimer = ElapsedTime()

    // Mechanisms
    private lateinit var intake: Intake
    private lateinit var flywheel1: flywheel
    private lateinit var flywheel2: Flywheel2
    private lateinit var gate: Gate
    private lateinit var radius: Radius
    private lateinit var indicator: Indicator

    // Field Coordinates / Poses (Inches from start pose (0,0))
    private val startPose = Pose(0.0, 0.0, Math.toRadians(0.0))
    private val driveTargetPose = Pose(24.0, 0.0, Math.toRadians(0.0)) // Replace with coordinates from visualizer

    // Paths
    private lateinit var drivePath: Path

    // Autonomous States
    private enum class AutoState {
        SHOOT_POLLEN,
        STOP_MECHANISMS,
        DRIVE_PATH,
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

        // Build line path (or curves generated from the Pedro Path Visualizer)
        drivePath = Paths.line(startPose, driveTargetPose)

        telemetry.addLine("Pedro Auto Initialized")
        telemetry.update()
    }

    override fun start() {
        stateTimer.reset()
        currentState = AutoState.SHOOT_POLLEN

        // Set arm to pollen position and set LED color
        radius.pollen()
        indicator.setPollenColor()
    }

    override fun loop() {
        follower.update()

        when (currentState) {
            AutoState.SHOOT_POLLEN -> {
                // Spin up flywheels to pollen speed (4500 RPM) & run intake
                flywheel1.targetRpm = pollenRpm
                flywheel2.targetRpm = pollenRpm
                intake.power = intakePower

                // Once flywheels spin up, open gate to release game elements
                if (stateTimer.seconds() >= spinUpTimeSec) {
                    gate.goTarget()
                }

                // After total shooting time is complete, stop mechanisms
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

                // Start driving the Pedro Path
                follower.follow(drivePath)
                currentState = AutoState.DRIVE_PATH
            }

            AutoState.DRIVE_PATH -> {
                // Wait for Pedro Pathing follower to finish driving
                if (!follower.isBusy()) {
                    currentState = AutoState.FINISHED
                }
            }

            AutoState.FINISHED -> {
                // Auto sequence complete
            }
        }

        // Update mechanisms
        intake.write()
        flywheel1.write()
        flywheel2.write()
        gate.write()
        radius.write()
        indicator.write()

        // Telemetry
        val currentPose = follower.localizer.state().pose()
        telemetry.addData("Auto State", currentState)
        telemetry.addData("Robot X", "%.2f".format(currentPose.x()))
        telemetry.addData("Robot Y", "%.2f".format(currentPose.y()))
        telemetry.addData("Heading (deg)", "%.1f".format(Math.toDegrees(currentPose.heading())))
        telemetry.update()
    }
}
