package org.firstinspires.ftc.teamcode;

import android.graphics.Color;

import androidx.annotation.ColorInt;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Prism.GoBildaPrismDriver;

import java.util.ArrayList;
import java.util.List;

@TeleOp(group="Linear Opmode")
public class ColorSensorForIntoTheDeepRobotYAY extends LinearOpMode {

    private final ElapsedTime runtime = new ElapsedTime();

    @Override
    public void runOpMode() {

        /*=======================================INITIALIZATION=======================================*/

        // --- Motors / Servos / Sensors ---
        RevColorSensorV3 sensor = hardwareMap.<RevColorSensorV3>get(RevColorSensorV3.class, "colorSensor");

        // Dashboard
        FtcDashboard dash = FtcDashboard.getInstance();

        telemetry.update();

        /*=======================================WAIT FOR START=======================================*/

        waitForStart();

        runtime.reset();

        /*===================================WHILE OPMODE IS RUNNING==================================*/
        while (opModeIsActive()) {
            TelemetryPacket packet = new TelemetryPacket();

            @ColorInt
            int color = sensor.argb();

            int red = Color.red(color);
            int green = Color.green(color);
            int blue = Color.blue(color);
            int alpha = Color.alpha(color);

            telemetry.addData("Red", red);
            telemetry.addData("Green", green);
            telemetry.addData("Blue", blue);
            telemetry.addData("Alpha", alpha);

            dash.sendTelemetryPacket(packet);
            telemetry.update();
        }

    }
}
