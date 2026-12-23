package net.sf.anathema.character.rebuild;

/** An additional model that can ask for the character to be rebuilt. */
public interface IRebuildingModel {
  void setRebuilder(ICharacterRebuilder rebuilder);
}
