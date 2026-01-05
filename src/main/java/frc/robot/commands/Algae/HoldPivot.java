package frc.robot.commands.Algae;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.Algae;

public class HoldPivot extends Command {
    private Algae algae;
    private double initEncoderPos;

    public HoldPivot(
            Algae algae) {
        this.algae = algae;
        addRequirements(algae);
        this.initEncoderPos = algae.getPivotPosition();
    }

    @Override
    public void execute() {
        /* Get Values */
        double error = (5-algae.getPivotPosition())/25;

        double pwr = error*0.1;

        algae.getPivotMotor().set(pwr);

        SmartDashboard.putNumber("Pivot Error", error);
        SmartDashboard.putNumber("Pivot Hold power", pwr);
    }  
}
