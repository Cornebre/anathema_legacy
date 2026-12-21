package net.sf.anathema.character.generic.framework.additionaltemplate.model;

/** Implemented by additional models that determine the caste of a character from their own data. */
public interface CasteSuggestingModel {

  /** @return the id of the caste the character should have, or null if there is no opinion. */
  String suggestCasteId(String currentCasteId);

  /** @return the ids of the castes that may be chosen right now, or null if every caste may be chosen. */
  java.util.Set<String> allowedCasteIds();

  /** @return the id of a caste the player explicitly asked for (also while playing), once; or null. */
  String takeRequestedCasteId();
}
