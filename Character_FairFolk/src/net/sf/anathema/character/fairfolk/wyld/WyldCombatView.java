package net.sf.anathema.character.fairfolk.wyld;

import net.sf.anathema.framework.swing.IView;

import javax.swing.JComponent;
import javax.swing.JEditorPane;
import javax.swing.JScrollPane;

/** A read-only page; the content is HTML built by the presenter. */
public class WyldCombatView implements IView {
  private final JEditorPane pane = new JEditorPane("text/html", "");
  private final JScrollPane scroll = new JScrollPane(pane);

  public WyldCombatView() {
    pane.setEditable(false);
  }

  public void setHtml(String html) {
    pane.setText(html);
    pane.setCaretPosition(0);
  }

  @Override
  public JComponent getComponent() {
    return scroll;
  }
}
