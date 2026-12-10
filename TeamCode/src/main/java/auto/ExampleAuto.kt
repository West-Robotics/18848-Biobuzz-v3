package auto

import com.pedropathing.follower.Follower
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.OpMode
import org.firstinspires.ftc.teamcode.pedro.Constants

@Autonomous(name = "Example Auto", group = "Autonomous")
class ExampleAuto : OpMode() {

    private lateinit var follower: Follower

    override fun init() {
        follower = Constants.create(hardwareMap)
    }

    override fun start() {

    }

    override fun loop() {
        follower.update()
    }
}
