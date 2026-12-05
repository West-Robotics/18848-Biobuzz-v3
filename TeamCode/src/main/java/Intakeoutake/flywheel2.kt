package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.DcMotorSimple
import com.qualcomm.robotcore.hardware.HardwareMap
import com.qualcomm.robotcore.util.ElapsedTime

class Flywheel2(hardwareMap: HardwareMap) {

    private val motor: DcMotorEx = hardwareMap.get(DcMotorEx::class.java, "flywheel2")
    private val timer = ElapsedTime()

    var ticksPerRev: Double = 28.0
    var maxRpm: Double = 6000.0

    /** Target RPM for velocity-controlled flywheel */
    var targetRpm: Double = 0.0

    // Only P and F are needed now!
    var kP: Double = 0.0003

    private var lastTime = timer.seconds()

    var direction: DcMotorSimple.Direction
        get() = motor.direction
        set(value) {
            motor.direction = value
        }

    var power: Double
        get() = if (targetRpm == 0.0) 0.0 else targetRpm / maxRpm
        set(value) {
            targetRpm = (value.coerceIn(0.0, 1.0)) * maxRpm
        }

    init {
        motor.direction = DcMotorSimple.Direction.FORWARD
        motor.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.FLOAT
        motor.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
    }

    val currentRpm: Double
        get() = (motor.velocity * 60.0) / ticksPerRev

    val rawVelocity: Double
        get() = motor.velocity

    val currentPosition: Int
        get() = motor.currentPosition

    fun write() {
        val clampedTargetRpm = targetRpm.coerceIn(0.0, maxRpm)

        val now = timer.seconds()
        lastTime = now

        if (clampedTargetRpm > 0.0) {
            val feedForward = clampedTargetRpm / maxRpm
            val measuredRpm = currentRpm
            val error = clampedTargetRpm - measuredRpm

            val pidOutput = kP * error
            var totalPower = feedForward + pidOutput

            if (error > 1000.0 && measuredRpm < clampedTargetRpm * 0.8) {
                totalPower = 1.0
            }

            motor.power = totalPower.coerceIn(0.0, 1.0)
        } else {
            motor.power = 0.0
        }
    }
}