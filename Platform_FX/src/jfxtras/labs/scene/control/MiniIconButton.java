package jfxtras.labs.scene.control;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/** Compatibility shim: button with a small overlay icon (jfxtras-labs 8 MiniIconButton). */
public class MiniIconButton extends Button {
  private ImageView miniIcon;
  private double ratio = 0.33;
  private Node mainGraphic;
  private StackPane wrapper;

  public MiniIconButton() {
    graphicProperty().addListener((o, old, g) -> {
      if (g != null && g != wrapper) { mainGraphic = g; refresh(); }
    });
  }

  public void setMiniIcon(ImageView icon) { this.miniIcon = icon; refresh(); }
  public ImageView getMiniIcon() { return miniIcon; }
  public void setMiniIconRatio(double ratio) { this.ratio = ratio; }
  public double getMiniIconRatio() { return ratio; }

  private void refresh() {
    if (mainGraphic == null || miniIcon == null) { return; }
    wrapper = new StackPane(mainGraphic, miniIcon);
    StackPane.setAlignment(miniIcon, Pos.BOTTOM_RIGHT);
    setGraphic(wrapper);
  }
}
