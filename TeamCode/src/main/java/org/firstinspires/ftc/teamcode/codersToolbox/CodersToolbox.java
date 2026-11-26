package org.firstinspires.ftc.teamcode.codersToolbox;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class CodersToolbox {
    public static double round(double val, double places) {
        double temp = val * (Math.pow(10, places));
        temp = Math.round(temp);
        return temp / Math.pow(10, places);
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
