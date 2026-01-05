package frc.robot.commands;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Constants.ElevatorConstants;
import frc.robot.subsystems.Elevator;

public class ElevatorHardstop extends Command {
    private Elevator elevator;
    private DoubleSupplier powerSupplier;
 //   private Boolean hardstop;
    private DoubleSupplier encDoubleSupplier;

    public ElevatorHardstop(
            Elevator elevator,
            DoubleSupplier powerSupplier) {
        this.elevator = elevator;
        addRequirements(elevator);

        this.powerSupplier = powerSupplier;
        this.encDoubleSupplier = elevator.getEncoderPosSupplier();
      //  this.hardstop =elevator.getHar
    }

    @Override
    public void execute() {
        /* Get Values */
        double pwr = powerSupplier.getAsDouble();
        double encVal = encDoubleSupplier.getAsDouble();
        boolean hardstop = elevator.getHardstop();

        boolean inRange = (encVal >= ElevatorConstants.minElevatorPos && encVal <= ElevatorConstants.maxElevatorPos);
        boolean goingDown = (encVal <= ElevatorConstants.minElevatorPos && pwr >= 0);
        boolean goingUp = (encVal >= ElevatorConstants.maxElevatorPos && pwr <= 0);

        SmartDashboard.putNumber("power", pwr);

        // if (Math.abs(pwr) < 0.05 && encVal > 3){
        //     elevator.set(0.01);
        // } else 
        if ((inRange || goingDown || goingUp) || !hardstop) {
            if (encVal < 20 && pwr < 0) {
                elevator.set(pwr*0.1);
            } else { 
                elevator.set(pwr);
            }
        } else {
            elevator.set(0); // 0.3
        }
    }

    @Override
    public void end(boolean interrupted){
        elevator.set(0); // 0.3
    }
    
}
