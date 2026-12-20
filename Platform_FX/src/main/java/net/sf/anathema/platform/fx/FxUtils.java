package net.sf.anathema.platform.fx;

public class FxUtils {
  public static double clamp(double min, double value, double max) {
    return Math.max(min, Math.min(value, max));
  }
}
