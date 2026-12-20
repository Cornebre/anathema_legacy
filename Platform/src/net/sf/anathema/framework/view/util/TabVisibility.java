package net.sf.anathema.framework.view.util;

import net.sf.anathema.lib.control.IChangeListener;

/** Lets a content tab appear and disappear while the character is edited. */
public interface TabVisibility {

  boolean isVisible();

  void addChangeListener(IChangeListener listener);
}
