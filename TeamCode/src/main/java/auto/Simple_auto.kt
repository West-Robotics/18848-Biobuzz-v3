package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorSimple

@Autonomous(name = "Simple Auto")
class Simple_auto : LinearOpMode() {

    override fun runOpMode() {
        val frontLeft = wwwrapper(hardwareMap, "fL", DcMotorSimple.Direction.REVERSE, DcMotor.ZeroPowerBehavior.BRAKE)
        val frontRight = wwwrapper(hardwareMap, "fR", DcMotorSimple.Direction.FORWARD, DcMotor.ZeroPowerBehavior.BRAKE)
        val backLeft = wwwrapper(hardwareMap, "bL", DcMotorSimple.Direction.REVERSE, DcMotor.ZeroPowerBehavior.BRAKE)
        val backRight = wwwrapper(hardwareMap, "bR", DcMotorSimple.Direction.FORWARD, DcMotor.ZeroPowerBehavior.BRAKE)

        // Initialize mechanisms
        val intake = Intake(hardwareMap)
        val flywheel = flywheel(hardwareMap)
        val flywheel2 = flywheel(hardwareMap)
        val gate = Gate(hardwareMap)

        waitForStart()

        if (opModeIsActive()) {

            frontLeft.effort = 0.3
            frontRight.effort = 0.3
            backLeft.effort = 0.3
            backRight.effort = 0.3

            frontLeft.write()
            frontRight.write()
            backLeft.write()
            backRight.write()

            sleep(1200)

            if (opModeIsActive()) {

                frontLeft.effort = -0.3
                frontRight.effort = 0.3
                backLeft.effort = 0.3
                backRight.effort = -0.3

                frontLeft.write()
                frontRight.write()
                backLeft.write()
                backRight.write()

                sleep(1500)

                frontLeft.effort = 0.3
                frontRight.effort = 0.3
                backLeft.effort = 0.3
                backRight.effort = 0.3

                frontLeft.write()
                frontRight.write()
                backLeft.write()
                backRight.write()

                sleep(2200)

                frontLeft.effort = -0.3
                frontRight.effort = 0.3
                backLeft.effort = 0.3
                backRight.effort = -0.3

                frontLeft.write()
                frontRight.write()
                backLeft.write()
                backRight.write()

                sleep(500)


                // --- 6. STOP ROBOT ---
                frontLeft.effort = 0.0
                frontRight.effort = 0.0
                backLeft.effort = 0.0
                backRight.effort = 0.0

                frontLeft.write()
                frontRight.write()
                backLeft.write()
                backRight.write()
            }
        }
    }
}
