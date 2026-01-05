package frc.robot.commands.Intake;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.Coral;

public class TurnCoral extends Command {
    private Coral intake;
    private DoubleSupplier powerSupplier;
    private DoubleSupplier powerSupplier2;

    public TurnCoral(
            Coral intake,
            DoubleSupplier powerSupplier1, 
            DoubleSupplier powerSupplier2) {
        this.intake = intake;
        addRequirements(intake);

        this.powerSupplier = powerSupplier1;
        this.powerSupplier2 = powerSupplier2;

    }

    @Override
    public void execute() {
        /* Get Values */
        double power = powerSupplier.getAsDouble();
        double power1 = powerSupplier2.getAsDouble();
        boolean broken = intake.getBeamBreak();
      //  SmartDashboard.putNumber("power", power);
        if (!broken) {
            intake.set(power);
        }
        else {
            intake.set(power, power1);
        }
    }  

    // @Override
    // public boolean isFinished() {
    //     return !intake.getBeamBreak();
    // }

    @Override
    public void end(boolean interrupted){
        intake.set(0);
    }
}
