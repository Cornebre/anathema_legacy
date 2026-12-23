package net.sf.anathema.character.perspective;

import net.sf.anathema.character.perspective.model.CharacterIdentifier;
import net.sf.anathema.lib.file.RelativePath;

public class CharacterButtonDto {

  public final CharacterIdentifier identifier;
  public final String text;
  public final String details;
  public final RelativePath pathToImage;
  public final boolean isDirty;
  public final String typeId;
  public final String typeName;
  /** Null for characters without a caste. */
  public final String casteId;
  public final String casteName;

  public CharacterButtonDto(CharacterIdentifier identifier, String text, String details, RelativePath pathToImage, boolean isDirty,
                            String typeId, String typeName, String casteId, String casteName) {
    this.identifier = identifier;
    this.text = text;
    this.details = details;
    this.pathToImage = pathToImage;
    this.isDirty = isDirty;
    this.typeId = typeId;
    this.typeName = typeName;
    this.casteId = casteId;
    this.casteName = casteName;
  }
}