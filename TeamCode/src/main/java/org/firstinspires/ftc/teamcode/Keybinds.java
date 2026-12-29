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
		keybinds = new HashMap<Action, Button>();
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
				return gamepad.left_trigger >= 0.2 && gamepad.leftTriggerWasPressed();
			case RIGHT_TRIGGER:
				return gamepad.right_trigger >= 0.2 && gamepad.rightTriggerWasPressed();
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
	
	public boolean keyPressed(Action key, Gamepad gamepad) {
		Button val = keybinds.get(key);
		
		switch (val) {
			case A:
				return gamepad.a;
			case B:
				return gamepad.b;
			case X:
				return gamepad.x;
			case Y:
				return gamepad.y;
			case LEFT_TRIGGER:
				return gamepad.left_trigger >= 0.2;
			case RIGHT_TRIGGER:
				return gamepad.right_trigger >= 0.2;
			case LEFT_BUMPER:
				return gamepad.left_bumper;
			case RIGHT_BUMPER:
				return gamepad.right_bumper;
			case LEFT_STICK:
				return gamepad.left_stick_button;
			case RIGHT_STICK:
				return gamepad.right_stick_button;
			case DPAD_UP:
				return gamepad.dpad_up;
			case DPAD_LEFT:
				return gamepad.dpad_left;
			case DPAD_RIGHT:
				return gamepad.dpad_right;
			case DPAD_DOWN:
				return gamepad.dpad_down;
			default:
				return false;
		}
	}
}
