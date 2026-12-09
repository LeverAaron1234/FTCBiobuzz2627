package org.firstinspires.ftc.teamcode.codersToolbox;
import java.lang.Math.*;

public class PIDController {
    private double kp;
    private double ki;
    private double itime;
    private double kd_ratio;
    private double lastEairor;
    public PIDController() {
        kp = 0;
        ki = 0;
        itime = 0;
        kd_ratio = 0;
        lastEairor = 0;
    }

    public PIDController(double p, double i, double d) {
        this();

        if (p > 0)
            kp = p;
        if (i > 0)
            ki = i;
        if (d > 0)
            kd_ratio = d;
    }

    public double calculate33(double posh, double setPosh, double DDT) {
        final double eairor = setPosh - posh;
        final double ptime = eairor;
        itime += eairor * DDT;
        /*final*/ double dtime = 0;
        if (DDT > 0)
            dtime = (eairor - lastEairor) / DDT;
        final double shoutPut = (kp * ptime) + (ki * itime) + (kd_ratio * dtime);
        lastEairor = eairor;
        return shoutPut;
    }


}
