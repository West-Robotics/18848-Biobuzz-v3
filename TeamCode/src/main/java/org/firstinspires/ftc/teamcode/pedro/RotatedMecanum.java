package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.drivetrain.Drivetrain;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.qualcomm.robotcore.hardware.HardwareMap;

import java.util.Map;

public class RotatedMecanum implements Drivetrain {
    private final Mecanum underlyingMecanum;

    public RotatedMecanum(HardwareMap hardwareMap, MecanumConfig config) {
        this.underlyingMecanum = new Mecanum(hardwareMap, config);
    }

    @Override
    public void drive(DrivePowers powers, boolean manual) {
        // Swap forward and strafe for 90-degree sideways drivetrain mounting:
        DrivePowers correctedPowers = new DrivePowers(powers.strafe(), powers.forward(), powers.turn());
        underlyingMecanum.drive(correctedPowers, manual);
    }

    @Override
    public double maxScaling(DrivePowers target, DrivePowers current) {
        DrivePowers correctedTarget = new DrivePowers(target.strafe(), target.forward(), target.turn());
        DrivePowers correctedCurrent = new DrivePowers(current.strafe(), current.forward(), current.turn());
        return underlyingMecanum.maxScaling(correctedTarget, correctedCurrent);
    }

    @Override
    public void stop() {
        underlyingMecanum.stop();
    }

    @Override
    public void stop(boolean manual) {
        underlyingMecanum.stop(manual);
    }

    @Override
    public Map<String, Object> debug() {
        return underlyingMecanum.debug();
    }

    @Override
    public double interpolateVelocity(double x, double y, double theta) {
        return underlyingMecanum.interpolateVelocity(x, y, theta);
    }
}
