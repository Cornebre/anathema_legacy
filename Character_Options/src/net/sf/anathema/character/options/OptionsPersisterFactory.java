package net.sf.anathema.character.options;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.persistence.IAdditionalPersister;
import net.sf.anathema.character.generic.framework.additionaltemplate.persistence.IAdditionalPersisterFactory;
import net.sf.anathema.framework.messaging.IMessaging;
import net.sf.anathema.lib.exception.PersistenceException;
import org.dom4j.Element;

public class OptionsPersisterFactory implements IAdditionalPersisterFactory {
  private static final String TAG_OPTIONS = "Options";
  private static final String ATTRIB_MAX_OVERDRIVE = "maximumOverdrive";
  private static final String ATTRIB_MAX_BACKGROUND = "maximumBackgroundLevel";
  private static final String ATTRIB_FIRST_ATTRIBUTE_DOT = "firstAttributeDotCost";
  private static final String ATTRIB_MERITS = "meritsFlawsEnabled";
  private static final String ATTRIB_MUTATIONS = "mutationsEnabled";
  private static final String ATTRIB_GRACES = "gracesEnabled";
  private static final String ATTRIB_FAIR_FOLK_CHARMS = "fairFolkCharmsAllowed";
  private static final String ATTRIB_FAIR_FOLK_COST = "fairFolkCharmCost";
  private static final String ATTRIB_GRACE_LOCK = "majorGraceLocked";

  @Override
  public IAdditionalPersister createPersister(IMessaging messaging) {
    return new IAdditionalPersister() {
      @Override
      public void save(Element parent, IAdditionalModel model) {
        OptionsModel options = (OptionsModel) model;
        Element element = parent.addElement(TAG_OPTIONS);
        element.addAttribute(ATTRIB_MAX_OVERDRIVE, String.valueOf(options.getMaximumOverdrive()));
        element.addAttribute(ATTRIB_MAX_BACKGROUND, String.valueOf(options.getMaximumBackgroundLevel()));
        element.addAttribute(ATTRIB_FIRST_ATTRIBUTE_DOT, String.valueOf(options.getFirstAttributeDotCost()));
        element.addAttribute(ATTRIB_MERITS, String.valueOf(options.isMeritsFlawsEnabled()));
        element.addAttribute(ATTRIB_MUTATIONS, String.valueOf(options.isMutationsEnabled()));
        element.addAttribute(ATTRIB_GRACES, String.valueOf(options.isGracesEnabled()));
        element.addAttribute(ATTRIB_FAIR_FOLK_CHARMS, String.valueOf(options.isFairFolkCharmsChosen()));
        element.addAttribute(ATTRIB_FAIR_FOLK_COST, String.valueOf(options.isFairFolkCharmCostChosen()));
        element.addAttribute(ATTRIB_GRACE_LOCK, String.valueOf(options.isMajorGraceLocked()));
      }

      @Override
      public void load(Element parent, IAdditionalModel model) throws PersistenceException {
        Element element = parent.element(TAG_OPTIONS);
        if (element == null) {
          return;
        }
        OptionsModel options = (OptionsModel) model;
        options.setMaximumOverdrive(read(element, ATTRIB_MAX_OVERDRIVE, options.getMaximumOverdrive()));
        options.setMaximumBackgroundLevel(read(element, ATTRIB_MAX_BACKGROUND, options.getMaximumBackgroundLevel()));
        options.setFirstAttributeDotCost(read(element, ATTRIB_FIRST_ATTRIBUTE_DOT, options.getFirstAttributeDotCost()));
        options.setMeritsFlawsEnabled(Boolean.parseBoolean(element.attributeValue(ATTRIB_MERITS)));
        String mutations = element.attributeValue(ATTRIB_MUTATIONS);
        //Absent in older files: saved mutations, which are loaded first, have then switched the option on
        options.setMutationsEnabled(mutations == null ? options.isMutationsEnabled() : Boolean.parseBoolean(mutations));
        options.setGracesEnabled(Boolean.parseBoolean(element.attributeValue(ATTRIB_GRACES)));
        options.setFairFolkCharmsChosen(Boolean.parseBoolean(element.attributeValue(ATTRIB_FAIR_FOLK_CHARMS)));
        options.setFairFolkCharmCostChosen(Boolean.parseBoolean(element.attributeValue(ATTRIB_FAIR_FOLK_COST)));
        String locked = element.attributeValue(ATTRIB_GRACE_LOCK);
        options.setMajorGraceLocked(locked == null ? options.isMajorGraceLocked() : Boolean.parseBoolean(locked));
      }

      private int read(Element element, String attribute, int fallback) {
        String value = element.attributeValue(attribute);
        if (value == null) {
          return fallback;
        }
        try {
          return Integer.parseInt(value);
        } catch (NumberFormatException e) {
          return fallback;
        }
      }
    };
  }
}
