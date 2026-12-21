package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@Config
public class DriveConstants {
	
	public static double pollen_kP = 30;
	public static double pollen_kI = 3;
	public static double pollen_kD = 4;
	public static double pollen_kF = 0;
	
	public static PIDFCoefficients getPollenPIDF () {
		return new PIDFCoefficients(pollen_kP, pollen_kI, pollen_kD,
			pollen_kF);
	}
	
	public static double nectar_kP = 10;
	public static double nectar_kI = 1;
	public static double nectar_kD = 65;
	public static double nectar_kF = 30;
	
	public static PIDFCoefficients getNectarPIDF () {
		return new PIDFCoefficients(nectar_kP, nectar_kI, nectar_kD,
			nectar_kF);
	}
	
	/// Outdated
	
	// PID constants for the flywheel / shooter
	public static double p = 200;
	public static double i = 5;
	public static double d = 20;
	public static double f = 0;
	
	public static PIDFCoefficients getPIDF () {
		return new PIDFCoefficients(p, i, d, f);
	}
	
	// PID constants for the turret
	
	// For the odometry tuning (uses angle differences in degrees)
	public static double spinP = 0.02;
	public static double spinI = 0.05;
	public static double spinD = 0.003;
	public static double spinFF = 0.04;
	// For the camera tuning (uses x/y positions on the camera)
	// Camera tuning isn't currently used, so values are really off.
	public static double camSpinP = 0.006;
	public static double camSpinI = 0.003;
	public static double camSpinD = 0.00001;
}