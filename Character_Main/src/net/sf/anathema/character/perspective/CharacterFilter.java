package net.sf.anathema.character.perspective;

import java.util.Locale;

/** Which characters of the list are shown. A null type or caste id means "any". */
public class CharacterFilter {

  private final String nameQuery;
  private final String typeId;
  private final String casteId;

  public CharacterFilter(String nameQuery, String typeId, String casteId) {
    this.nameQuery = normalize(nameQuery);
    this.typeId = typeId;
    this.casteId = casteId;
  }

  public boolean matches(CharacterButtonDto dto) {
    return normalize(dto.text).contains(nameQuery)
            && (typeId == null || typeId.equals(dto.typeId))
            && (casteId == null || casteId.equals(dto.casteId));
  }

  private static String normalize(String text) {
    return text == null ? "" : text.trim().toLowerCase(Locale.getDefault());
  }
}
