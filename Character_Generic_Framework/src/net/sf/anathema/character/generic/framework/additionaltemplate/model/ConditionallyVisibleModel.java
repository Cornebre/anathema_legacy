package net.sf.anathema.character.generic.framework.additionaltemplate.model;

/**
 * An additional model whose tab is only shown while {@link #isTabVisible()} holds.
 * The model announces changes of visibility through IAdditionalModel#addChangeListener.
 */
public interface ConditionallyVisibleModel {
  boolean isTabVisible();
}
