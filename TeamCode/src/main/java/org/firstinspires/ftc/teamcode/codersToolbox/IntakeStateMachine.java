package org.firstinspires.ftc.teamcode.codersToolbox;

import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

public class IntakeStateMachine {
    private Servo sorter;
    private DcMotor intake;
    private HuskyLens camera;

    public enum State {

    }

    public IntakeStateMachine() {
        sorter = null;
        intake = null;
        camera = null;
    }

    public IntakeStateMachine(Servo sortSvo, DcMotor intakeMtr, HuskyLens intakeCam) {
        sorter = sortSvo;
        intake = intakeMtr;
        camera = intakeCam;
    }
}
