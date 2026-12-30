package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.codersToolbox.CodersToolbox;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@TeleOp(group = "Opmode")
public class MainTeleOp extends OpMode {
	
	private final ElapsedTime runtime = new ElapsedTime();
	private ElapsedTime deltaTime = new ElapsedTime();
	private GoBildaPinpointDriver pinpoint;
	private HashMap<String, Double> pinpointData;
	
	private List<LynxModule> allHubs;
	
	private HuskyLens intakeCam;
	
	private ArrayList<Double> nectarRPMdata;
	private ArrayList<Double> pollenRPMdata;
	
	
	private Follower follower;
	
	
	// Driving variables
	double driveVar;
	double strafe;
	double turn;
	
	double pointTurnX;
	double pointTurnY;
	final double pointTurnkP = 1.2; // TODO: Tune kP for pointTurn
	
	// Other variables
	
	Keybinds kyptensKeybinds = new Keybinds();
	Keybinds laurensKeybinds = new Keybinds();
	// TODO: Get Kypten's preferred button layout
	boolean useKyptensKeys = false;
	
	double stepSize = 64;
	double pollenShooterVelocity = 3157;
	double nectarShooterVelocity;
	double intakePwr;
	static final double STOPPER_OPEN = 0.0;
	static final double STOPPER_CLOSED = 1.0;
	static final double PUSHER_IN = 0.0;// Is it in?
	static final double PUSHER_OUT = 1.0;// Is it out?
	boolean pusher_out = false;
	
	boolean isFieldCentric = true;
	boolean isRedTeam = false;
	boolean pointTurn = true;
	
	// --- Motors / Servos / Sensors ---
	DcMotorEx intake;
	DcMotorEx pollenShooter;
	DcMotorEx nectarShooter;
	
	Servo pollen_stoper;
	Servo flower_pusher;
	
	CRServo sorter;
	
	PIDFCoefficients pollenPID;
	PIDFCoefficients nectarPID;
	
	// Camera
	Limelight3A camq;
	
	// Dashboard
	FtcDashboard dash = FtcDashboard.getInstance();
	
	// Roadrunner Actions list queue
	List<Action> runningActions = new ArrayList<>();
	
	@Override
	public void init() {
		/*=======================================INITIALIZATION
		=======================================*/
		pollenRPMdata = new ArrayList<Double>();
		nectarRPMdata = new ArrayList<Double>();
		// Drive
		//MecanumDrive drive = new MecanumDrive(hardwareMap, beginPose);
		
		// --- Motors / Servos / Sensors ---
		intake = hardwareMap.get(DcMotorEx.class, "intake");
		pollenShooter = hardwareMap.get(DcMotorEx.class, "pollenFlywheel");
		nectarShooter = hardwareMap.get(DcMotorEx.class, "nectarFlywheel");
		
		pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
		pinpointData = new HashMap<String, Double>();
		pinpointData.put("Last Heading", 0.0);
		pinpointData.put("Unchanged loops", 0.0);
		pinpointData.put("Max Unchanged loops", 0.0);
		pinpointData.put("X", 0.0);
		pinpointData.put("Y", 0.0);
		
		pollen_stoper = hardwareMap.get(Servo.class, "stopper");// Need to add
		// to config
		pollen_stoper.setPosition(0.0); // Should already be there, but we
		// need to check if 0 is blocking or not
		
		//flower_pusher = hardwareMap.get(Servo.class, "pusher");
		//flower_pusher.setPosition(PUSHER_IN);
		
		sorter = hardwareMap.get(CRServo.class, "spin");
		intake.setDirection(DcMotorSimple.Direction.REVERSE);
		
		
		nectarShooter.setDirection(DcMotorSimple.Direction.REVERSE);
		
		pollenPID =
			pollenShooter.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
		nectarPID =
			nectarShooter.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
		
		// Camera
		//Limelight3A camq = hardwareMap.get(Limelight3A.class, "limelight");
		intakeCam = hardwareMap.get(HuskyLens.class, "huskyLens");
		if (!intakeCam.knock()) {
			telemetry.addLine("Intake camera (huskyLens) not responding");
		}
		
		// --- Variables ---
		
		pollenShooterVelocity = 3000.0 * (28 / 60.0);
		nectarShooterVelocity = 0.0;
		intakePwr = 0.0;
		
		allHubs = hardwareMap.getAll(LynxModule.class);
		
		for (LynxModule module : allHubs) {
			module.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
		}
		
		follower = Constants.create(hardwareMap);
		
		//camq.pipelineSwitch(0);
		//camq.start();
		
		
		// --- Other Objects ---
		
		// Gamepads
		gamepad1.setLedColor(255.0, 0.0, 0.0, Gamepad.LED_DURATION_CONTINUOUS);
		gamepad2.setLedColor(0.0, 0.0, 255.0, Gamepad.LED_DURATION_CONTINUOUS);
		
		
		// Prism Led
    /*GoBildaPrismDriver prism = hardwareMap.get(GoBildaPrismDriver.class,
    "prism");
    prism.enableDefaultBootArtboard(false);
    final PrismAnimations.Solid OFF = new PrismAnimations.Solid();
    OFF.setPrimaryColor(0, 0, 0);
    OFF.setBrightness(0);
    final PrismAnimations.Solid ON = new PrismAnimations.Solid();
    ON.setPrimaryColor(100, 255, 100);
    ON.setBrightness(100);
    prism.clearAllAnimations();
    prism.insertAndUpdateAnimation(GoBildaPrismDriver.LayerHeight.LAYER_0,
    OFF);*/
		
		
		// Command building
    /*Command test = Command.build()
            .setExecute(() -> telemetry.addLine("Executing..."))
            .setDone(() -> gamepad1.aWasPressed())
            .setEnd(endCondition -> telemetry.addLine("Done!"));

    // Commands class (specifically instant())
    Command infinite = Commands.infinite(() -> telemetry.addLine
    ("Wheeeeeeeeeeeeeeeeeeeee..."));
    Command instantTest = Commands.instant(() -> telemetry.addLine("Instant!"));


    Scheduler.schedule(sequential(
        test,
        instantTest
    ));*/
		
		telemetry.update();
	}
	
	
	@Override
	public void start() {
		if (RobotPose.updated) {
			follower.setPose(RobotPose.lastRobotPose);
			RobotPose.updated = false;
		} else {
			follower.setPose(new Pose(132.5, 32, 0));
		}
		follower.update();
		runtime.reset();
	}
	
	
	/*===================================WHILE OPMODE IS
	RUNNING==================================*/
	@Override
	public void loop() {
		// --- INPUT ---
		/* Input is where we bulk read all of our sensors and gamepads
		 * DO NOT put any hardware writes or calculations here, for my sanity,
		 *  and the robot's cycle time
		 */
		for (LynxModule module : allHubs) {
			module.clearBulkCache();
		}
		
		deltaTime.reset();
		
		// Config for gamepad1
		if (gamepad2.bWasPressed()) {
			isRedTeam = true;
		}
		if (gamepad2.xWasPressed()) {
			isRedTeam = false;
		}
		if (gamepad2.leftStickButtonWasPressed()) {
			useKyptensKeys = !useKyptensKeys;
		}
		telemetry.addData("Team (change with gamepad2:x/b): ", (isRedTeam)?
			"Red" : "Blue");
		telemetry.addLine((isFieldCentric)? "Field centric" : "Robot centric");
		telemetry.addLine((useKyptensKeys)? "Kyptens's button layout" :
			"Lauren's button Layout");
		
		
		
		pollenPID = new PIDFCoefficients(DriveConstants.pollen_kP,
			DriveConstants.pollen_kI, DriveConstants.pollen_kD,
			DriveConstants.pollen_kF);
		nectarPID = new PIDFCoefficients(DriveConstants.nectar_kP,
			DriveConstants.nectar_kI, DriveConstants.nectar_kD,
			DriveConstants.nectar_kF);
		
		
		if (pinpointData.get("Last Heading") + 0.01 > pinpoint.getHeading(AngleUnit.DEGREES) && pinpointData.get("Last Heading") - 0.01 < pinpoint.getHeading(AngleUnit.DEGREES)) {
			pinpointData.put("Unchanged loops", pinpointData.get("Unchanged " +
				"loops") + 1);
		} else {
			pinpointData.put("Unchanged loops", 0.0);
		}
		if (pinpointData.get("Unchanged loops") > pinpointData.get("Max " +
			"Unchanged loops")) {
			pinpointData.put("Max Unchanged loops", pinpointData.get(
				"Unchanged loops"));
		}
		pinpointData.put("X", pinpoint.getPosX(DistanceUnit.INCH));
		pinpointData.put("Y", pinpoint.getPosY(DistanceUnit.INCH));
		pinpointData.put("Last Heading",
			pinpoint.getHeading(AngleUnit.RADIANS) * 180 / Math.PI);
		
		telemetry.addLine("Pinpoint");
		telemetry.addData("  Status", pinpoint.getDeviceStatus().name());
		telemetry.addData("  Frequency", pinpoint.getFrequency());
		pinpointData.forEach((key, value)->{
			telemetry.addData("  " + key, value);
		});
		
		
		PIDFCoefficients pollenCoff =
			pollenShooter.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
		PIDFCoefficients nectarCoff =
			nectarShooter.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
		
		if (!pollenPID.equals(pollenCoff)) {
			pollenShooter.setVelocityPIDFCoefficients(pollenPID.p, pollenPID.i
				, pollenPID.d, pollenPID.f);
		}
		
		if (!nectarPID.equals(nectarCoff)) {
			nectarShooter.setVelocityPIDFCoefficients(nectarPID.p, nectarPID.i
				, nectarPID.d, nectarPID.f);
		}
		
		
		if ((useKyptensKeys)?
			kyptensKeybinds.keyPressed(Keybinds.Action.INTAKE_FIRE, gamepad1) :
			laurensKeybinds.keyPressed(Keybinds.Action.INTAKE_FIRE, gamepad1)
		) { // INTAKE_FIRE
			intake.setPower(gamepad1.right_trigger);
			sorter.setPower(1.0);
			pollen_stoper.setPosition(STOPPER_OPEN);// Open
		} else if ((useKyptensKeys)?
				kyptensKeybinds.keyPressed(Keybinds.Action.INTAKE_ABORT,
					gamepad1) :
				laurensKeybinds.keyPressed(Keybinds.Action.INTAKE_ABORT,
					gamepad1)
		) { // INTAKE_ABORT
			intake.setPower(-1.0);
			sorter.setPower(-1.0);
			pollen_stoper.setPosition(STOPPER_CLOSED);// Blocking
		} else if ((useKyptensKeys)?
			kyptensKeybinds.keyPressed(Keybinds.Action.INTAKE_PULL, gamepad1) :
			laurensKeybinds.keyPressed(Keybinds.Action.INTAKE_PULL, gamepad1)
		) { // INTAKE_PULL
			intake.setPower(1.0);
			sorter.setPower(1.0);
			pollen_stoper.setPosition(STOPPER_CLOSED);// Blocking
		} else { // STOP_INTAKE
			if (intake.getPower() != 0.0 || sorter.getPower() != 0.0) {
				intake.setPower(0.0);
				sorter.setPower(0.0);
			}
		}
		
		
		if ((useKyptensKeys)?
			kyptensKeybinds.keyPressed(Keybinds.Action.GOAL_POINT, gamepad1) :
			laurensKeybinds.keyPressed(Keybinds.Action.GOAL_POINT, gamepad1)
		) {
			// Blue cells: (84,59) && (84,84)
			// Red cells: (58,59) && (58,84)
			Pose goalPose = new Pose((isRedTeam)? 56 : 84,
				(follower.pose().y() <= 72)? 64 : 78);
			
			Pose currentPose = follower.pose();
			
			double angle = Math.PI + Math.atan2(goalPose.y() - currentPose.y()
				, goalPose.x() - currentPose.x());
			
			follower.hold(follower.pose().withHeading(angle));
		}
    /*if (gamepad1.b) {
      follower.hold(follower.pose().withHeading((follower.pose().y() <= 72)?
      Math.toRadians(240) : Math.toRadians(120)));
    }
    if (gamepad1.x) {
      follower.hold(follower.pose().withHeading((follower.pose().y() <= 72)?
      Math.toRadians(300) : Math.toRadians(60)));
    }*/
		
		if ((useKyptensKeys)?
			kyptensKeybinds.keyClicked(Keybinds.Action.FLOWER_PUSH, gamepad1) :
			laurensKeybinds.keyClicked(Keybinds.Action.FLOWER_PUSH, gamepad1)
		) {
			if (!pusher_out) {// If the pusher is in, put it out
				//flower_pusher.setPosition(PUSHER_OUT);
			} else {// If the pusher is out, bring it in
				//flower_pusher.setPosition(PUSHER_IN);
			}
		}

    /*if (gamepad1.aWasPressed()) {
      pinpoint.resetPosAndIMU();
    }
    if (gamepad1.bWasPressed()) {
      pinpoint.recalibrateIMU();
    }*/
		
		// NOTE: Best launcher velocity is ~3000 RPM
		if ((useKyptensKeys)?
			kyptensKeybinds.keyClicked(Keybinds.Action.FLYWHEEL_TARGET_UP, gamepad1) :
			laurensKeybinds.keyClicked(Keybinds.Action.FLYWHEEL_TARGET_UP, gamepad1)
		) {
			pollenShooterVelocity += stepSize;
		}
		if ((useKyptensKeys)?
			kyptensKeybinds.keyClicked(Keybinds.Action.FLYWHEEL_TARGET_DOWN, gamepad1) :
			laurensKeybinds.keyClicked(Keybinds.Action.FLYWHEEL_TARGET_DOWN, gamepad1)
		) {
			pollenShooterVelocity -= stepSize;
		}

    if ((useKyptensKeys)?
		kyptensKeybinds.keyClicked(Keybinds.Action.SWITCH_MOVEMENT_ORIGIN, gamepad1) :
		laurensKeybinds.keyClicked(Keybinds.Action.SWITCH_MOVEMENT_ORIGIN, gamepad1)
	) {
      follower.localizer.reset();
      isFieldCentric = !isFieldCentric;
    }

    /*pollenShooterVelocity =
            Math.max(
                    Math.min(
                        pollenShooterVelocity + ((gamepad1.dpadUpWasPressed()
                        )? stepSize : 0) - ((gamepad1.dpadDownWasPressed())?
                        stepSize : 0),
                        2800.0),
                    0.0);*/
		if (gamepad1.dpadRightWasPressed()) {
			stepSize *= 2;
		} else if (gamepad1.dpadLeftWasPressed()) {
			stepSize /= 2;
		}
		// NOTE: Best launcher velocity is ~3500-3600 RPM
    /*nectarShooterVelocity =
            Math.max(
                Math.min(
                    nectarShooterVelocity + ((gamepad1.dpadRightWasPressed())
                    ? 50 : 0) - ((gamepad1.dpadLeftWasPressed())? 50 : 0),
                    2800.0),
                0.0);
*/
		intakePwr = gamepad1.right_trigger - gamepad1.left_trigger;
		
		TelemetryPacket packet = new TelemetryPacket();
		driveVar = -gamepad1.left_stick_y;
		strafe = -gamepad1.left_stick_x;
		
		pointTurnX = gamepad1.right_stick_x;
		pointTurnY = gamepad1.right_stick_y;
		
		if (pointTurn) {
			double angle = Math.atan2(pointTurnY, pointTurnX) + ((isRedTeam)? Math.PI : 0.0);
			double dist =
				Math.abs(Math.sqrt(Math.pow(pointTurnX, 2) + Math.pow(pointTurnY, 2)));
			double error = (dist > 0.2)? (angle - follower.pose().heading()) :
				follower.pose().heading();
			error = AngleUnit.normalizeRadians(error);
			turn = Range.clip(error * pointTurnkP, -1.0, 1.0);
		} else {
			turn = -gamepad1.right_stick_x;
		}
		
		
		follower.update();
		Scheduler.execute();
		
		
		// --- CALCULATIONS ---
		/* Calculations is where we do all the math and logic.
		 * ONLY USE VARIABLES AND LOGIC HERE
		 */
		
		
		DrivePowers powers = ManualDrive.fieldCentric(-driveVar, -strafe, turn,
			follower.pose().heading());
		
		// --- OUTPUT ---
		/* Output is where we set all the motor powers and write to telemetry
		 * DO NOT get any input here, only use the variables from calculations.
		 */
		
		if (isFieldCentric) {
			ManualDrive.driveOrHold(follower, powers);
		} else {
			ManualDrive.driveOrHold(follower, driveVar, strafe, turn);
		}
		
		pollenShooter.setVelocity(pollenShooterVelocity);
		nectarShooter.setVelocity(nectarShooterVelocity);
		//    intake.setVelocity(2800 * intakePwr);
		
		
		// Debug stuff (please ignore)
    /*if ((DriveConstants.p != shooter.getPID().p) || (DriveConstants.i !=
    shooter.getPID().i) || (DriveConstants.d != shooter.getPID().d)) {
      shooter.resetPID(DriveConstants.p,DriveConstants.i,DriveConstants.d);
    }*/
		String drivetrainLog = follower.debug().drivetrain().toString();
		String algorithmLog = follower.debug().algorithm().toString();
		String localizerLog = follower.debug().localizer().toString();
		String followStateLog = follower.debug().followState().toString();
		// Pedro Log
		//telemetry.addLine("DriveTrain\n"+drivetrainLog+"\n");
		//telemetry.addLine("Algorithm\n"+algorithmLog+"\n");
		//telemetry.addLine("Localizer\n"+localizerLog+"\n");
		//telemetry.addLine("Follow State\n"+followStateLog+"\n");
		
		if (pollenRPMdata.isEmpty()) {
			pollenRPMdata.add(0.0);
		}
		if (nectarRPMdata.isEmpty()) {
			nectarRPMdata.add(0.0);
		}
		packet.put("Pollen set RPM", pollenShooterVelocity * (60.0 / 28));
		packet.put("Nectar set RPM", nectarShooterVelocity * (60.0 / 28));
		packet.put("Pollen filtered RPM",
			CodersToolbox.filterData(deltaTime.time(),
				pollenShooter.getVelocity() * (60.0 / 28)));
		packet.put("Pollen current RPM",
			pollenShooter.getVelocity() * (60.0 / 28));
		packet.put("Nectar current RPM",
			nectarShooter.getVelocity() * (60.0 / 28));
		packet.put("Pollen PIDF",
			pollenShooter.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER));
		packet.put("Nectar PIDF",
			nectarShooter.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER));
		packet.put("Step size", stepSize);
		packet.put("Step size RPM", stepSize * (60.0 / 28));
		telemetry.addLine("Flywheel Speeds:");
		telemetry.addData("  Step size", stepSize);
		telemetry.addData("  Step size RPM", stepSize * (60.0 / 28));
		telemetry.addData("  Pollen set RPM",
			pollenShooterVelocity * (60.0 / 28));
		telemetry.addData("  Pollen current RPM",
			pollenShooter.getVelocity() * (60.0 / 28));
		telemetry.addLine("  Pollen PID: P:" + pollenCoff.p + " I:" + pollenCoff.i + " D:" + pollenCoff.d + " F:" + pollenCoff.f);
		telemetry.addData("  Nectar RPM", nectarShooterVelocity * (60.0 / 28));
		telemetry.addData("  Nectar current RPM",
			nectarShooter.getVelocity() * (60.0 / 28));
		telemetry.addLine("  Nectar PID: P:" + nectarCoff.p + " I:" + nectarCoff.i + " D:" + nectarCoff.d + " F:" + nectarCoff.f);
		telemetry.addLine("Position:");
		telemetry.addData("  X",
			CodersToolbox.round(follower.localizer.pose().x(), 3));
		telemetry.addData("  Y",
			CodersToolbox.round(follower.localizer.pose().y(), 3));
		telemetry.addData("  Heading",
			CodersToolbox.round(follower.localizer.pose().heading(), 3));
		telemetry.addData("Drift checker: ", gamepad1.right_stick_x);
		telemetry.update();
		
		
		dash.sendTelemetryPacket(packet);
		
		if (pollenRPMdata.size() > 10) {
			pollenRPMdata.remove(0);
		}
		if (nectarRPMdata.size() > 10) {
			nectarRPMdata.remove(0);
		}
	}
	
	
}
