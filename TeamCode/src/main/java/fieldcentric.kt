package org.firstinspires.ftc.teamcode

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorSimple
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

val GoBildaPinpointDriver.heading: Double
    get() = getHeading(AngleUnit.RADIANS)

@TeleOp(name = "Field Centric TeleOp")
class FieldCentric : LinearOpMode() {
//sdjofhlajksfshdfsaduiofhewfjklsadfhasdfj
    private val dir = 1.0

    override fun runOpMode() {
        val frontLeft = wwwrapper(hardwareMap, "fL", DcMotorSimple.Direction.REVERSE, DcMotor.ZeroPowerBehavior.BRAKE)
        val frontRight = wwwrapper(hardwareMap, "fR", DcMotorSimple.Direction.FORWARD, DcMotor.ZeroPowerBehavior.BRAKE)
        val backLeft = wwwrapper(hardwareMap, "bL", DcMotorSimple.Direction.REVERSE, DcMotor.ZeroPowerBehavior.BRAKE)
        val backRight = wwwrapper(hardwareMap, "bR", DcMotorSimple.Direction.FORWARD, DcMotor.ZeroPowerBehavior.BRAKE)

        val intake = Intake(hardwareMap)
        val flywheel = flywheel(hardwareMap)
        val gate = Gate(hardwareMap)
        val radius = Radius(hardwareMap)
        val indicator = Indicator(hardwareMap)
        val flywheel2 = Flywheel2(hardwareMap)

<<<<<<< HEAD
        val pollenRpm = 3900.0
        val nectarRpm = 6000.0
=======
        val pollenRpm = 4500.0
        val nectarRpm = 3500.0
>>>>>>> parent of 28db63a (jo)
        var selectedFlywheelRpm = pollenRpm

        val pinpoint = hardwareMap.get(GoBildaPinpointDriver::class.java, "pinpoint")
        pinpoint.resetPosAndIMU()

<<<<<<< HEAD
        telemetry.addLine("FieldCentric Initialized")
=======
        telemetry.addLine("Mebbe its working idk")
>>>>>>> parent of 28db63a (jo)
        telemetry.update()

        waitForStart()
        pinpoint.resetPosAndIMU()

        while (opModeIsActive()) {

            pinpoint.update()

            if (gamepad1.circle) {
                pinpoint.resetPosAndIMU()
            }

            val heading = pinpoint.heading

            val stickY = -gamepad1.left_stick_y.toDouble()
            val stickX = gamepad1.left_stick_x.toDouble()
            val rx = gamepad1.right_stick_x.toDouble()

            val rotX = stickX * cos(heading) + stickY * sin(heading)
            val rotY = -stickX * sin(heading) + stickY * cos(heading)

            val y = rotY * 1.1 * dir
            val x = rotX * dir

            val frontLeftPower = y + x + rx
            val backLeftPower = y - x + rx
            val frontRightPower = y + x - rx
            val backRightPower = y - x - rx

            val denominator = maxOf(
                abs(frontLeftPower), abs(backLeftPower),
                abs(frontRightPower), abs(backRightPower), 1.0
            )

            frontLeft.effort = frontLeftPower / denominator
            backLeft.effort = backLeftPower / denominator
            frontRight.effort = frontRightPower / denominator
            backRight.effort = backRightPower / denominator

            val outtakePower = if (gamepad1.cross) 1.0 else 0.0
            intake.power = gamepad1.right_trigger.toDouble() - outtakePower

            if (gamepad1.dpad_up) {
                radius.pollen()
                indicator.setPollenColor()
                selectedFlywheelRpm = pollenRpm
            } else if (gamepad1.dpad_down) {
                radius.nectar()
                indicator.setNectarColor()
                selectedFlywheelRpm = nectarRpm
            }

            if (gamepad1.right_bumper) {
                flywheel.targetRpm = selectedFlywheelRpm
                flywheel2.targetRpm = selectedFlywheelRpm
            } else {
                flywheel.targetRpm = 0.0
                flywheel2.targetRpm = 0.0
            }

            if (gamepad1.left_bumper) {
                gate.goTarget()
            } else {
                gate.goHome()
            }

            frontLeft.write()
            backLeft.write()
            frontRight.write()
            backRight.write()
            intake.write()
            flywheel.write()
            flywheel2.write()
            gate.write()
            radius.write()
            indicator.write()

            telemetry.addData("Selected Flywheel RPM", "%.0f".format(selectedFlywheelRpm))
            telemetry.addData("Flywheel Target RPM", "%.0f".format(flywheel.targetRpm))
            telemetry.update()
        }
    }
}