package org.firstinspires.ftc.teamcode.Autos.avaAutos;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.pedropathing.follower.Follower;
import org.firstinspires.ftc.teamcode.subClasses.Constants;
import org.firstinspires.ftc.teamcode.subClasses.topBot;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import static com.pedropathing.api.Paths.*;
import com.pedropathing.paths.Path;

import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.util.ElapsedTime;

import static com.pedropathing.ivy.groups.Groups.sequential;


@Autonomous
@Disabled
public class launchSecond extends OpMode {
    //Goes from starting on the higher hive on the red side, forward to shoot, then to the side, and then up to get to parking
    //Will this also work on Blue since they're flipped???
    private Follower follower;

    topBot top = new topBot();
    ElapsedTime time = new ElapsedTime();
    private final PoseFactory p = PoseFactory.degrees();
    //plug poses into https://live.turtletracer.com/ to visalize path
    private final Pose startPose = p.of(64.00, 134.80, 0);//three tiles away from blue garden. On the line connecting the second and third tile. facing red goal
    private final Pose launch = p.of(60.00, 119.00, 0);
    private final Pose park = p.of(10.00, 112.00, 0);


    private Path launchPath() {
        return line(startPose, launch).linear(startPose, launch);
    }

    private Path parkPath() {
        return line(launch, park).linear(launch, park);
    }
    private Path parkPathFromStart(){return line(startPose, park).linear(startPose, park);}

    private Command autoRoutine() {
        return sequential(
               // follow(follower, launchPath()), //goes forward, then launch
                launchYay,  // untested
                // Add mechanism commands here.
                //follow(follower, parkPath())
                follow(follower, parkPathFromStart())
        );
    }

    @Override
    public void init() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        top.init(hardwareMap, telemetry);
        follower.setPose(startPose);
        follower.update();
    }

    @Override
    public void start() {
        schedule(autoRoutine());

    }

    @Override
    public void loop() {
        follower.update();
        Pose robotPose = follower.pose(); // returns a Pose object
        telemetry.addData("Robot X", robotPose.x());
        telemetry.addData("Robot Y", robotPose.y());
        telemetry.addData("Robot Heading", Math.toDegrees(robotPose.heading()));
        Scheduler.execute();
    }

    Command launchYay = Command.build()
            .setExecute(() -> {
                time.reset();
                while (time.seconds() < 15) {
                    while (time.seconds() < 12 && time.seconds() > 6) {
                        top.startLaunch();
                        if (time.seconds() > 9) {
                            top.startPass();
                        }
                    }
                }
            })
            .setDone(() -> time.seconds() > 12)
            .setEnd(endCondition -> top.stopPass())
            .requiring(top.passMotor);
}

//Things ava needs to do:
//Shoot from wall then move: Red1, Red2, Blue1, Blue2
//Wait then shoot from wall then move: Red1, Red2, Blue1, Blue2
//Move forward and then shoot: Red1, Red2, Blue1, Blue2
//Wait, then forward and shoot: Red1, Red2, Blue1, Blue2