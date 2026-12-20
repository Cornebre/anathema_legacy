package net.sf.anathema.fx.hero.creation;

import net.sf.anathema.interaction.Command;
import org.controlsfx.control.action.Action;

public class ConfigurableControlsFxAction extends Action {
  private Command command;

  public ConfigurableControlsFxAction(String text) {
    super(text);
    setEventHandler(actionEvent -> { if (command != null) command.execute(); });
  }

  public void setCommand(Command command) {
    this.command = command;
  }
}
