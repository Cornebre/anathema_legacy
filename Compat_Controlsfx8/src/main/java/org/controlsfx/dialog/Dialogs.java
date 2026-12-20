package org.controlsfx.dialog;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.stage.Window;
import org.controlsfx.control.action.Action;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Optional;

/** Compatibility shim: minimal replacement for the ControlsFX 8 Dialogs builder. */
public class Dialogs {
  private Window owner;
  private String title;
  private String masthead;
  private String message;
  private Action[] actions = {};

  public static Dialogs create() { return new Dialogs(); }
  public Dialogs owner(Object owner) { this.owner = owner instanceof Window ? (Window) owner : null; return this; }
  public Dialogs title(String title) { this.title = title; return this; }
  public Dialogs masthead(String masthead) { this.masthead = masthead; return this; }
  public Dialogs message(String message) { this.message = message; return this; }
  public Dialogs style(DialogStyle style) { return this; }
  public Dialogs actions(Action... actions) { this.actions = actions; return this; }

  public Action showConfirm() {
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
    prepare(alert);
    Optional<ButtonType> result = alert.showAndWait();
    return result.isPresent() && result.get() == ButtonType.YES ? Dialog.Actions.YES : Dialog.Actions.NO;
  }

  public void showException(Throwable throwable) {
    Alert alert = new Alert(Alert.AlertType.ERROR, masthead == null ? String.valueOf(throwable) : masthead, ButtonType.OK);
    prepare(alert);
    StringWriter writer = new StringWriter();
    throwable.printStackTrace(new PrintWriter(writer));
    TextArea area = new TextArea(writer.toString());
    area.setEditable(false);
    alert.getDialogPane().setExpandableContent(area);
    alert.showAndWait();
  }

  private void prepare(Alert alert) {
    if (owner != null) {
      alert.initOwner(owner);
    }
    alert.setTitle(title);
    alert.setHeaderText(masthead);
  }
}
