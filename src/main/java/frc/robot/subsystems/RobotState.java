package frc.robot.subsystems;

import java.util.Optional;

import org.wpilib.math.geometry.Pose2d;
import org.wpilib.units.measure.Time;
import org.wpilib.units.measure.Time;
import org.wpilib.driverstation.MatchState;
import org.wpilib.driverstation.RobotState;
import org.wpilib.driverstation.Alliance;
import org.wpilib.driverstation.MatchType;
import org.wpilib.driverstation.DriverStationErrors;
import org.wpilib.driverstation.Alliance;
import org.wpilib.telemetry.Telemetry;
import frc.robot.settings.OdometryUpdatingState;

import java.util.ArrayList;
import java.util.List;
import frc.robot.helpers.TimerPhase;

import java.util.ArrayList;
import java.util.List;
import frc.robot.helpers.TimerPhase;

public class RobotState {
  private static RobotState instance;
  public boolean LimelightsUpdated;
  public double odometerOrientation;
  public Pose2d robotPosition = new Pose2d();
  public boolean questIsConnected;
  public OdometryUpdatingState odometryUpdatingState;

  public static int matchTime;


  public RobotState() {
    // sets any values that aren't periodically updated by a subsystem to a value,
    // so that they won't return null if called before they are updated
  }


  public static boolean IsAlliance(Alliance alliance) {
    Optional<Alliance> Current = MatchState.getAlliance();
    if (Current.isPresent()) {
      return Current.get() == alliance;
    } else {
      return false;
    }
  }
  
  public static int getMatchTime(){
    try {
      int matchTime = (int)MatchState.getMatchTime();
      if(matchTime >= 0 && matchTime <= 140) {
        return matchTime;
      } else {
        return 1;
      }
    } catch(Exception e) {
      System.out.println(e.getStackTrace().toString());
      return 0;
    }
  }

 
  public static RobotState getInstance() {
    if (instance == null) {
      instance = new RobotState();
    }
    return instance;
  }
}
