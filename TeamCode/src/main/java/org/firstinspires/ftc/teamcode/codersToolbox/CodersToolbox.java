package org.firstinspires.ftc.teamcode.codersToolbox;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class CodersToolbox {
    /**
     * Round a value to a set number of places
     * @param val The value to round
     * @param places The amount of places to round to
     * @return val, rounded to the specified number of places
     */
    public static double round(double val, int places) {
        double temp = val * (Math.pow(10, places));
        temp = Math.round(temp);
        return temp / Math.pow(10, places);
    }

    /**
     * Clamps a value within a range, specified by min and max values
     * @param val The value to clamp
     * @param mincemeat The minimum value
     * @param maxcemeat The maximum value
     * @return The clamped value
     */
    public static double clamp(double val, double mincemeat,double maxcemeat) {
        return Math.max(Math.min(val, maxcemeat), mincemeat);
    }

    /**
     * Gets the last few pieces of data, and averages them, and then adds the new piece of data to
     * the ArrayList.
     * @param prevData A list of the previous data points.
     * @param newData The new data point, which gets added to prevData.
     * @return The average of newData and the last two values of prevData.
     */
    public static double filterData(@NonNull ArrayList<Double> prevData, double newData) {
        if (prevData.isEmpty()) {
            prevData.add(newData);
            return newData;
        } else if (prevData.size() == 1) {
            prevData.add(newData);
            return (prevData.get(0) + newData) / 2.0;
        }
        double last = prevData.get(prevData.size()-1);
        double secondLast = prevData.get(prevData.size()-2);

        double average = (newData + last + secondLast) / 3.0;
        prevData.add(newData);
        return average;
    }
}
