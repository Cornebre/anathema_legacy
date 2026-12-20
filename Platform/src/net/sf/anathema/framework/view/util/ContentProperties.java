package net.sf.anathema.framework.view.util;

public class ContentProperties {

  private final String name;
  private TabVisibility visibility;

  public ContentProperties(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  public void setVisibility(TabVisibility visibility) {
    this.visibility = visibility;
  }

  /** @return the visibility control, or null if the tab is always shown. */
  public TabVisibility getVisibility() {
    return visibility;
  }
}