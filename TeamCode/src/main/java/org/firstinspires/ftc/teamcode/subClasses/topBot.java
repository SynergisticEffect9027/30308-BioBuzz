package org.firstinspires.ftc.teamcode.subClasses;

import static com.pedropathing.ivy.commands.Commands.*;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.behaviors.BlockedBehavior;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

import static com.pedropathing.ivy.groups.Groups.loop;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.repeat;
import static com.pedropathing.ivy.groups.Groups.sequential;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

import java.util.Queue;

public class topBot {

    private ElapsedTime time = new ElapsedTime();
    public DcMotorEx  intakeMotor;
    public DcMotorEx  passMotor;
    public DcMotorEx lancherMotor;
    public CRServo intakeServo;

    private Telemetry telemetry;
    public void init(HardwareMap hwMap, Telemetry telemetry) {
        this.telemetry = telemetry;

        lancherMotor = hwMap.get(DcMotorEx.class, "launcher");
        intakeMotor = hwMap.get(DcMotorEx.class, "intake");
        intakeServo = hwMap.get(CRServo.class, "passServo");
        passMotor = hwMap.get(DcMotorEx.class, "pass");

        lancherMotor.setDirection(DcMotorEx.Direction.FORWARD);
        intakeMotor.setDirection(DcMotorEx.Direction.REVERSE);
        intakeServo.setDirection(DcMotor.Direction.FORWARD);
        passMotor.setDirection(DcMotorEx.Direction.FORWARD);

        lancherMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        PIDFCoefficients flywheel = new PIDFCoefficients(37 , 0 , 0 ,24);
        lancherMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, flywheel);
    }

    public void display(){
        telemetry.addData("intake current draw", intakeMotor.getCurrent(CurrentUnit.AMPS));
        telemetry.addData("pass current draw", passMotor.getCurrent(CurrentUnit.AMPS));
        telemetry.addData("shooter current draw", lancherMotor.getCurrent(CurrentUnit.AMPS));
        telemetry.addData("shooter velocity", lancherMotor.getVelocity());
    }
    public void startLaunch(){
        double targetRPM = 2200; //shooter
        double ticksPerRev = 28;
        double launch = targetRPM * ticksPerRev / 60;
        lancherMotor.setVelocity(launch);
    }
    public void startLaunch(double x){
        lancherMotor.setPower(x);
    }
    public void stopLaunch(){
        lancherMotor.setVelocity(0.0);
    }
    public void startIntake(){
        intakeMotor.setPower(.75);
    }
    public void Intake(double x){
        intakeMotor.setPower(x);
        passMotor.setPower(x);
    }
    public void stopIntake(){
        intakeMotor.setPower(0);
    }
    
    public void startIntakeR(){
        intakeMotor.setPower(-.5);
    }
    public void startShooterR(){
        lancherMotor.setPower(-.5);
//        intakeServo.setPower(-1);
    }
    public void startPass(){
        passMotor.setPower(.7);
    }
    public void startPass(double x){
        passMotor.setPower(x);
    }
    public void startPassR(){
        passMotor.setPower(-.4);
    }
    public void stopPass(){
        passMotor.setPower(0);
    }
    public Command launch = Command.build()
            .setStart(() ->{
        // untested
         lancherMotor.setVelocity(1000);
    }
    );
    public void startServo() {intakeServo.setPower(1);}
    public void stopServo() {intakeServo.setPower(0);}
    public double getVe(){
        return lancherMotor.getVelocity();
    }
    public Command pass(double x){
       return Command.build()
               .setStart(() -> {
                  passMotor.setPower(x);
                  intakeServo.setPower(1);
               })
               .setDone(() -> true);
    }
    public Command pass(String x){
        return Command.build()
                .setStart(() -> {
                    passMotor.setPower(0);
                    intakeServo.setPower(0);
                })
                .setDone(() -> true);
    }
    public Command shooter(double x){
        return Command.build()
                .setStart(() -> {
                    lancherMotor.setVelocity(x);
                })
                .setDone(() -> true); //could we make it return true once at velocity?
    }
    public Command loop(double velocity){
        return sequential(
                waitUntil(()-> lancherMotor.getVelocity() > velocity *.9),
                pass(.4), //gives power to passMotor once velocity is high enough
                waitUntil(()-> lancherMotor.getVelocity() < velocity * .85),
                pass("s") //removes power from passMotor once velocity is low enough
        );
    }
    public static double velocityCalc(int rpm){
        double ticksPerRev = 28;
        return rpm * ticksPerRev / 60;
    }
    public Command test(int velocity, int amount){
        return sequential(
                shooter(topBot.velocityCalc(velocity)),
                repeat(loop(topBot.velocityCalc(velocity)), amount),
                shooter(0)
        );
    }
    public void reset(){
        stopPass();
        stopLaunch();
        stopIntake();
        stopServo();
    }
}
