package net.sf.anathema.character.merits.model;

import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Loads the Merit and Flaw definitions shipped in this jar. */
public class MeritLibrary {
  public static final String RESOURCE = "data/merits/MeritsAndFlaws_ScrollOfHeroes.xml";
  private static List<MeritDefinition> definitions;

  public static synchronized List<MeritDefinition> getDefinitions() {
    if (definitions == null) {
      definitions = Collections.unmodifiableList(load());
    }
    return definitions;
  }

  public static MeritDefinition getById(String id) {
    for (MeritDefinition definition : getDefinitions()) {
      if (definition.getId().equals(id)) {
        return definition;
      }
    }
    return null;
  }

  private static List<MeritDefinition> load() {
    List<MeritDefinition> result = new ArrayList<>();
    try (InputStream stream = MeritLibrary.class.getClassLoader().getResourceAsStream(RESOURCE)) {
      if (stream == null) {
        throw new IllegalStateException("Missing resource " + RESOURCE);
      }
      Document document = new SAXReader().read(stream);
      for (Object object : document.getRootElement().elements("entry")) {
        Element element = (Element) object;
        String choiceValue = element.attributeValue("choice");
        MeritDefinition.Choice choice = choiceValue == null ? MeritDefinition.Choice.None : MeritDefinition.Choice.valueOf(choiceValue);
        MeritDefinition definition = new MeritDefinition(element.attributeValue("id"), element.attributeValue("name"),
                "Flaw".equals(element.attributeValue("kind")), element.attributeValue("category"), element.attributeValue("cost"), choice,
                "true".equals(element.attributeValue("repeatable")), element.attributeValue("effect"), element.attributeValue("require"),
                element.attributeValue("page"));
        for (Object costObject : element.elements("cost")) {
          Element cost = (Element) costObject;
          definition.addTypeCost(cost.attributeValue("type"), cost.attributeValue("value"));
        }
        result.add(definition);
      }
    } catch (Exception e) {
      throw new IllegalStateException("Could not read " + RESOURCE, e);
    }
    return result;
  }
}
