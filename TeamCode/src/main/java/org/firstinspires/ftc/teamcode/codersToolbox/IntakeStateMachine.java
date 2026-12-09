package org.firstinspires.ftc.teamcode.codersToolbox;

import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import java.util.Arrays;
import java.util.Comparator;

public class IntakeStateMachine {
    private Servo sorter;
    private DcMotorEx intake;
    private HuskyLens camera;
    private State currentState;
    private HuskyLens.Block[] blocks;

    private boolean redTeam;

    public enum State {
        ABORT,
        PAUSING,
        INTAKE,
        FIRE
    }

    public IntakeStateMachine() {
        sorter = null;
        intake = null;
        camera = null;
        currentState = State.PAUSING;
        redTeam = true;
    }

    public IntakeStateMachine(Servo sortSvo, DcMotorEx intakeMtr, HuskyLens intakeCam, boolean isRedTeam) {
        sorter = sortSvo;
        intake = intakeMtr;
        camera = intakeCam;
        redTeam = isRedTeam;
    }

    public void update(boolean intakeHeld, boolean fireHeld) {

        blocks = camera.blocks();
        Arrays.sort(blocks, Comparator.comparingInt(block -> block.y));

        if (!currentState.equals(State.ABORT)) {
            currentState = (fireHeld)? State.FIRE : (intakeHeld)? State.INTAKE : State.PAUSING;
        }

        switch (currentState) {
            case ABORT:
                // Reverse intake. Reason: Either too many balls or opposite alliance nectar in intake
                intake.setPower(-1);
                sorter.setPosition(0.5);
                if (blocks.length <= 4 && Arrays.stream(blocks).noneMatch(block -> block.id == ((redTeam)? 1 : 2))) {
                    currentState = State.PAUSING;
                }

                break;
            case INTAKE:
                // Intake balls, but stop before firing
                if (blocks.length > 4 || Arrays.stream(blocks).anyMatch(block -> block.id == ((redTeam)? 1 : 2))) {
                    currentState = State.ABORT;
                }
                if (blocks.length > 0) {
                    HuskyLens.Block firstBlock = Arrays.stream(blocks).min(Comparator.comparingInt(block -> block.y)).get();
                    if (firstBlock.id == 0) {
                        // Pollen
                        sorter.setPosition(0);
                    } else {
                        // Nectar
                        sorter.setPosition(1);
                    }

                    if (firstBlock.top > 10) {
                        intake.setPower(1);
                    } else {
                        intake.setPower(0);
                    }
                }

                break;
            case FIRE:
                // Intake balls, and try to fire them
                if (blocks.length > 4 || Arrays.stream(blocks).anyMatch(block -> block.id == ((redTeam)? 1 : 2))) {
                    currentState = State.ABORT;
                }
                if (blocks.length > 0) {
                    // blocks is sorted by y pos (smaller y = smaller index)
                    
                }

                break;
            case PAUSING:
                intake.setPower(0);
                break;
        }
    }
}
