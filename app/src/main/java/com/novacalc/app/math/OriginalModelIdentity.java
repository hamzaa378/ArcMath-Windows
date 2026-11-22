package com.novacalc.app.math;
/** Non-affiliated model identification, separate from stable preference IDs. */
public final class OriginalModelIdentity {
  private OriginalModelIdentity(){}
  public static final String APP_NAME="ArcMath Studio";
  public static String displayName(CalculatorProfile mode){
    if(mode==null)throw new IllegalArgumentException("mode");
    switch(mode){
      case ES:return "fx-991ES";
      case CW:return "fx-991CW";
      case ENHANCED:return "ArcMath Advanced";
      case DJ_120D:return "DJ-120D";
      case MJ_12D:return "MJ-12D";
      default:throw new AssertionError(mode);
    }
  }
  public static String disclaimer(){return "Independent app; not affiliated with the original manufacturers.";}
}
