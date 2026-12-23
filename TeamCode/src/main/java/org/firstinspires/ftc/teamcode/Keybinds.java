package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.Gamepad;

import java.util.HashMap;

public class Keybinds {
	public enum Action {
		GOAL_POINT,
		INTAKE_ABORT,
		INTAKE_PULL,
		INTAKE_FIRE,
		FLOWER_PUSH,
		SWITCH_MOVEMENT_ORIGIN,
		FLYWHEEL_TARGET_UP,
		FLYWHEEL_TARGET_DOWN,
	}
	
	public enum Button {
		A,
		B,
		X,
		Y,
		LEFT_TRIGGER,
		RIGHT_TRIGGER,
		LEFT_BUMPER,
		RIGHT_BUMPER,
		LEFT_STICK,
		RIGHT_STICK,
		DPAD_UP,
		DPAD_LEFT,
		DPAD_RIGHT,
		DPAD_DOWN
	}
	
	private HashMap<Action, Button> keybinds;
	
	public Keybinds() {
		// Default keybinds
		keybinds.put(Action.GOAL_POINT, Button.A);
		keybinds.put(Action.INTAKE_ABORT, Button.LEFT_BUMPER);
		keybinds.put(Action.INTAKE_PULL, Button.RIGHT_BUMPER);
		keybinds.put(Action.INTAKE_FIRE, Button.RIGHT_TRIGGER);
		keybinds.put(Action.FLOWER_PUSH, Button.Y);
		keybinds.put(Action.SWITCH_MOVEMENT_ORIGIN, Button.RIGHT_STICK);
		keybinds.put(Action.FLYWHEEL_TARGET_UP, Button.DPAD_UP);
		keybinds.put(Action.FLYWHEEL_TARGET_DOWN, Button.DPAD_DOWN);
	}
	
	public void rebind(Action key, Button bind) {
		keybinds.put(key, bind);
	}
	
	public boolean keyClicked(Action key, Gamepad gamepad) {
		Button val = keybinds.get(key);
		
		switch (val) {
			case A:
				return gamepad.aWasPressed();
			case B:
				return gamepad.bWasPressed();
			case X:
				return gamepad.xWasPressed();
			case Y:
				return gamepad.yWasPressed();
			case LEFT_TRIGGER:
				return gamepad.left_trigger >= 0.2;
			case RIGHT_TRIGGER:
				return gamepad.right_trigger >= 0.2;
			case LEFT_BUMPER:
				return gamepad.leftBumperWasPressed();
			case RIGHT_BUMPER:
				return gamepad.rightBumperWasPressed();
			case LEFT_STICK:
				return gamepad.leftStickButtonWasPressed();
			case RIGHT_STICK:
				return gamepad.rightStickButtonWasPressed();
			case DPAD_UP:
				return gamepad.dpadUpWasPressed();
			case DPAD_LEFT:
				return gamepad.dpadLeftWasPressed();
			case DPAD_RIGHT:
				return gamepad.dpadRightWasPressed();
			case DPAD_DOWN:
				return gamepad.dpadDownWasPressed();
			default:
				return false;
		}
	}
}
