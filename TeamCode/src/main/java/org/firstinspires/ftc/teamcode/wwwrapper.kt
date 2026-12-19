package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.DcMotorSimple.Direction
import com.qualcomm.robotcore.hardware.HardwareMap
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit

class wwwrapper(
    hardwareMap: HardwareMap,
    name: String,
    dir: Direction,
    zpb: ZeroPowerBehavior,
    currentThresh: Double = 8.0
) {
    val motor: DcMotorEx = hardwareMap.get(DcMotorEx::class.java, name)

    var effort = 0.0

    val isOverCurrent
        get() = motor.isOverCurrent

    val current
        get() = motor.getCurrent(CurrentUnit.AMPS)

    init {
        motor.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        motor.direction = dir
        motor.zeroPowerBehavior = zpb
        motor.setCurrentAlert(currentThresh, CurrentUnit.AMPS)
    }

    fun write() {
        motor.power = effort.coerceIn(-1.0, 1.0)
    }
}
