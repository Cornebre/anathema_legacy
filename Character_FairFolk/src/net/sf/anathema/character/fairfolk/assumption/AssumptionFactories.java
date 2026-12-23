package net.sf.anathema.character.fairfolk.assumption;

import net.sf.anathema.character.generic.additionaltemplate.IAdditionalModel;
import net.sf.anathema.character.generic.framework.additionaltemplate.IAdditionalViewFactory;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.IAdditionalModelFactory;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.ICharacterModelContext;
import net.sf.anathema.character.generic.framework.additionaltemplate.persistence.IAdditionalPersister;
import net.sf.anathema.character.generic.framework.additionaltemplate.persistence.IAdditionalPersisterFactory;
import net.sf.anathema.character.generic.template.additional.IAdditionalTemplate;
import net.sf.anathema.character.generic.type.ICharacterType;
import net.sf.anathema.framework.messaging.IMessaging;
import net.sf.anathema.lib.exception.PersistenceException;
import net.sf.anathema.framework.swing.IView;
import net.sf.anathema.lib.resources.Resources;
import org.dom4j.Element;

public class AssumptionFactories {

  public static class Model implements IAdditionalModelFactory {
    @Override
    public IAdditionalModel createModel(IAdditionalTemplate template, ICharacterModelContext context) {
      return new AssumptionModel(context);
    }
  }

  public static class View implements IAdditionalViewFactory {
    @Override
    public IView createView(IAdditionalModel model, Resources resources, ICharacterType type) {
      return new AssumptionView((AssumptionModel) model, resources);
    }
  }

  public static class Persister implements IAdditionalPersisterFactory {
    @Override
    public IAdditionalPersister createPersister(IMessaging messaging) {
      return new AssumptionPersister();
    }
  }

  private static class AssumptionPersister implements IAdditionalPersister {
    @Override
    public void save(Element parent, IAdditionalModel model) {
      Element root = parent.addElement("assumptions");
      for (AssumptionForm form : ((AssumptionModel) model).getForms()) {
        Element element = root.addElement("form").addAttribute("name", form.name);
        element.addElement("notes").setText(form.notes);
        for (String id : form.charmIds) {
          element.addElement("charm").addAttribute("id", id);
        }
        for (String id : form.mutationIds) {
          element.addElement("mutation").addAttribute("id", id);
        }
      }
    }

    @Override
    public void load(Element parent, IAdditionalModel model) throws PersistenceException {
      Element root = parent.element("assumptions");
      if (root == null) {
        return;
      }
      for (Object object : root.elements("form")) {
        Element element = (Element) object;
        AssumptionForm form = new AssumptionForm();
        form.name = element.attributeValue("name", "");
        form.notes = element.elementText("notes") == null ? "" : element.elementText("notes");
        for (Object charm : element.elements("charm")) {
          form.charmIds.add(((Element) charm).attributeValue("id"));
        }
        for (Object mutation : element.elements("mutation")) {
          form.mutationIds.add(((Element) mutation).attributeValue("id"));
        }
        ((AssumptionModel) model).getForms().add(form);
      }
    }
  }
}
