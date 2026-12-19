package auto

import com.pedropathing.api.Paths
import com.pedropathing.api.PoseFactory
import com.pedropathing.follower.Follower
import com.pedropathing.paths.Path
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.pedro.Constants

@Autonomous(name = "Drive Straight To Park Auto", group = "Autonomous")
class DrivetoParkAuto : LinearOpMode() {

    private lateinit var follower: Follower
    private val poseFactory = PoseFactory.degrees()

    private val start = poseFactory.of(56.0, 8.0, 90.0)
    private val path1Target = poseFactory.of(33.1886, 24.0732, 180.0)
    private val point2Start = poseFactory.of(33.1886, 24.0732, 180.0)
    private val point2Target = poseFactory.of(8.4448, 98.4316, 180.0)

    private lateinit var path1: Path
    private lateinit var path2: Path

    override fun runOpMode() {
        follower = Constants.create(hardwareMap)
        follower.setPose(start)

        path1 = Paths.line(start, path1Target).linear(start, path1Target)
        path2 = Paths.line(point2Start, point2Target).linear(point2Start, point2Target)

        telemetry.addLine("Initialized. Ready to start.")
        telemetry.update()

        waitForStart()

        if (opModeIsActive()) {
            // Follow Path 1
            follower.follow(path1)
            while (opModeIsActive() && follower.isBusy()) {
                follower.update()
                telemetry.addData("Path", "1")
                telemetry.addData("X", follower.localizer.state().pose().x())
                telemetry.addData("Y", follower.localizer.state().pose().y())
                telemetry.update()
            }

            follower.follow(path2)
            while (opModeIsActive() && follower.isBusy()) {
                follower.update()
                telemetry.addData("Path", "2")
                telemetry.addData("X", follower.localizer.state().pose().x())
                telemetry.addData("Y", follower.localizer.state().pose().y())
                telemetry.update()
            }
        }
    }
}
