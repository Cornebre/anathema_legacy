package net.sf.anathema.character.fairfolk.grace;

import net.sf.anathema.character.generic.caste.ICasteCollection;
import net.sf.anathema.character.impl.model.traits.creation.AbstractTraitTypeGroupFactory;
import net.sf.anathema.lib.util.Identified;
import net.sf.anathema.lib.util.Identifier;

public class GraceTypeGroupFactory extends AbstractTraitTypeGroupFactory {

  @Override
  protected Identified getGroupIdentifier(ICasteCollection casteCollection, String groupId) {
    return new Identifier(groupId);
  }
}
