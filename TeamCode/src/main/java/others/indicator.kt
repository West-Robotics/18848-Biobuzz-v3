package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.hardware.HardwareMap
import com.qualcomm.robotcore.hardware.ServoImplEx

class Indicator(hardwareMap: HardwareMap) {
    private val servo: ServoImplEx = hardwareMap.get(ServoImplEx::class.java, "indicator")

    var pollenPosition = 0.388
    var nectarPosition = 0.722

    init {
        setPollenColor()
    }

    fun setPollenColor() {
        servo.position = pollenPosition
    }

    fun setNectarColor() {
        servo.position = nectarPosition
    }

    fun write() {
    }
}