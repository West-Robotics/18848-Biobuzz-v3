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

        val pollenRpm = 4500.0
        val nectarRpm = 6000.0
        var selectedFlywheelRpm = pollenRpm

        val pinpoint = hardwareMap.get(GoBildaPinpointDriver::class.java, "pinpoint")
        pinpoint.recalibrateIMU()
        pinpoint.resetPosAndIMU()

        var targetHeading = pinpoint.heading
        val kPHeading = 0.4

        telemetry.addLine("Mebbe its working idk")
        telemetry.update()

        waitForStart()
        pinpoint.resetPosAndIMU()
        targetHeading = pinpoint.heading

        while (opModeIsActive()) {

            pinpoint.update()

            if (gamepad1.circle) {
                pinpoint.resetPosAndIMU()
                targetHeading = pinpoint.heading
            }

            val heading = pinpoint.heading

            val stickY = -gamepad1.left_stick_y.toDouble()
            val stickX = gamepad1.left_stick_x.toDouble()
            val rawRx = gamepad1.right_stick_x.toDouble()

            // Gyro Heading Lock (correct feedback direction & gentle gain)
            var rx = rawRx
            if (abs(rawRx) > 0.05) {
                targetHeading = heading
            } else if (abs(stickX) > 0.05 || abs(stickY) > 0.05) {
                val headingError = AngleUnit.normalizeRadians(heading - targetHeading)
                rx = (headingError * kPHeading).coerceIn(-0.3, 0.3)
            }

            val rotX = stickX * cos(heading) + stickY * sin(heading)
            val rotY = -stickX * sin(heading) + stickY * cos(heading)

            val y = rotY * 0.8 * dir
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
            telemetry.addData("Flywheel RPM(JK ts lowk inaccurate now)", "%.0f".format(flywheel.targetRpm))
            telemetry.update()
        }
    }
}