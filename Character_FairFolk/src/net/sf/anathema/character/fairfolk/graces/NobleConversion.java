package net.sf.anathema.character.fairfolk.graces;

import net.sf.anathema.character.generic.template.TemplateType;
import net.sf.anathema.character.rebuild.CharacterDocumentChange;
import net.sf.anathema.character.library.trait.rules.ITraitRules;
import org.dom4j.Element;

import java.util.List;

/**
 * Turns the saved form of a commoner raksha into a noble. Everything bought with experience becomes part of the
 * character's starting values, so that noble prices do not apply to it.
 */
class NobleConversion implements CharacterDocumentChange {

  private static final int ATTRIBUTE_BONUS = 3;
  private static final int NOBLE_ESSENCE = 2;
  private static final int NOBLE_HEART = 3;
  private static final int CASTE_DOTS = 1;
  private static final int FAVORED_DOTS = 2;
  private static final String CREATION = "creationValue";
  private static final String EXPERIENCED = "experiencedValue";

  private final String caste;
  private final List<String> majorGraces;
  private final List<String> casteAbilities;
  private final List<String> favoredAbilities;

  NobleConversion(String caste, List<String> majorGraces, List<String> casteAbilities, List<String> favoredAbilities) {
    this.caste = caste;
    this.majorGraces = majorGraces;
    this.casteAbilities = casteAbilities;
    this.favoredAbilities = favoredAbilities;
  }

  @Override
  public void apply(Element statistics) {
    keepExperiencedValues(statistics);
    statistics.element("CharacterType").addAttribute("subtype", TemplateType.DEFAULT_SUB_TYPE.getId());
    statistics.element("CharacterConcept").element("Caste").addAttribute("type", caste);
    raiseAttributes(statistics.element("Attributes"));
    raiseTo(statistics.element("Essence"), NOBLE_ESSENCE);
    favorAbilities(statistics.element("Abilities"));
    changeGraces(statistics);
  }

  private void keepExperiencedValues(Element element) {
    int experienced = Integer.parseInt(element.attributeValue(EXPERIENCED, String.valueOf(ITraitRules.UNEXPERIENCED)));
    if (experienced != ITraitRules.UNEXPERIENCED) {
      element.addAttribute(CREATION, String.valueOf(experienced));
      //the Grace persister expects the attribute
      element.addAttribute(EXPERIENCED, "grace".equals(element.getName()) ? String.valueOf(ITraitRules.UNEXPERIENCED) : null);
    }
    if (element.attribute("experienceLearned") != null) {
      element.addAttribute("experienceLearned", "false");
    }
    for (Object child : element.elements()) {
      keepExperiencedValues((Element) child);
    }
  }

  private void raiseAttributes(Element attributes) {
    for (Object group : attributes.elements()) {
      for (Object object : ((Element) group).elements()) {
        Element attribute = (Element) object;
        attribute.addAttribute(CREATION, String.valueOf(Integer.parseInt(attribute.attributeValue(CREATION)) + ATTRIBUTE_BONUS));
      }
    }
  }

  private void raiseTo(Element trait, int minimum) {
    if (Integer.parseInt(trait.attributeValue(CREATION)) < minimum) {
      trait.addAttribute(CREATION, String.valueOf(minimum));
    }
  }

  private void favorAbilities(Element abilities) {
    for (Object object : abilities.elements()) {
      Element ability = (Element) object;
      boolean isFavored = favoredAbilities.contains(ability.getName());
      ability.addAttribute("favored", isFavored ? "true" : null);
      //a noble's free dots, so that they are not counted as bought; Craft keeps its values per sub-trait
      if (ability.attribute(CREATION) != null && (isFavored || casteAbilities.contains(ability.getName()))) {
        raiseTo(ability, isFavored ? FAVORED_DOTS : CASTE_DOTS);
      }
    }
  }

  private void changeGraces(Element statistics) {
    Element graces = (Element) statistics.selectSingleNode(".//graces");
    StringBuilder abilities = new StringBuilder();
    for (String ability : casteAbilities) {
      abilities.append(abilities.length() == 0 ? "" : ",").append(ability);
    }
    graces.addAttribute("casteAbilities", abilities.toString());
    for (Object object : graces.elements("grace")) {
      Element grace = (Element) object;
      String id = grace.attributeValue("id");
      boolean major = majorGraces.contains(id);
      grace.addAttribute("major", String.valueOf(major));
      grace.addAttribute("creationFeeding", String.valueOf(major));
      if (major) {
        grace.addAttribute("openedFeeding", "false");
      }
      if ("Heart".equals(id)) {
        raiseTo(grace, NOBLE_HEART);
      }
    }
  }
}
