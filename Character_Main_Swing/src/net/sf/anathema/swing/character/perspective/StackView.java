package net.sf.anathema.swing.character.perspective;

import net.sf.anathema.character.perspective.model.CharacterIdentifier;
import net.sf.anathema.framework.swing.IView;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.util.HashMap;
import java.util.Map;

public class StackView implements IView {

  private final Map<String, JComponent> components = new HashMap<>();
  private final CardLayout stack = new CardLayout();
  private final JPanel viewPanel = new JPanel(stack);

  public void showView(CharacterIdentifier identifier) {
    stack.show(viewPanel, identifier.getId());
  }

  public void removeView(CharacterIdentifier identifier) {
    JComponent component = components.remove(identifier.getId());
    if (component != null) {
      viewPanel.remove(component);
    }
  }

  public void addView(CharacterIdentifier identifier, IView view) {
    JComponent component = view.getComponent();
    components.put(identifier.getId(), component);
    viewPanel.add(component, identifier.getId());
    viewPanel.revalidate();
    viewPanel.repaint();
  }

  @Override
  public JComponent getComponent() {
    return viewPanel;
  }
}
