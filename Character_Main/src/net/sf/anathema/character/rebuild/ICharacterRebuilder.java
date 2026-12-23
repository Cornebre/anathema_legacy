package net.sf.anathema.character.rebuild;

/** Backs up the current character, changes its saved form and opens the result in its place. */
public interface ICharacterRebuilder {

  /**
   * @param spentDescription label of the experience entry that keeps the amount already spent unchanged
   * @param backupSuffix ends the name of the backup file
   */
  void rebuild(CharacterDocumentChange change, String spentDescription, String backupSuffix);
}
