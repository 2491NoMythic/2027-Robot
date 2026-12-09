package frc.robot.Commands;

import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.driverstation.MatchState;
import org.wpilib.driverstation.RobotState;
import org.wpilib.driverstation.Alliance;
import org.wpilib.driverstation.MatchType;
import org.wpilib.driverstation.DriverStationErrors;
import org.wpilib.driverstation.Alliance;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.command2.Command;
import frc.robot.settings.Constants.DriveConstants;
import frc.robot.subsystems.DrivetrainSubsystem;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

public class Drive extends Command {

  private final DrivetrainSubsystem drivetrain;
  private final BooleanSupplier robotCentricMode;
  private final DoubleSupplier translationXSupplier;
  private final DoubleSupplier translationYSupplier;
  private final DoubleSupplier rotationSupplier;
  private int invert;

  /**
   * drives the robot at a specific forward velocity, sideways velocity, and
   * rotational velocity.
   *
   * @param drivetrainSubsystem  Swerve drive subsytem
   * @param robotCentricMode     while this is pressed, the robot will drive in
   *                             RobotCentric mode.
   *                             Otherwise, it will default to field centric
   * @param translationXSupplier forward throttle (from -1 to 1). 1 will drive at
   *                             full speed forward
   * @param translationYSupplier sideways throttle (from -1 to 1). 1 will drive at
   *                             full speed to the
   *                             right
   * @param rotationSupplier     rotational throttle (from -1 to 1). 1 will drive
   *                             at full speed
   *                             clockwise
   */
  public Drive(
      DrivetrainSubsystem drivetrainSubsystem,
      BooleanSupplier robotCentricMode,
      DoubleSupplier translationXSupplier,
      DoubleSupplier translationYSupplier,
      DoubleSupplier rotationSupplier) {
    this.drivetrain = drivetrainSubsystem;
    this.robotCentricMode = robotCentricMode;
    this.translationXSupplier = translationXSupplier;
    this.translationYSupplier = translationYSupplier;
    this.rotationSupplier = rotationSupplier;
    addRequirements(drivetrainSubsystem);
  }

  @Override
  public void execute() {
    // You can use `new ChassisVelocities(...)` for robot-oriented movement instead of
    // field-oriented
    // movement
    if (MatchState.getAlliance().get() == Alliance.RED) {
      invert = -1;
    } else {
      invert = 1;
    }
    // The two statements are mostly identical, taking X, Y, and Rotation suppliers
    // and multiplying them by maximum velocties and inversions
    // The only difference is that one is relative to the field, and the other to
    // the robot.
    double xSpeed = translationXSupplier.getAsDouble(); //over bump speed assist
  
    final double bumpCrossingSpeed = 0.33;
    if (xSpeed > bumpCrossingSpeed && xSpeed < 0.8 && drivetrain.nearBumps()) {
      xSpeed = bumpCrossingSpeed; 
    }
    if ( xSpeed < -bumpCrossingSpeed && xSpeed > -0.8 && drivetrain.nearBumps()) {
      xSpeed = -bumpCrossingSpeed;
    }
    Telemetry.log("bumpXSpeed", xSpeed);
    if (robotCentricMode.getAsBoolean()) {
      drivetrain.drive(
          new ChassisVelocities(
              translationXSupplier.getAsDouble()
                  * (DriveConstants.MAX_VELOCITY_METERS_PER_SECOND)
                  * invert,
              translationYSupplier.getAsDouble()
                  * (DriveConstants.MAX_VELOCITY_METERS_PER_SECOND)
                  * invert,
              rotationSupplier.getAsDouble()
                  * DriveConstants.MAX_ANGULAR_VELOCITY_RADIANS_PER_SECOND));
    } else {
      drivetrain.drive(
          new ChassisVelocities(
              xSpeed
                  * (DriveConstants.MAX_VELOCITY_METERS_PER_SECOND)
                  * invert,
              translationYSupplier.getAsDouble()
                  * (DriveConstants.MAX_VELOCITY_METERS_PER_SECOND)
                  * invert,
              rotationSupplier.getAsDouble()
                  * DriveConstants.MAX_ANGULAR_VELOCITY_RADIANS_PER_SECOND
          ).toRobotRelative(drivetrain.getPose().getRotation()));
    }
  }

  @Override
  public void end(boolean interrupted) {
    drivetrain.drive(new ChassisVelocities(0.0, 0.0, 0.0));
  }
}
