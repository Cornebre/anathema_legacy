package net.sf.anathema.character.fairfolk.charms;

import net.sf.anathema.character.generic.impl.traits.TraitTypeUtils;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Loads the Fair Folk charms from data/raksha/index.txt: one XML file name per line (relative to data/raksha/).
 * The data lives in the book module, next to the icons.
 */
public class RakshaCharmLibrary {

  private static final String ROOT = "data/raksha/";
  private static RakshaCharmLibrary instance;

  private final Map<String, RakshaCharm> charmsById = new LinkedHashMap<>();
  private final Set<String> groups = new LinkedHashSet<>();

  public static synchronized RakshaCharmLibrary get() {
    if (instance == null) {
      instance = new RakshaCharmLibrary();
    }
    return instance;
  }

  private RakshaCharmLibrary() {
    ClassLoader loader = RakshaCharmLibrary.class.getClassLoader();
    try (InputStream index = loader.getResourceAsStream(ROOT + "index.txt")) {
      if (index == null) {
        return;
      }
      BufferedReader reader = new BufferedReader(new InputStreamReader(index, "UTF-8"));
      String line;
      while ((line = reader.readLine()) != null) {
        line = line.trim();
        if (!line.isEmpty() && !line.startsWith("#")) {
          load(loader, line);
        }
      }
    } catch (IOException e) {
      throw new IllegalStateException("Cannot read the Fair Folk charm index", e);
    }
  }

  private void load(ClassLoader loader, String file) throws IOException {
    try (InputStream stream = loader.getResourceAsStream(ROOT + file)) {
      if (stream == null) {
        throw new IOException("Missing Fair Folk charm file " + file);
      }
      Document document = new SAXReader().read(stream);
      TraitTypeUtils traitTypes = new TraitTypeUtils();
      for (Object charmObject : document.getRootElement().elements("charm")) {
        Element element = (Element) charmObject;
        RakshaCharm charm = new RakshaCharm(element.attributeValue("id"), element.attributeValue("group"));
        Element prerequisite = element.element("prerequisite");
        if (prerequisite != null) {
          for (Object traitObject : prerequisite.elements("trait")) {
            Element trait = (Element) traitObject;
            charm.getTraitRequirements().add(new RakshaCharm.TraitRequirement(traitTypes.getTraitTypeById(trait.attributeValue("id")),
                    Integer.parseInt(trait.attributeValue("value"))));
          }
          for (Object referenceObject : prerequisite.elements("charmReference")) {
            charm.getCharmPrerequisites().add(((Element) referenceObject).attributeValue("id"));
          }
        }
        for (Object formObject : element.elements("form")) {
          Element form = (Element) formObject;
          charm.getForms().add(new RakshaCharm.Form(form.attributeValue("id"), form.attributeValue("cost"),
                  form.attributeValue("type"), form.attributeValue("duration")));
        }
        charmsById.put(charm.getId(), charm);
        groups.add(charm.getGroup());
      }
    } catch (org.dom4j.DocumentException e) {
      throw new IOException("Cannot parse Fair Folk charm file " + file, e);
    }
  }

  public RakshaCharm getCharm(String id) {
    return charmsById.get(id);
  }

  public List<RakshaCharm> getAllCharms() {
    return new ArrayList<>(charmsById.values());
  }

  public List<String> getGroups() {
    return new ArrayList<>(groups);
  }

  public List<RakshaCharm> getCharms(String group) {
    List<RakshaCharm> result = new ArrayList<>();
    for (RakshaCharm charm : charmsById.values()) {
      if (charm.getGroup().equals(group)) {
        result.add(charm);
      }
    }
    return Collections.unmodifiableList(result);
  }
}
