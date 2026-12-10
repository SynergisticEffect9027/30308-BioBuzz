package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.subClasses.Webcam;
import org.firstinspires.ftc.teamcode.subClasses.driveTrain;
import org.firstinspires.ftc.teamcode.subClasses.topBot;

import static com.pedropathing.ivy.Scheduler.isScheduled;
import static com.pedropathing.ivy.Scheduler.schedule;
import com.pedropathing.ivy.Scheduler;

@TeleOp(name="pedroTelop")
public class pedroTelop extends OpMode {
    double foward, strafe, rotate;
    Webcam cam = new Webcam();
    driveTrain drive = new driveTrain();
    topBot top = new topBot();
    private ElapsedTime time = new ElapsedTime();
    int RPM = 6000;
    int data = 0;
    @Override
    public void init(){
        Scheduler.reset();
        drive.init(hardwareMap);
        top.init(hardwareMap, telemetry);
        cam.init(hardwareMap, telemetry);
    }
    @Override
    public void loop() {
        cam.update();
        cam.display();
        if (gamepad2.dpadUpWasReleased() || gamepad1.dpadUpWasReleased()){
            data++;
        }
        if(data % 2 == 1){
            top.display();
        }
        telemetry.update();

        foward = -gamepad1.left_stick_y;  // Note: pushing stick forward gives negative value
        strafe =  gamepad1.left_stick_x;
        rotate =  gamepad1.right_stick_x;

        drive.drive(foward,strafe,rotate);

        if(gamepad2.right_trigger > .2){
            Scheduler.reset();
            top.reset();
        }
        else {
            if (gamepad2.x) {
                top.test(RPM, 1).schedule();
            }
            else if (gamepad2.y) {
                top.test(RPM, 2).schedule();
            }
            else if (gamepad2.b) {
                top.test(RPM, 3).schedule();
            }
            else if (gamepad2.a) {
                top.test(RPM, 4).schedule();
            }
            else {
                if (gamepad2.left_stick_y > .2 || gamepad2.left_stick_y < -.2){
                    top.Intake(-gamepad2.left_stick_y);
                }
                else {
                    while (gamepad2.right_stick_y > .2) {
                        top.startShooterR();
                        top.stopPass();
                        top.stopIntake();
                    } if (gamepad2.left_bumper) {
                        top.startPassR();
                        top.stopLaunch();
                        top.stopIntake();
                    } else if (gamepad2.left_trigger > .2) {
                        top.startPass();
                        top.stopLaunch();
                        top.stopIntake();
                    } else {
                        top.stopPass();
//                        top.stopLaunch();
                        top.stopIntake();
                    }
                }
            }
        }
        Scheduler.execute();
    }
}
