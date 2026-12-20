package net.sf.anathema.character.generic.framework.additionaltemplate.model;

/** Implemented by additional models that determine the caste of a character from their own data. */
public interface CasteSuggestingModel {

  /** @return the id of the caste the character should have, or null if there is no opinion. */
  String suggestCasteId(String currentCasteId);
}
