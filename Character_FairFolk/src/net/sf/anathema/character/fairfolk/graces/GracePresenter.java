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
  private final java.util.Map<GraceType, javax.swing.JCheckBox> feedingBoxes = new java.util.EnumMap<>(GraceType.class);
  private boolean updatingFeeding = false;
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
    view.setFeedingTitle(resources.getString("FairFolk.Graces.Feeding"));
    for (final IFavorableDefaultTrait grace : model.getAllGraces()) {
      if (grace.getType() == GraceType.Heart) {
        continue;
      }
      final GraceType type = (GraceType) grace.getType();
      final javax.swing.JCheckBox box = view.addFeedingBox(resources.getString(type.getId()), new Runnable() {
        @Override
        public void run() {
          if (!updatingFeeding) {
            model.setFeedingGrace(type, feedingBoxes.get(type).isSelected());
            updateButtons();
          }
        }
      });
      feedingBoxes.put(type, box);
    }
    if (model.offersCasteAbilityChoice()) {
      casteAbilityPanel = view.addCasteAbilityPanel(resources.getString("FairFolk.Graces.CasteAbilities"));
    }
    if (model.offersInversion()) {
      view.addInversionButton(resources.getString("FairFolk.Graces.Inversion"), new Runnable() {
        @Override
        public void run() {
          model.invert();
        }
      });
    }
    nobleButton = view.addNobleButton(resources.getString("FairFolk.Noble.Button"), new Runnable() {
      @Override
      public void run() {
        NobleConversion conversion = new NobleConversionDialog(resources, model).show(nobleButton);
        if (conversion != null) {
          model.getRebuilder().rebuild(conversion, resources.getString("FairFolk.Noble.SpentEntry"), "before-noble.bak");
        }
      }
    });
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

  private javax.swing.JButton nobleButton;
  private javax.swing.JPanel casteAbilityPanel;
  private java.util.List<? extends net.sf.anathema.character.generic.traits.ITraitType> shownAbilities = new java.util.ArrayList<>();
  private final java.util.Map<net.sf.anathema.character.generic.traits.ITraitType, javax.swing.JCheckBox> abilityBoxes = new java.util.LinkedHashMap<>();

  private void updateCasteAbilities() {
    if (casteAbilityPanel == null) {
      return;
    }
    final java.util.List<? extends net.sf.anathema.character.generic.traits.ITraitType> candidates = model.getCasteAbilityCandidates();
    casteAbilityPanel.setVisible(!candidates.isEmpty());
    if (!candidates.equals(shownAbilities)) {
      casteAbilityPanel.removeAll();
      abilityBoxes.clear();
      for (final net.sf.anathema.character.generic.traits.ITraitType ability : candidates) {
        final javax.swing.JCheckBox box = new javax.swing.JCheckBox(resources.getString(ability.getId()));
        box.addActionListener(new java.awt.event.ActionListener() {
          @Override
          public void actionPerformed(java.awt.event.ActionEvent e) {
            if (!updatingFeeding) {
              model.setCasteAbilityChosen(ability, box.isSelected());
              updateButtons();
            }
          }
        });
        abilityBoxes.put(ability, box);
        casteAbilityPanel.add(box);
      }
      shownAbilities = candidates;
      casteAbilityPanel.revalidate();
      casteAbilityPanel.repaint();
    }
    boolean experienced = context.getBasicCharacterContext().isExperienced();
    updatingFeeding = true;
    for (java.util.Map.Entry<net.sf.anathema.character.generic.traits.ITraitType, javax.swing.JCheckBox> entry : abilityBoxes.entrySet()) {
      boolean chosen = model.isCasteAbilityChosen(entry.getKey());
      entry.getValue().setSelected(chosen);
      entry.getValue().setEnabled(!experienced && model.canChooseCasteAbility(entry.getKey()));
    }
    updatingFeeding = false;
  }

  private void updateButtons() {
    updateCasteAbilities();
    nobleButton.setVisible(model.canBecomeNoble());
    if (model.offersInversion()) {
      view.setInversionEnabled(model.canInvert());
    }
    boolean experienced = context.getBasicCharacterContext().isExperienced();
    updatingFeeding = true;
    for (java.util.Map.Entry<GraceType, javax.swing.JCheckBox> entry : feedingBoxes.entrySet()) {
      GraceType type = entry.getKey();
      entry.getValue().setSelected(model.isFeedingGrace(type));
      entry.getValue().setEnabled(experienced && !model.isCreationFeedingGrace(type)
              && (model.isOpenedFeedingGrace(type) || model.canAddFeedingGrace(type)));
    }
    updatingFeeding = false;
    for (IFavorableDefaultTrait grace : model.getAllGraces()) {
      boolean isHeart = grace.getType() == GraceType.Heart;
      viewsByGrace.get(grace).setButtonState(model.isMajorGrace(grace.getType()),
              !isHeart && (!experienced || model.canAddMajorInPlay(grace.getType())));
    }
  }
}
