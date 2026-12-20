package net.sf.anathema.character.fairfolk.grace;

import net.sf.anathema.character.fairfolk.FairFolkCharacterType;
import net.sf.anathema.character.generic.template.ICharacterTemplate;
import net.sf.anathema.character.generic.template.abilities.GroupedTraitType;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.groups.IIdentifiedCasteTraitTypeGroup;
import net.sf.anathema.character.generic.traits.types.GraceType;
import net.sf.anathema.character.generic.traits.types.OtherTraitType;
import net.sf.anathema.character.library.trait.ITrait;
import net.sf.anathema.character.impl.model.context.CharacterListening;
import net.sf.anathema.character.impl.model.traits.RegisteredTrait;
import net.sf.anathema.character.impl.model.traits.TraitRegistrar;
import net.sf.anathema.character.impl.model.traits.creation.FavoredIncrementChecker;
import net.sf.anathema.character.library.trait.favorable.FavorableState;
import net.sf.anathema.character.library.trait.favorable.IFavorableStateChangedListener;
import net.sf.anathema.character.library.trait.favorable.IFavorableTrait;
import net.sf.anathema.character.library.trait.favorable.IIncrementChecker;
import net.sf.anathema.character.library.trait.visitor.IDefaultTrait;
import net.sf.anathema.character.model.traits.ICoreTraitConfiguration;
import net.sf.anathema.lib.control.IIntValueChangedListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Adds the Graces as favorable traits (favored = Major Grace) to every character, so charms can require them.
 * For Fair Folk a Major Grace follows the Virtue it is tied to while the character is created.
 */
@RegisteredTrait
public class GraceRegistrar implements TraitRegistrar {

  private boolean fairFolk;

  private static final String GROUP_ID = "Graces";
  private static final String HEROIC_COMMONER = "HeroicCommoner";
  private static final String COMMONER = "Commoner";

  @Override
  public void addTraits(ICoreTraitConfiguration configuration, ICharacterTemplate template) {
    this.fairFolk = isFairFolk(template);
    String subType = template.getTemplateType().getSubType().getId();
    int heart = fairFolk ? heartFor(subType) : 0;
    boolean noble = fairFolk && !(HEROIC_COMMONER.equals(subType) || COMMONER.equals(subType));
    int majorGraces = noble ? 2 : 1;
    List<GroupedTraitType> grouped = new ArrayList<>();
    for (GraceType grace : GraceType.values()) {
      grouped.add(new GroupedTraitType(grace, GROUP_ID, Collections.<String>emptyList()));
    }
    IIdentifiedCasteTraitTypeGroup[] groups = new GraceTypeGroupFactory().createTraitGroups(template.getCasteCollection(),
            grouped.toArray(new GroupedTraitType[grouped.size()]));
    IIncrementChecker checker = new FavoredIncrementChecker(majorGraces, GraceLinks.PURCHASABLE, configuration);
    configuration.addFavorableTraits(groups, checker, new GraceTemplateFactory(heart, fairFolk));
  }

  @Override
  public void initListening(ICoreTraitConfiguration configuration, final CharacterListening listening) {
    if (!fairFolk) {
      keepHeartInSyncWithEssence(configuration);
    }
    for (final GraceType grace : GraceLinks.PURCHASABLE) {
      final IFavorableTrait graceTrait = configuration.getFavorableTrait(grace);
      listening.addTraitListening(graceTrait);
      final ITraitType linked = GraceLinks.linkedTrait(grace);
      final IFavorableTrait linkedTrait = configuration.getFavorableTrait(linked);
      final Runnable sync = new Runnable() {
        @Override
        public void run() {
          synchronize(grace, graceTrait, linkedTrait);
        }
      };
      if (fairFolk) {
        linkedTrait.addCreationPointListener(new IIntValueChangedListener() {
          @Override
          public void valueChanged(int newValue) {
            sync.run();
          }
        });
      }
      graceTrait.getFavorization().addFavorableStateChangedListener(new IFavorableStateChangedListener() {
        @Override
        public void favorableStateChanged(FavorableState state) {
          if (fairFolk) {
            sync.run();
          }
          listening.fireCharacterChanged();
        }
      });
    }
  }

  /** Sentient Creation-born count as Heart 2, or Heart 3 with Essence 5+ (Fair Folk book, p. 93). */
  private void keepHeartInSyncWithEssence(ICoreTraitConfiguration configuration) {
    final IDefaultTrait heart = (IDefaultTrait) configuration.getFavorableTrait(GraceType.Heart);
    final ITrait essence = configuration.getTrait(OtherTraitType.Essence);
    updateHeart(heart, essence.getCurrentValue());
    essence.addCurrentValueListener(new IIntValueChangedListener() {
      @Override
      public void valueChanged(int newValue) {
        updateHeart(heart, newValue);
      }
    });
  }

  private void updateHeart(IDefaultTrait heart, int essence) {
    int value = CreationBornHeart.forEssence(essence);
    heart.setCreationValue(value);
    heart.setExperiencedValue(value);
  }

  private void synchronize(GraceType grace, IFavorableTrait graceTrait, IFavorableTrait linkedTrait) {
    IDefaultTrait modifiable = (IDefaultTrait) graceTrait;
    int linkedValue = ((IDefaultTrait) linkedTrait).getCreationValue();
    if (graceTrait.getFavorization().isFavored()) {
      modifiable.setCreationValue(linkedValue);
    } else if (modifiable.getCreationValue() > linkedValue) {
      modifiable.setCreationValue(linkedValue);
    }
  }

  private boolean isFairFolk(ICharacterTemplate template) {
    return FairFolkCharacterType.ID.equals(template.getTemplateType().getCharacterType().getId());
  }

  private int heartFor(String subType) {
    if (HEROIC_COMMONER.equals(subType)) {
      return 2;
    }
    if (COMMONER.equals(subType)) {
      return 1;
    }
    return 3;
  }
}
