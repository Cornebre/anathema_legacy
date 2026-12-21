package net.sf.anathema.character.fairfolk.charms;

import net.sf.anathema.lib.resources.Resources;

/** The tooltip of a raksha charm: both forms with their own cost, type and duration, then the prerequisites. */
class RakshaCharmToolTip {

  private final Resources resources;

  RakshaCharmToolTip(Resources resources) {
    this.resources = resources;
  }

  String build(RakshaCharm charm) {
    StringBuilder html = new StringBuilder("<html><body><b>").append(text(charm.getId())).append("</b><br>");
    for (RakshaCharm.Form form : charm.getForms()) {
      html.append("<br><i>").append(text("CharmForm." + form.id, form.id)).append("</i><br>");
      html.append(text("CharmTreeView.ToolTip.Cost")).append(": ").append(form.cost).append("<br>");
      html.append(text("CharmTreeView.ToolTip.Type")).append(": ").append(form.type).append("<br>");
      html.append(text("CharmTreeView.ToolTip.Duration")).append(": ").append(form.duration).append("<br>");
    }
    html.append("<br>").append(text("FairFolk.Charms.ToolTip.Prerequisites")).append(": ");
    boolean first = true;
    for (RakshaCharm.TraitRequirement requirement : charm.getTraitRequirements()) {
      html.append(first ? "" : ", ").append(text(requirement.trait.getId())).append(' ').append(requirement.value);
      first = false;
    }
    for (String prerequisite : charm.getCharmPrerequisites()) {
      html.append(first ? "" : ", ").append(text(prerequisite));
      first = false;
    }
    String description = charm.getId() + ".Description";
    if (resources.supportsKey(description)) {
      html.append("<br><br>").append(resources.getString(description));
    }
    return html.append("</body></html>").toString();
  }

  private String text(String key) {
    return text(key, key);
  }

  private String text(String key, String fallback) {
    return resources.supportsKey(key) ? resources.getString(key) : fallback;
  }
}
