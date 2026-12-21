package net.sf.anathema.character.fairfolk.charms;

import net.sf.anathema.character.generic.template.additional.IGlobalAdditionalTemplate;
import net.sf.anathema.lib.util.Identifier;

/** Present on every character, like the Graces: Creation-born can learn raksha charms too. */
public class RakshaCharmTemplate extends Identifier implements IGlobalAdditionalTemplate {
  public static final String ID = "FairFolk.Charms.Template";

  public RakshaCharmTemplate() {
    super(ID);
  }
}
