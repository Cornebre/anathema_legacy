package net.sf.anathema.character.fairfolk.graces;

import net.sf.anathema.character.fairfolk.grace.MajorGraceChecker;
import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.persistence.IAdditionalPersister;
import net.sf.anathema.character.library.trait.rules.ITraitRules;
import net.sf.anathema.character.library.trait.IFavorableDefaultTrait;
import net.sf.anathema.lib.exception.PersistenceException;
import org.dom4j.Element;

public class GracePersister implements IAdditionalPersister {

  private static final String TAG_GRACES = "graces";
  private static final String TAG_GRACE = "grace";
  private static final String ATTRIB_ID = "id";
  private static final String ATTRIB_CASTE_ABILITIES = "casteAbilities";
  private static final String ATTRIB_MAJOR = "major";
  private static final String ATTRIB_FEEDING_BASE = "creationFeeding";
  private static final String ATTRIB_FEEDING_OPENED = "openedFeeding";
  private static final String ATTRIB_CREATION = "creationValue";
  private static final String ATTRIB_EXPERIENCED = "experiencedValue";

  @Override
  public void save(Element parent, IAdditionalModel model) {
    Element graces = parent.addElement(TAG_GRACES);
    String casteAbilities = ((IGraceModel) model).getStoredCasteAbilities();
    if (casteAbilities != null) {
      graces.addAttribute(ATTRIB_CASTE_ABILITIES, casteAbilities);
    }
    for (IFavorableDefaultTrait grace : ((IGraceModel) model).getAllGraces()) {
      Element element = graces.addElement(TAG_GRACE);
      element.addAttribute(ATTRIB_ID, grace.getType().getId());
      element.addAttribute(ATTRIB_MAJOR, String.valueOf(grace.getFavorization().isFavored()));
      element.addAttribute(ATTRIB_FEEDING_BASE, String.valueOf(((IGraceModel) model).isCreationFeedingGrace(grace.getType())));
      element.addAttribute(ATTRIB_FEEDING_OPENED, String.valueOf(((IGraceModel) model).isOpenedFeedingGrace(grace.getType())));
      element.addAttribute(ATTRIB_CREATION, String.valueOf(grace.getCreationValue()));
      element.addAttribute(ATTRIB_EXPERIENCED, String.valueOf(grace.getExperiencedValue()));
    }
  }

  @Override
  public void load(Element parent, IAdditionalModel model) throws PersistenceException {
    Element graces = parent.element(TAG_GRACES);
    if (graces == null) {
      return;
    }
    IGraceModel graceModel = (IGraceModel) model;
    String casteAbilities = graces.attributeValue(ATTRIB_CASTE_ABILITIES);
    for (Object object : graces.elements(TAG_GRACE)) {
      Element element = (Element) object;
      String id = element.attributeValue(ATTRIB_ID);
      for (IFavorableDefaultTrait grace : graceModel.getAllGraces()) {
        if (grace.getType().getId().equals(id)) {
          restoreMajor(grace, Boolean.parseBoolean(element.attributeValue(ATTRIB_MAJOR)));
          grace.setCreationValue(Integer.parseInt(element.attributeValue(ATTRIB_CREATION)));
          int experiencedValue = Integer.parseInt(element.attributeValue(ATTRIB_EXPERIENCED));
          //Only in play: before that, a stored value would replace later changes made while creating
          if (experiencedValue != ITraitRules.UNEXPERIENCED && graceModel.getContext().getBasicCharacterContext().isExperienced()) {
            grace.setExperiencedValue(experiencedValue);
          }
          graceModel.restoreFeeding(grace.getType(), Boolean.parseBoolean(element.attributeValue(ATTRIB_FEEDING_BASE)),
                  Boolean.parseBoolean(element.attributeValue(ATTRIB_FEEDING_OPENED)));
        }
      }
    }
    if (casteAbilities != null) {
      graceModel.restoreCasteAbilities(casteAbilities);
    }
  }

  /** The saved state wins over the limit on Major Graces, which depends on values not yet loaded or earned in play. */
  private void restoreMajor(final IFavorableDefaultTrait grace, final boolean major) {
    MajorGraceChecker.forced(new Runnable() {
      @Override
      public void run() {
        grace.getFavorization().setFavored(major);
      }
    });
  }
}
