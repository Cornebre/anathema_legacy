package net.sf.anathema.character.fairfolk.stasis;

import net.sf.anathema.character.generic.framework.additionaltemplate.listening.VirtueChangeListener;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.template.additional.IAdditionalTemplate;
import net.sf.anathema.character.generic.traits.ITraitType;
import net.sf.anathema.character.generic.traits.types.VirtueType;
import net.sf.anathema.character.library.virtueflaw.model.IVirtueFlaw;
import net.sf.anathema.character.library.virtueflaw.model.VirtueFlaw;
import net.sf.anathema.character.library.virtueflaw.model.VirtueFlawModel;

import java.util.ArrayList;
import java.util.List;

/** Built like a Virtue Flaw: the root is the Virtue of the Lure, the name is the Lure, the Limit is the Stasis. */
public class StasisModel extends VirtueFlawModel {

  /** Errata: the Lure needs a Virtue of 3 or more, not necessarily the highest one. */
  private static final int MINIMUM_VIRTUE = 3;

  private final IVirtueFlaw lure;

  public StasisModel(ICharacterModelContext context, IAdditionalTemplate additionalTemplate) {
    super(context, additionalTemplate);
    this.lure = new VirtueFlaw(context) {
      @Override
      protected String getLimitString() {
        return "FairFolk.Stasis";
      }
    };
    addVirtueChangeListener(new VirtueChangeListener() {
      @Override
      public void configuredChangeOccured() {
        if (lure.getRoot() != null && !isHighEnough(lure.getRoot())) {
          lure.setRoot(null);
        }
      }
    });
  }

  @Override
  public IVirtueFlaw getVirtueFlaw() {
    return lure;
  }

  /** Always: raksha already in play before this tab existed have no Lure yet. */
  @Override
  public boolean isVirtueFlawChangable() {
    return true;
  }

  @Override
  public ITraitType[] getFlawVirtueTypes() {
    List<ITraitType> types = new ArrayList<>();
    for (VirtueType type : VirtueType.values()) {
      if (isHighEnough(type)) {
        types.add(type);
      }
    }
    return types.toArray(new ITraitType[types.size()]);
  }

  private boolean isHighEnough(ITraitType virtue) {
    return getContext().getTraitCollection().getTrait(virtue).getCurrentValue() >= MINIMUM_VIRTUE;
  }
}
