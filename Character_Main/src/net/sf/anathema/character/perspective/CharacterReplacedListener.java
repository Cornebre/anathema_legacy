package net.sf.anathema.character.perspective;

import net.sf.anathema.character.perspective.model.CharacterIdentifier;
import net.sf.anathema.framework.repository.IItem;

public interface CharacterReplacedListener {
  void replaced(CharacterIdentifier identifier, IItem item);
}
