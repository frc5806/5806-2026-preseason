package frc.robot.subsystems;

import frc.robot.Constants;
import frc.robot.Constants.AlgaeConstants;

// import com.revrobotics.CANSparkMax; (Depreciated)
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.ClosedLoopSlot;
import com.revrobotics.spark.SparkBase.ControlType;
import com.revrobotics.spark.SparkBase.PersistMode;
import com.revrobotics.spark.SparkBase.ResetMode;
import com.revrobotics.spark.SparkClosedLoopController;

import java.util.function.BooleanSupplier;

import com.revrobotics.ColorSensorV3;
import com.revrobotics.RelativeEncoder;
// import com.revrobotics.CANSparkLowLevel.MotorType; (Depreciated)
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.config.SparkMaxConfig;

import edu.wpi.first.cameraserver.CameraServer;
import edu.wpi.first.math.kinematics.SwerveModuleState;
import edu.wpi.first.wpilibj.DigitalInput;
import edu.wpi.first.wpilibj.I2C;
import edu.wpi.first.wpilibj.motorcontrol.Spark;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj.util.Color;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.StartEndCommand;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class Algae extends SubsystemBase {
    private final SparkMax algaeMotor;
    private final SparkMax pivotMotor; 

    private final RelativeEncoder algaeEncoder;
    private final RelativeEncoder pivotEncoder;
;
    private final SparkMaxConfig configAlgae;
    private final SparkMaxConfig configPivot;

    private final SparkClosedLoopController pivotPID;
    private final SparkClosedLoopController algaePID;

    private boolean hardstop = true;

    private DigitalInput beamBreak;
    
    
    public Algae() {
        algaeMotor = new SparkMax(AlgaeConstants.kAlgaeMotorPort, MotorType.kBrushless);
        pivotMotor = new SparkMax(AlgaeConstants.kPivotMotorPort, MotorType.kBrushless);

        configAlgae = new SparkMaxConfig();
        configPivot = new SparkMaxConfig();
        configAlgae();

        algaeEncoder = algaeMotor.getEncoder();
        pivotEncoder = pivotMotor.getEncoder();
        resetEncoder();

        pivotPID = pivotMotor.getClosedLoopController();
        algaePID = algaeMotor.getClosedLoopController();

        beamBreak = new DigitalInput(1);
    }

    public void configAlgae() {
        configAlgae.closedLoop.p(Constants.AlgaeConstants.algaeKP, ClosedLoopSlot.kSlot0);
        configAlgae.closedLoop.i(Constants.AlgaeConstants.algaeKI, ClosedLoopSlot.kSlot0);
        configAlgae.closedLoop.d(Constants.AlgaeConstants.algaeKD, ClosedLoopSlot.kSlot0);
        configAlgae.closedLoop.outputRange(-Constants.AlgaeConstants.algaePower, Constants.AlgaeConstants.algaePower);
        configAlgae.smartCurrentLimit(Constants.AlgaeConstants.algaeContinuousCurrentLimit);
        configAlgae.inverted(Constants.AlgaeConstants.algaeInverted);
        configAlgae.idleMode(Constants.AlgaeConstants.algaeIdleMode);

        configPivot.closedLoop.p(Constants.AlgaeConstants.pivotKP, ClosedLoopSlot.kSlot0);
        configPivot.closedLoop.i(Constants.AlgaeConstants.pivotKI, ClosedLoopSlot.kSlot0);
        configPivot.closedLoop.d(Constants.AlgaeConstants.pivotKD, ClosedLoopSlot.kSlot0);
        configPivot.closedLoop.outputRange(-Constants.AlgaeConstants.pivotPower, Constants.AlgaeConstants.pivotPower);
        configPivot.smartCurrentLimit(Constants.AlgaeConstants.pivotContinuousCurrentLimit);
        configPivot.inverted(Constants.AlgaeConstants.pivotInverted);
        configPivot.idleMode(Constants.AlgaeConstants.pivotIdleMode);

        algaeMotor.configure(configAlgae, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
        pivotMotor.configure(configPivot,  ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
 }

    public Command runAlgae(double pwr) {
        return new StartEndCommand(() -> algaeMotor.set(pwr), () -> algaeMotor.set(0));
    }

    public Command runPivot(double pwr) {
        return this.startEnd(() -> pivotMotor.set(pwr), () -> pivotMotor.set(0.1));
    }

    // public void setPivotPosition(double position)
    // {
    //     pivotPID.setReference(position, ControlType.kPosition, ClosedLoopSlot.kSlot0);
    // }

    public void setAlgaeVelocity(double velocity){
        algaePID.setReference(velocity, ControlType.kVelocity, ClosedLoopSlot.kSlot0);
    }

    public Command setPivotPosition(double setpoint) {
        return run(
            () -> { pivotPID.setReference(setpoint, ControlType.kPosition, ClosedLoopSlot.kSlot0);}
        );
    }

    public SparkMax getAlgaeMotor(){
        return algaeMotor;
    }

    public SparkMax getPivotMotor(){
        return pivotMotor;
    }

    public double getAlgaePosition(){
        return algaeEncoder.getPosition();
    }

    public double getPivotPosition() {
        return -pivotEncoder.getPosition();
    }

    public void resetEncoder() {
        algaeEncoder.setPosition(0);
        pivotEncoder.setPosition(0);
    }

    public boolean getBeamBreak(){
        return beamBreak.get();
    }

    public BooleanSupplier getBeamBreakSup(){
        BooleanSupplier beamBroken = () -> { return getBeamBreak(); };
        return beamBroken;
    }

    public void setHardstop() {
        this.hardstop = !hardstop;
    }

    public boolean getHardstop() {
        return hardstop;
    }

    @Override
    public void periodic() {
      //  SmartDashboard.putBoolean("Beam Break", getBeamBreak());
      SmartDashboard.putNumber("Pivot Encoder Position", getPivotPosition());
    }

    @Override
    public void simulationPeriodic() {
        // This method will be called once per scheduler run during simulation
    }
    
}