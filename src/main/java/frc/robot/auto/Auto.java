package frc.robot.auto;

// import com.pathplanner.lib.commands.FollowPathHolonomic; (Depreciated)
import com.pathplanner.lib.commands.FollowPathCommand;
import com.pathplanner.lib.commands.PathPlannerAuto;
import com.pathplanner.lib.config.RobotConfig;
import com.pathplanner.lib.path.PathPlannerPath;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import frc.robot.Constants;
import frc.robot.subsystems.Coral;
import frc.robot.subsystems.swerve.SwerveBase;

public class Auto extends Command {
    SwerveBase swerve;
    Coral coral;

    public Auto(SwerveBase swerve, Coral coral) {
        this.swerve = swerve;
        this.coral = coral;
        addRequirements(swerve, coral);
    }

    // public Command RingAuto(){
    //     String autoName = "RingAuto";
    //     return new PathPlannerAuto(autoName);
    // }

    // public Command Intake(){
    //     return Commands.sequence(intake.runIntake(0.9).withTimeout(3));
    // }

    // public Command Path() {
    //     return driveToNote();
    // }

    // public Command TwoRingAuto() {
    //     return new PathPlannerAuto("2RingAuto");
    //     // .andThen(Commands.sequence(intake.runIntake(0.9).withTimeout(3)));
    // }

}
    