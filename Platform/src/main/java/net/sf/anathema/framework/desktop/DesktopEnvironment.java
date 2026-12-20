package net.sf.anathema.framework.desktop;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Path;

import static java.awt.Desktop.isDesktopSupported;

public class DesktopEnvironment {

  private static boolean isLinux() {
    return System.getProperty("os.name", "").toLowerCase().contains("linux");
  }

  public static boolean isAutoOpenSupported() {
    return isLinux() || isDesktopSupported();
  }

  public static boolean isOpenSupported() {
    return isLinux() || isDesktopSupported();
  }

  public static void openOnDesktop(Path path) throws IOException {
    if (isLinux()) {
      //Desktop.open() can freeze when AWT and JavaFX share GTK on Linux.
      new ProcessBuilder("xdg-open", path.toString()).inheritIO().start();
      return;
    }
    Desktop.getDesktop().open(path.toFile());
  }
}