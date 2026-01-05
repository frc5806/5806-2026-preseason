package frc.robot.commands.Intake;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.Coral;

public class AutoIntake extends Command {
    private Coral intake;
    private DoubleSupplier powerSupplier;
    private double initIntakePos;
    private double offset;
    private double currIntakePos;
    private double intakeDiff;
  //  private BooleanSupplier beamBroken;

    public AutoIntake(
            Coral intake,
            DoubleSupplier powerSupplier,
            double offset) {
        this.intake = intake;
        addRequirements(intake);

        this.powerSupplier = powerSupplier;
        this.initIntakePos = -1;
        this.offset = offset;
        this.currIntakePos = 0;
        this.intakeDiff = 0;
  //      this.beamBroken = beamBroken;

    }

    @Override
    public void execute() {
        /* Get Values */
        double power = MathUtil.applyDeadband(powerSupplier.getAsDouble(), 0);
        boolean broken = !intake.getBeamBreak();
      //  SmartDashboard.putNumber("power", power);
      SmartDashboard.putNumber("Offset", intakeDiff);

        if (broken) {
            if (this.initIntakePos == -1) {
                this.initIntakePos = intake.getIntakeEncoderPos();
            }
            currIntakePos = intake.getIntakeEncoderPos();
            this.intakeDiff = Math.abs(currIntakePos - initIntakePos);
        } else {
            this.intakeDiff = 0;
        }

        if (broken && intakeDiff >= offset) {
            intake.set(0);
            intake.setHopper(0);
        }
        else {
            intake.set(power);
            intake.setHopper(power);
        }
    }  

    // @Override
    // public boolean isFinished() {
    //     return !intake.getBeamBreak();
    // }

    @Override
    public void end(boolean interrupted){
        intake.set(0);
        intake.setHopper(0);
    }
}
