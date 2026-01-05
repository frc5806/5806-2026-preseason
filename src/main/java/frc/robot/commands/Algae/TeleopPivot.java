package frc.robot.commands.Algae;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.Algae;

public class TeleopPivot extends Command {
    private Algae algae;
    private DoubleSupplier powerSupplier;

    public TeleopPivot(
            Algae algae,
            DoubleSupplier powerSupplier) {
        this.algae = algae;
        addRequirements(algae);

        this.powerSupplier = powerSupplier;

    }

    @Override
    public void execute() {
        /* Get Values */
        double power = powerSupplier.getAsDouble();
        double pos = algae.getPivotPosition();
        double error = -pos/25;    
        SmartDashboard.putNumber("error", error);
       
        if (Math.abs(power) > 0.1){
          if (power > 0) {
            power = power/10;
          }
          algae.getPivotMotor().set(power);
        } else {
          algae.getPivotMotor().set(error);
        }
    }  

    @Override
    public void end(boolean interrupted){

      //  double error = (5-algae.getPivotPosition())/5;

        double pwr = 0.1;//error*0.1;

        algae.getPivotMotor().set(pwr);
    }
}
