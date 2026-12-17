package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {

    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("fL");
        c.backRightName.set("fR");
        c.backLeftName.set("bL");
        c.frontRightName.set("bR");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.manualBrakeMode.set(true);
    });

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_SWINGARM_POD);
        c.xPodOffset.set(0.04379518858091099);
        c.yPodOffset.set(-7.53043527678242);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.19010650837990345);
                Controller secondaryTranslationalForward = Controller.proportional(0.07023927510691551);
                Controller primaryTranslationalLateral = Controller.proportional(0.16440218044931984);
                Controller secondaryTranslationalLateral = Controller.proportional(0.06074221276885675);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.009483950325045329));
                c.brake.set(Controller.proportionalFeedforward(0.00806135777628853));

                c.headingFeedback.set(Controller.proportional(4.331977422644261));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(-0.0090923222663208, 0.01952232975562986));

                c.linearBrakeCoefficients.set(Matrix.diag(0.06434742417056692, 0.11636736463857368));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0011771020336641324, 6.510390942721338E-4));

                c.maxAchievableForwardVelocity.set(82.99962192400262);
                c.maxAchievableStrafeVelocity.set(99.65132608195549);
                c.naturalForwardDeceleration.set(86.64154289491553);
                c.naturalStrafeDeceleration.set(41.00820554102886);

                c.maxPathSpeed.set(15.0);
            });

    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}