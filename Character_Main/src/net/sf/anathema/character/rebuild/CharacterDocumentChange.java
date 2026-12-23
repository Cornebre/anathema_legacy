package net.sf.anathema.character.rebuild;

import org.dom4j.Element;

/** A change to the saved form of a character, applied to its Statistics element. */
public interface CharacterDocumentChange {
  void apply(Element statistics);
}
