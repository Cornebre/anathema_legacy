package net.sf.anathema.character.fairfolk.graces;

import net.sf.anathema.character.generic.template.additional.IGlobalAdditionalTemplate;
import net.sf.anathema.lib.util.Identifier;

/** Present on every character: the tab only shows for Fair Folk or when the Graces option is enabled. */
public class GraceTemplate extends Identifier implements IGlobalAdditionalTemplate {
  public static final String ID = "FairFolk.Graces.Template";

  public GraceTemplate() {
    super(ID);
  }
}
