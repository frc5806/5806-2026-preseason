package frc.robot.commands.Swerve;

import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Constants;
import frc.robot.Constants.LimelightValues;
import frc.robot.subsystems.Limelight.LimelightData;
import frc.robot.subsystems.swerve.SwerveBase;



public class AlignLimelight extends Command {
    private SwerveBase Swerve;
    private double lateral_offset = LimelightValues.lateral_offset;
    private double longitudinal_offset = LimelightValues.longitudinal_offset;
    public boolean finished = false;

    public AlignLimelight(
            SwerveBase Swerve,
            double lateral_offset,
            double longitudinal_offset) {
        this.Swerve = Swerve;
        this.lateral_offset = lateral_offset;
        this.longitudinal_offset = longitudinal_offset;
        addRequirements(Swerve);

    }

    // Returns Limelight Values (Maybe better to move to LimelightData class or command
    public double[] AimLimelight(double lateral_offset, double longitudinal_offset) {
        double[] targetpose = LimelightData.getTargetPose(); // AprilTag location in Robot coordinate system {tx, ty, tz, roll, pitch, yaw}
        
        System.out.println(targetpose.length);
        double tx = targetpose[0];
        double tz = targetpose[2];
        double y_rot = targetpose[4];

        double translationSpeed = (tz - longitudinal_offset);
        double strafeSpeed = -(tx - lateral_offset);
        double angularVelocity = -y_rot;

        return new double[] {translationSpeed, strafeSpeed, angularVelocity};
    }

    @Override
    public void execute() {
        /* Get Values, Deadband*/
        LimelightData.update();
        double[] data = AimLimelight(lateral_offset, longitudinal_offset);
        
        System.out.println(data[1]);
        System.out.println(data[0]);
        System.out.println(data[2]);

        double strafeVal = data[1] *0.1;
        double inOutVal = data[0] *0.1;
        double rotationVal = data[2] *0.1;

        // double strafeVal = Swerve.aim(lateral_offset) * 2;
        // // Could add strafe value as well (using x value rather than turning)
        // double inOutVal = Swerve.rangeLimelight(longitudinal_offset) * 2;
        // // double rotationVal = Swerve.aimLimelight() * 0.02;
        // double rotationVal = 0.04 * Swerve.aimLimelight() * Math.abs(1 / (10*Math.pow(strafeVal, 2) + 1));

        //Updates numbers to smart dashbaord
        SmartDashboard.putNumber("Limelight inOutVal", inOutVal);
        SmartDashboard.putNumber("strafeVal", strafeVal);
        SmartDashboard.putNumber("Limelight rotationVal", rotationVal);
        
        //Drives the robot after getting translation values above

        Swerve.drive(
                new Translation2d(inOutVal, strafeVal).times(Constants.Swerve.maxSpeed).times(0.3),
                // new Translation2d(0, 0),
                rotationVal * Constants.Swerve.maxAngularVelocity * (0.4),
                // 0,
                false, 
                true
        );

    }

    @Override
    public boolean isFinished() {
        double[] data = AimLimelight(lateral_offset, longitudinal_offset);
        double strafeVal = data[1];
        double inOutVal = data[0];
        double rotationVal = data[2];

        boolean rotation_in_bounds = Math.abs(rotationVal) < LimelightValues.maxRotationError ? true : false;
        boolean strafe_in_bounds = Math.abs(strafeVal) < LimelightValues.maxSideToSideError ? true : false;
        System.out.println(strafeVal);
        System.out.println(inOutVal);
        boolean in_out_in_bounds = Math.abs(inOutVal) < LimelightValues.maxInOutError ? true : false;
        System.out.println(rotation_in_bounds + " " + strafe_in_bounds + " " + in_out_in_bounds);
        return (rotation_in_bounds && strafe_in_bounds && in_out_in_bounds);
    }
 
    @Override
    public void end(boolean interrupted){

        //When the command ends stop the robot moving
        Swerve.drive(
            new Translation2d(0, 0),
            0,
            false, 
            true
        );
    }

}
