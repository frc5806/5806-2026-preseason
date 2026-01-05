// package frc.robot.commands.Algae;

// import java.util.function.BooleanSupplier;
// import java.util.function.DoubleSupplier;

// import edu.wpi.first.math.MathUtil;
// import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
// import edu.wpi.first.wpilibj2.command.Command;
// import frc.robot.subsystems.Algae;

// public class IntakeAlgae extends Command {
//     private Algae algae;
//     private DoubleSupplier powerSupplier;
//     private BooleanSupplier beamBroken;

//     public IntakeAlgae(
//             Algae algae,
//             DoubleSupplier powerSupplier,
//             BooleanSupplier beamBroken) {
//         this.algae = algae;
//         addRequirements(algae);

//         this.powerSupplier = powerSupplier;
//         this.beamBroken = beamBroken;

//     }

//     @Override
//     public void execute() {
//         /* Get Values */
//         double power = MathUtil.applyDeadband(powerSupplier.getAsDouble(), 0);
//         boolean broken = beamBroken.getAsBoolean();
//       //  SmartDashboard.putNumber("power", power);
//         if (broken) {
//             algae.getAlgaeMotor().set(power);
//         }
//         else {
//             algae.getAlgaeMotor().set(0);
//         }
//     }  

//     // @Override
//     // public boolean isFinished() {
//     //     return !intake.getBeamBreak();
//     // }

//     @Override
//     public void end(boolean interrupted){
//         algae.getAlgaeMotor().set(0);
//     }
// }
