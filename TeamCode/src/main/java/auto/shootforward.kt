package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorSimple

@Autonomous(name = "shootthengoforward")
class shootforward_auto : LinearOpMode() {

    private fun sleepWithWrite(durationMs: Long, flywheel: flywheel, flywheel2: flywheel, intake: Intake, gate: Gate) {
        val startTime = runtime
        while (opModeIsActive() && (runtime - startTime < durationMs / 1000.0)) {
            flywheel.write()
            flywheel2.write()
            intake.write()
            gate.write()
            sleep(50)
        }
    }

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

            // --- 15 SECOND DELAY ---
            flywheel.targetRpm = 0.0
            flywheel2.targetRpm = 0.0
            intake.power = 0.0
            gate.goHome()
            sleepWithWrite(15000, flywheel, flywheel2, intake, gate)

            // --- 1. SPIN UP FLYWHEELS (3 seconds) ---
            gate.goHome()
            flywheel.targetRpm = 4500.0
            flywheel2.targetRpm = 4500.0
            intake.power = 0.0

            sleepWithWrite(3000, flywheel, flywheel2, intake, gate)

            gate.goTarget()
            flywheel.targetRpm = 4500.0
            flywheel2.targetRpm = 4500.0
            intake.power = 1.0

            sleepWithWrite(2000, flywheel, flywheel2, intake, gate)

            // Stop mechanisms after shooting
            intake.power = 0.0
            flywheel.targetRpm = 0.0
            flywheel2.targetRpm = 0.0
            gate.goHome()
            intake.write()
            flywheel.write()
            flywheel2.write()
            gate.write()

            frontLeft.effort = 0.3
            frontRight.effort = 0.3
            backLeft.effort = 0.3
            backRight.effort = 0.3

            frontLeft.write()
            frontRight.write()
            backLeft.write()
            backRight.write()

            sleep(600)



            // --- 5. STOP ROBOT ---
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
