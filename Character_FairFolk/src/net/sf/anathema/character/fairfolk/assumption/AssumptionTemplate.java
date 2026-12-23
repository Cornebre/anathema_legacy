package net.sf.anathema.character.fairfolk.assumption;

import net.sf.anathema.character.generic.template.additional.IGlobalAdditionalTemplate;
import net.sf.anathema.lib.util.Identifier;

/** Named Assumption forms: which Assumption and Mutation Charms are worn together, and with which mutations. */
public class AssumptionTemplate extends Identifier implements IGlobalAdditionalTemplate {
  public static final String ID = "FairFolk.Assumptions.Template";

  public AssumptionTemplate() {
    super(ID);
  }
}
