package auto

import com.pedropathing.api.Paths
import com.pedropathing.api.PoseFactory
import com.pedropathing.follower.Follower
import com.pedropathing.math.Pose
import com.pedropathing.paths.Path
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.pedro.Constants

@Autonomous(name = "Drive Straight To Park Auto", group = "Autonomous")
class DrivetoParkAuto : LinearOpMode() {

    private lateinit var follower: Follower
    private val poseFactory = PoseFactory.degrees()

    private val pathmultiply = 1.8

    private val start = poseFactory.of(56.0, 8.0, 90.0)
    private val point1 = scalePose(start, poseFactory.of(33.1886, 24.0732, 180.0), pathmultiply)
    private val point2 = scalePose(start, poseFactory.of(8.4448, 98.4316, 180.0), pathmultiply)

    private fun scalePose(start: Pose, target: Pose, scale: Double): Pose {
        val dx = (target.x() - start.x()) * scale
        val dy = (target.y() - start.y()) * scale
        return poseFactory.of(start.x() + dx, start.y() + dy, Math.toDegrees(target.heading()))
    }

    private lateinit var path1: Path
    private lateinit var path2: Path

    override fun runOpMode() {
        follower = Constants.create(hardwareMap)
        follower.setPose(start)

        path1 = Paths.line(start, point1).linear(start, point1)

        path2 = Paths.line(point1, point2).linear(point1, point2)

        telemetry.addLine("Its go time son")
        telemetry.update()

        waitForStart()

        if (opModeIsActive()) {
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
