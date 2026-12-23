package net.sf.anathema.character.generic.framework.additionaltemplate.model;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;

/** Null-safe access to the options of a character; defaults apply if the Options model is missing. */
public final class CharacterOptions {
  public static final String TEMPLATE_ID = "Options";

  private CharacterOptions() {
  }

  public static int maximumOverdrive(ICharacterModelContext context) {
    ICharacterOptions options = find(context);
    return options == null ? ICharacterOptions.DEFAULT_MAXIMUM_OVERDRIVE : options.getMaximumOverdrive();
  }

  public static int maximumBackgroundLevel(ICharacterModelContext context) {
    ICharacterOptions options = find(context);
    return options == null ? ICharacterOptions.DEFAULT_MAXIMUM_BACKGROUND_LEVEL : options.getMaximumBackgroundLevel();
  }

  public static boolean meritsFlawsEnabled(ICharacterModelContext context) {
    ICharacterOptions options = find(context);
    return options != null && options.isMeritsFlawsEnabled();
  }

  public static boolean mutationsEnabled(ICharacterModelContext context) {
    ICharacterOptions options = find(context);
    return options != null && options.isMutationsEnabled();
  }

  /** For characters saved before the option existed, whose mutations were always shown. */
  public static void enableMutations(ICharacterModelContext context) {
    ICharacterOptions options = find(context);
    if (options != null) {
      options.setMutationsEnabled(true);
    }
  }

  /** Same lookup for code that only has an IGenericCharacter's additional models. */
  public static ICharacterOptions of(IAdditionalModel model) {
    return model instanceof ICharacterOptions ? (ICharacterOptions) model : null;
  }

  public static boolean gracesEnabled(ICharacterModelContext context) {
    ICharacterOptions options = find(context);
    return options != null && options.isGracesEnabled();
  }

  public static boolean fairFolkCharmsAllowed(ICharacterModelContext context) {
    ICharacterOptions options = find(context);
    return options != null && options.isFairFolkCharmsAllowed();
  }

  public static boolean majorGraceLocked(ICharacterModelContext context) {
    ICharacterOptions options = find(context);
    return options == null ? ICharacterOptions.DEFAULT_MAJOR_GRACE_LOCKED : options.isMajorGraceLocked();
  }

  /** @return the options model, or null if the character has none. */
  public static IAdditionalModel model(ICharacterModelContext context) {
    return context.getAdditionalModel(TEMPLATE_ID);
  }

  private static ICharacterOptions find(ICharacterModelContext context) {
    IAdditionalModel model = context.getAdditionalModel(TEMPLATE_ID);
    return model instanceof ICharacterOptions ? (ICharacterOptions) model : null;
  }
}
