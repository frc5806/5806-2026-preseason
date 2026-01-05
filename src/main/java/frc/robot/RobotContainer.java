package frc.robot;

import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.auto.NamedCommands;
import com.pathplanner.lib.commands.PathPlannerAuto;
import com.pathplanner.lib.path.PathPlannerPath;

import edu.wpi.first.cameraserver.CameraServer;
import edu.wpi.first.cscore.UsbCamera;
import edu.wpi.first.cscore.VideoSource.ConnectionStrategy;
// import com.pathplanner.lib.server.PathPlannerServer;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.net.PortForwarder;
import edu.wpi.first.wpilibj.GenericHID;
import edu.wpi.first.wpilibj.PowerDistribution;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj.PowerDistribution.ModuleType;
import edu.wpi.first.wpilibj.shuffleboard.Shuffleboard;
import edu.wpi.first.wpilibj.shuffleboard.ShuffleboardTab;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import frc.robot.auto.Auto;
import frc.robot.commands.ElevatorHardstop;
import frc.robot.commands.Algae.HoldPivot;
import frc.robot.commands.Algae.TeleopPivot;
import frc.robot.commands.Intake.AutoIntake;
import frc.robot.commands.Intake.TeleopIntake;
import frc.robot.commands.Intake.TurnCoral;
import frc.robot.commands.Swerve.AlignLimelight;
import frc.robot.commands.Swerve.DriveToPoseCommand;
import frc.robot.commands.Swerve.TeleopSwerve;
import frc.robot.subsystems.Coral;
import frc.robot.subsystems.Elevator;
import frc.robot.subsystems.Limelight;
import frc.robot.subsystems.Vision;
import frc.robot.subsystems.Limelight.LimelightData;
import frc.robot.subsystems.swerve.SwerveBase;
import frc.robot.subsystems.Algae;

public class RobotContainer {
    /* Shuffleboard */
     public static ShuffleboardTab autoTab = Shuffleboard.getTab("Auto");
    /* Controllers */
    private final CommandXboxController controller = new CommandXboxController(1);
    private final CommandXboxController controller2 = new CommandXboxController(2);
    /* Drive Controls */
    private final double speedMod = 1;
    /* Subsystems */ 
    private final SwerveBase Swerve = new SwerveBase();
    private final Coral coral = new Coral();
    private final Elevator elevator = new Elevator();
    private final Algae algae = new Algae();
    private final Limelight limelight = new Limelight();

  //  private final PowerDistribution powre = new PowerDistribution(1, ModuleType.kRev);

    /* Auto */
    private final SendableChooser<Command> autoChooser;
  
    // DriveToPoseCommand autoMoveCommand = new DriveToPoseCommand(
    //         Swerve,
    //         Swerve::getPose,
    //         new Pose2d(15.01, 1.52, new Rotation2d(0)),
    //         false
    // );

    /** The container for the robot. Contains subsystems, OI devices, and commands. */
    public RobotContainer() {
        /* Networking */
        registerCommands();

        PortForwarder.add(5800, "10.75.58.06", 5800);
        PortForwarder.add(1181, "10.75.58.06", 1181);

        // camera = CameraServer.startAutomaticCapture(0);
        // camera.setConnectionStrategy(ConnectionStrategy.kKeepOpen);
        
        LimelightData.update();

      //  vision.startVision();

      // Auto
        autoChooser = AutoBuilder.buildAutoChooser();

        PathPlannerAuto coralDeposit = new PathPlannerAuto("Deposit Coral Blue Left");
        PathPlannerAuto coralMiddleDeposit = new PathPlannerAuto("Deposit Coral Middle");
        PathPlannerAuto coralRightDeposit = new PathPlannerAuto("Deposit Coral Blue Right");
    
        autoChooser.setDefaultOption("Coral Deposit Blue Left", coralDeposit);
        autoChooser.addOption("Coral Middle", coralMiddleDeposit);
        autoChooser.addOption("Coral Deposit Blue Right", coralRightDeposit);
        autoChooser.addOption("No Movement", new InstantCommand());

        SmartDashboard.putData(autoChooser);
        
        configureDefaultCommands();
        configureButtonBindings();
    }

     // Register Commands for Pathplanner
     private void registerCommands() {
      // Elevator
      NamedCommands.registerCommand("Elevator Low Coral", elevator.setElevatorPositionAuto(36));
      NamedCommands.registerCommand("Elevator Middle Coral", elevator.setElevatorPosition(117).withTimeout(5));
      NamedCommands.registerCommand("Elevator High Coral", elevator.setElevatorPosition(264));
      NamedCommands.registerCommand("Elevator Reset", elevator.setElevatorPositionAuto(5));

      // Coral
      NamedCommands.registerCommand("Outtake Coral", coral.runIntake(1).withTimeout(5));
      NamedCommands.registerCommand("Stop Coral", new InstantCommand(() -> coral.set(0)));
    }

    public void configureDefaultCommands(){
      // DRIVETRAIN
        Swerve.setDefaultCommand(
            new TeleopSwerve(
                Swerve,
                () -> -controller.getLeftY() * speedMod,
                () -> -controller.getLeftX() * speedMod,
                () -> -controller.getRightX() * speedMod,
                () -> !controller.y().getAsBoolean(),
                () -> false
            )
        );

        // ELEVATOR
        elevator.setDefaultCommand(
          new ElevatorHardstop(elevator, () -> -controller2.getLeftY())
        );

        // PIVOT
        algae.setDefaultCommand(
          new TeleopPivot(algae, () -> controller2.getRightY())
        );
    }

    /**
     * Use this method to define your button->command mappings. Buttons can be created by
     * instantiating a {@link GenericHID} or one of its subclasses ({@link
     * edu.wpi.first.wpilibj.Joystick} or {@link XboxController}), and then passing it to a {@link
     * edu.wpi.first.wpilibj2.command.button.JoystickButton}.
     */
    private void configureButtonBindings() {
//--------------------------------------- Controller 1 ----------------------------------------------------------
        controller.start().onTrue(new InstantCommand(() -> Swerve.resetOdometry(new Pose2d(0,0, new Rotation2d()))));
        controller.a().whileTrue(new AlignLimelight(Swerve, 0, 0));
      
//------------------------------------ Controller 2 -------------------------------------------------
        /*-------------------ELEVATOR----------------------*/
        // coral set positions
        controller2.povUp().whileTrue(elevator.setElevatorPosition(117));
        controller2.povRight().whileTrue(elevator.setElevatorPosition(264));
        controller2.povLeft().whileTrue(elevator.setElevatorPosition(36));
        // Algae set positions
        controller2.povDown().whileTrue(elevator.setElevatorPosition(150));

        controller2.start().onTrue(new InstantCommand(() -> elevator.hardstop()));
        controller2.back().onTrue(new InstantCommand(() -> elevator.resetEncoder()));
        
        /*-------------------CORAL----------------------*/
        controller2.rightTrigger().whileTrue(new TeleopIntake(coral, () -> controller2.getRightTriggerAxis()));
        controller2.leftTrigger().whileTrue(new TeleopIntake(coral, () -> -controller2.getLeftTriggerAxis()));

        controller2.x().whileTrue(new AutoIntake(coral, () -> 0.5, 0));
       // controller2.b().whileTrue(new AutoIntake(coral, () -> -0.3, 0));

       controller2.b().whileTrue(coral.runIntake(0.5));
        controller2.y().whileTrue(new TurnCoral(coral, () -> 0.6, () -> -0.15));

        controller2.a().whileTrue(coral.runHopper(-0.5));

         /* -----------------ALGAE------------------------*/
        //  controller.leftTrigger(0.1).whileTrue(new TeleopPivot(algae, () -> controller.getLeftTriggerAxis()));
        //  controller.rightTrigger(0.1).whileTrue(new TeleopPivot(algae, () -> -controller.getRightTriggerAxis()));
  
         controller2.rightBumper().whileTrue(algae.runAlgae(-1));
         controller2.leftBumper().whileTrue(algae.runAlgae(1));

    }

    /*
     * Use this to pass the autonomous command to the main {@link Robot} class.
     *
     * @return the command to run in autonomous
     */
    public Command getAutonomousCommand() {
     return autoChooser.getSelected();
        // try {
        //     return AutoBuilder.followPath(PathPlannerPath.fromPathFile("Straight"));
        // } catch (Exception e) {
        //     return Commands.none();
        // }
    //     return AUTO_full;
      //return Commands.none();
    }

}
 