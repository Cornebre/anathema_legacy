package net.sf.anathema.character.fairfolk.graces;

import net.sf.anathema.character.generic.framework.additionaltemplate.listening.DedicatedCharacterChangeAdapter;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.traits.types.GraceType;
import net.sf.anathema.character.library.intvalue.IIconToggleButtonProperties;
import net.sf.anathema.character.library.intvalue.IToggleButtonTraitView;
import net.sf.anathema.character.library.trait.IFavorableDefaultTrait;
import net.sf.anathema.character.library.trait.IModifiableCapTrait;
import net.sf.anathema.character.library.trait.favorable.FavorableState;
import net.sf.anathema.character.library.trait.favorable.IFavorableStateChangedListener;
import net.sf.anathema.character.library.trait.presenter.TraitPresenter;
import net.sf.anathema.character.presenter.FavorableTraitViewProperties;
import net.sf.anathema.lib.collection.IdentityMapping;
import net.sf.anathema.lib.control.IBooleanValueChangedListener;
import net.sf.anathema.lib.gui.Presenter;
import net.sf.anathema.lib.resources.Resources;

import static net.sf.anathema.character.presenter.FavorableTraitConfigurationPresenter.updateView;

public class GracePresenter implements Presenter {

  private final Resources resources;
  private final IGraceView view;
  private final IGraceModel model;
  private final ICharacterModelContext context;
  private final IdentityMapping<IFavorableDefaultTrait, IToggleButtonTraitView<?>> viewsByGrace = new IdentityMapping<>();

  public GracePresenter(Resources resources, IGraceView view, IGraceModel model) {
    this.resources = resources;
    this.view = view;
    this.model = model;
    this.context = model.getContext();
  }

  @Override
  public void initPresentation() {
    view.startGroup(resources.getString("Graces"));
    for (final IFavorableDefaultTrait grace : model.getAllGraces()) {
      String name = resources.getString(grace.getType().getId());
      IIconToggleButtonProperties properties = new FavorableTraitViewProperties(context.getPresentationProperties(),
              context.getBasicCharacterContext(), grace);
      final IToggleButtonTraitView<?> graceView = view.addGraceView(name, grace.getCurrentValue(), grace.getMaximalValue(),
              (IModifiableCapTrait) grace, grace.getFavorization().isCasteOrFavored(), properties);
      new TraitPresenter(grace, graceView).initPresentation();
      graceView.addButtonSelectedListener(new IBooleanValueChangedListener() {
        @Override
        public void valueChanged(boolean newValue) {
          model.setMajorGrace(grace.getType(), newValue);
        }
      });
      grace.getFavorization().addFavorableStateChangedListener(new IFavorableStateChangedListener() {
        @Override
        public void favorableStateChanged(FavorableState state) {
          updateView(graceView, state);
        }
      });
      viewsByGrace.put(grace, graceView);
      updateView(graceView, grace.getFavorization().getFavorableState());
    }
    if (model.offersInversion()) {
      view.addInversionButton(resources.getString("FairFolk.Graces.Inversion"), new Runnable() {
        @Override
        public void run() {
          model.invert();
        }
      });
    }
    context.getCharacterListening().addChangeListener(new DedicatedCharacterChangeAdapter() {
      @Override
      public void experiencedChanged(boolean experienced) {
        updateButtons();
      }

      @Override
      public void casteChanged() {
        updateButtons();
      }
    });
    context.getCharacterListening().addChangeListener(new net.sf.anathema.character.generic.framework.additionaltemplate.listening.GlobalCharacterChangeAdapter() {
      @Override
      public void characterChanged() {
        updateButtons();
      }
    });
    updateButtons();
  }

  private void updateButtons() {
    if (model.offersInversion()) {
      view.setInversionEnabled(model.canInvert());
    }
    boolean experienced = context.getBasicCharacterContext().isExperienced();
    for (IFavorableDefaultTrait grace : model.getAllGraces()) {
      boolean isHeart = grace.getType() == GraceType.Heart;
      viewsByGrace.get(grace).setButtonState(model.isMajorGrace(grace.getType()),
              !isHeart && (!experienced || model.canAddMajorInPlay(grace.getType())));
    }
  }
}
