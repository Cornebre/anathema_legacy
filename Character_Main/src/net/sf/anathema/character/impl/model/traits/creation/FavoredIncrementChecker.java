package net.sf.anathema.character.impl.model.traits.creation;

import net.sf.anathema.character.generic.additionaltemplate.ModelBonuses;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.template.ICharacterTemplate;
import net.sf.anathema.character.generic.template.abilities.GroupedTraitType;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.library.trait.favorable.IFavorableTrait;
import net.sf.anathema.character.library.trait.favorable.IIncrementChecker;
import net.sf.anathema.character.model.traits.ICoreTraitConfiguration;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;

public class FavoredIncrementChecker implements IIncrementChecker {

  private static boolean forced = false;
  private final int maxFavoredCount;
  private final IntSupplier extraFavoredCount;
  private final ICoreTraitConfiguration traitConfiguration;
  private final ITraitType[] traitTypes;

  public static IIncrementChecker createFavoredAbilityIncrementChecker(ICharacterTemplate template, ICoreTraitConfiguration traitConfiguration,
                                                                       ICharacterModelContext context) {
    int maxFavoredAbilityCount = template.getCreationPoints().getAbilityCreationPoints().getFavorableTraitCount();
    List<ITraitType> abilityTypes = new ArrayList<>();
    for (GroupedTraitType traitType : template.getAbilityGroups()) {
      abilityTypes.add(traitType.getTraitType());
    }
    return new FavoredIncrementChecker(maxFavoredAbilityCount, abilityTypes.toArray(new ITraitType[abilityTypes.size()]), traitConfiguration,
            () -> ModelBonuses.get(context.getAdditionalModel(ModelBonuses.MERITS_AND_FLAWS), ModelBonuses.EXTRA_FAVORED_ABILITIES));
  }

  public static IIncrementChecker createFavoredAttributeIncrementChecker(ICharacterTemplate template, ICoreTraitConfiguration traitConfiguration) {
    int maxFavoredAttributeCount = template.getCreationPoints().getAttributeCreationPoints().getFavorableTraitCount();
    List<ITraitType> attributeTypes = new ArrayList<>();
    for (GroupedTraitType traitType : template.getAttributeGroups()) {
      attributeTypes.add(traitType.getTraitType());
    }
    return new FavoredIncrementChecker(maxFavoredAttributeCount, attributeTypes.toArray(new ITraitType[attributeTypes.size()]), traitConfiguration);
  }

  /** Runs the task without the limit: a saved state wins over it, as what raises the limit is loaded later. */
  public static void forced(Runnable task) {
    forced = true;
    try {
      task.run();
    } finally {
      forced = false;
    }
  }

  public FavoredIncrementChecker(int maxFavoredCount, ITraitType[] traitTypes, ICoreTraitConfiguration traitConfiguration) {
    this(maxFavoredCount, traitTypes, traitConfiguration, () -> 0);
  }

  private FavoredIncrementChecker(int maxFavoredCount, ITraitType[] traitTypes, ICoreTraitConfiguration traitConfiguration,
                                  IntSupplier extraFavoredCount) {
    this.maxFavoredCount = maxFavoredCount;
    this.extraFavoredCount = extraFavoredCount;
    this.traitTypes = traitTypes;
    this.traitConfiguration = traitConfiguration;
  }

  @Override
  public boolean isValidIncrement(int increment) {
    if (forced) {
      return true;
    }
    int count = 0;
    for (IFavorableTrait trait : getAllTraits()) {
      if (trait.getFavorization().isFavored()) {
        count++;
      }
    }
    return count + increment <= maxFavoredCount + extraFavoredCount.getAsInt();
  }

  private IFavorableTrait[] getAllTraits() {
    return traitConfiguration.getFavorableTraits(traitTypes);
  }
}