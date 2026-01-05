package frc.robot.subsystems;

import frc.robot.Constants;
import frc.robot.Constants.CoralConstants;

// import com.revrobotics.CANSparkMax; (Depreciated)
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.ClosedLoopSlot;
import com.revrobotics.spark.SparkBase.PersistMode;
import com.revrobotics.spark.SparkBase.ResetMode;

import java.util.function.BooleanSupplier;

import com.revrobotics.ColorSensorV3;
import com.revrobotics.RelativeEncoder;
// import com.revrobotics.CANSparkLowLevel.MotorType; (Depreciated)
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.config.SparkMaxConfig;

import edu.wpi.first.cameraserver.CameraServer;
import edu.wpi.first.wpilibj.DigitalInput;
import edu.wpi.first.wpilibj.I2C;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj.util.Color;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.StartEndCommand;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class Coral extends SubsystemBase {
    private final SparkMax intakeMotor1; 
    private final SparkMax intakeMotor0;
    private final SparkMax intakeMotor2;
    private final RelativeEncoder encoder;

    private final SparkMaxConfig config0;

    // private final I2C.Port i2cPort = I2C.Port.kOnboard;
  //  private final ColorSensorV3 colorSensorV3;

    private DigitalInput beamBreak;
    
    
    public Coral() {
        intakeMotor0 = new SparkMax(CoralConstants.kIntakeMotorPort0, MotorType.kBrushless);
        intakeMotor1 = new SparkMax(CoralConstants.kIntakeMotorPort1, MotorType.kBrushless);
        intakeMotor2 = new SparkMax(CoralConstants.kIntakeMotorPort2, MotorType.kBrushless);

        config0 = new SparkMaxConfig();
        configIntake();

        encoder = intakeMotor1.getEncoder();
        resetEncoder();

       // colorSensorV3 = new ColorSensorV3(i2cPort);
        beamBreak = new DigitalInput(0);
        
        
    }

    public void configIntake() {
        config0.closedLoop.p(Constants.CoralConstants.intakeKP, ClosedLoopSlot.kSlot0);
        config0.closedLoop.i(Constants.CoralConstants.intakeKI, ClosedLoopSlot.kSlot0);
        config0.closedLoop.d(Constants.CoralConstants.intakeKD, ClosedLoopSlot.kSlot0);
        config0.closedLoop.outputRange(-Constants.CoralConstants.intakePower, Constants.CoralConstants.intakePower);
        config0.smartCurrentLimit(Constants.CoralConstants.intakeContinuousCurrentLimit);
        config0.inverted(Constants.CoralConstants.intakeInverted);
        config0.idleMode(Constants.CoralConstants.intakeIdleMode);

        intakeMotor0.configure(config0, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
        intakeMotor1.configure(config0, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
        intakeMotor2.configure(config0, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
    }

    public Command runIntake(double pwr) {
        return this.startEnd(() -> this.set(pwr), () -> this.set(0));
    }

    public Command runIntake(double pwr1, double pwr2) {
        return this.startEnd(() -> this.set(pwr1, pwr2), () -> this.set(0));
    }

    public Command runHopper(double pwr) {
        return new StartEndCommand(() -> this.setHopper(pwr), () -> this.setHopper(0));
    }

    public void set(double pwr) {
        intakeMotor1.set(pwr);
        intakeMotor0.set(-pwr);
    }

    public void set(double pwr1, double pwr2){
        intakeMotor0.set(pwr1);
        intakeMotor1.set(-pwr2);
    }

    public void setHopper(double pwr) {
        intakeMotor2.set(pwr);
    }


    public double getIntakeEncoderPos(){
        return encoder.getPosition();
    }

    public void resetEncoder() {
        encoder.setPosition(0);
    }

    // public boolean isOrange() {
    //     return (colorSensorV3.getColor() == Color.kOrange);
    // }

    // public Color getColor() {
    //     return colorSensorV3.getColor();
    // }

    public boolean getBeamBreak(){
        return !beamBreak.get();
    }


    @Override
    public void periodic() {
        SmartDashboard.putBoolean("Coral Beam Break", getBeamBreak());
    }

    @Override
    public void simulationPeriodic() {
        // This method will be called once per scheduler run during simulation
    }
    
}