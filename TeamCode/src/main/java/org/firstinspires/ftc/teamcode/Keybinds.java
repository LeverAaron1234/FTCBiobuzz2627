package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.Gamepad;

import java.util.HashMap;

public class Keybinds {
	public enum Action {
		GOAL_POINT,
		INTAKE_ABORT,
		INTAKE_PULL,
		INTAKE_FIRE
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
	
	}
	
	public void rebind(Action key, Button bind) {
		keybinds.put(key, bind);
	}
	
	public boolean checkValue(Action key, Gamepad gamepad) {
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
		}
		return false;
	}
}
