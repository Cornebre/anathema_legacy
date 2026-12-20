package org.controlsfx.dialog;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.controlsfx.control.action.Action;

/** Compatibility shim: minimal replacement for the ControlsFX 8 Dialog API. */
public class Dialog {

  public static final class Actions {
    public static final Action OK = create("OK");
    public static final Action CANCEL = create("Cancel");
    public static final Action YES = create("Yes");
    public static final Action NO = create("No");
    public static final Action CLOSE = create("Close");

    private static Action create(String text) {
      return new Action(text, e -> { });
    }
    private Actions() { }
  }

  private final Stage stage = new Stage();
  private final BorderPane root = new BorderPane();
  private final Label masthead = new Label();
  private final HBox buttonBar = new HBox(8);
  private final ObservableList<Action> actions = FXCollections.observableArrayList();
  private Node content;

  public Dialog(Window owner, String title, boolean lightweight, DialogStyle style) {
    if (owner != null) {
      stage.initOwner(owner);
    }
    stage.initModality(Modality.NONE);
    stage.setTitle(title);
    masthead.setPadding(new Insets(8));
    masthead.setWrapText(true);
    buttonBar.setAlignment(Pos.CENTER_RIGHT);
    buttonBar.setPadding(new Insets(8));
    root.setBottom(buttonBar);
    stage.setScene(new Scene(root));
  }

  public ObservableList<Action> getActions() { return actions; }
  public void setTitle(String title) { stage.setTitle(title); }
  public void setMasthead(String text) {
    masthead.setText(text);
    root.setTop(text == null || text.isEmpty() ? null : masthead);
  }
  public void setContent(Node node) { this.content = node; root.setCenter(node); }
  public Window getWindow() { return stage; }

  public void show() {
    buttonBar.getChildren().clear();
    for (Action action : actions) {
      Button button = new Button();
      button.textProperty().bind(action.textProperty());
      button.graphicProperty().bind(action.graphicProperty());
      button.disableProperty().bind(action.disabledProperty());
      button.setOnAction(e -> {
        action.handle(e);
        hide();
      });
      buttonBar.getChildren().add(button);
    }
    stage.show();
    stage.sizeToScene();
  }

  public void hide() { stage.hide(); }
}
