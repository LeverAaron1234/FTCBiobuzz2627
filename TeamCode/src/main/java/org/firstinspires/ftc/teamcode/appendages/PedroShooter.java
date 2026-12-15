package org.firstinspires.ftc.teamcode.appendages;

import com.qualcomm.robotcore.hardware.DcMotorEx;

public class PedroShooter {

    DcMotorEx flywheel;
    double velocity;

    /**
     * Creates a new PedroShooter
     * @param flywheelMotor The motor to use
     */
    public PedroShooter(DcMotorEx flywheelMotor) {
        flywheel = flywheelMotor;
        velocity = 0;
    }

    /**
     * Sets the velocity
     * @param rpm The new velocity
     * @return itself, for chaining purposes
     */
    public PedroShooter setVelocity(double rpm) {
        flywheel.setVelocity(rpm * (28.0 / 60.0));
        velocity = rpm;
        return this;
    }

    /**
     * Get the current velocity of the robot
     * @return The current velocity, in RPM
     */
    public double getCurrentVelocity() {
        return flywheel.getVelocity() * (60.0 / 28.0);
    }

    /**
     * Gets the most recent set velocity
     * @return The set velocity, in RPM
     */
    public double getSetVelocity() {
        return velocity;
    }

}
