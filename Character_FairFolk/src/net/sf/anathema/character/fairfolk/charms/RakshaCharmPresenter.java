package net.sf.anathema.character.fairfolk.charms;

import net.sf.anathema.character.generic.framework.additionaltemplate.listening.GlobalCharacterChangeAdapter;
import net.sf.anathema.graph.nodes.IIdentifiedRegularNode;
import net.sf.anathema.graph.nodes.IRegularNode;
import net.sf.anathema.graph.nodes.NodeFactory;
import net.sf.anathema.lib.control.IChangeListener;
import net.sf.anathema.lib.gui.Presenter;
import net.sf.anathema.lib.resources.Resources;
import net.sf.anathema.platform.tree.document.visualizer.ITreePresentationProperties;
import net.sf.anathema.platform.tree.presenter.view.NodeInteractionListener;
import net.sf.anathema.platform.tree.presenter.view.NodeProperties;
import net.sf.anathema.platform.tree.presenter.view.ToolTipProperties;
import net.sf.anathema.platform.tree.util.RGBColor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Draws the raksha charms of one group as a tree, colours them by learned state and lets a click learn or forget. */
public class RakshaCharmPresenter implements Presenter {

  private static final int MAXIMUM_OPACITY = 255;
  private static final int REDUCED_OPACITY = 70;

  private final Resources resources;
  private final IRakshaCharmModel model;
  private final RakshaCharmView view;
  private final RakshaCharmLibrary library = RakshaCharmLibrary.get();
  private final List<String> shownIds = new ArrayList<>();

  public RakshaCharmPresenter(Resources resources, IRakshaCharmModel model, RakshaCharmView view) {
    this.resources = resources;
    this.model = model;
    this.view = view;
  }

  public static RakshaCharmView createView(final Resources resources) {
    final RakshaCharmLibrary library = RakshaCharmLibrary.get();
    return new RakshaCharmView(new ToolTipProperties() {
      @Override
      public String getToolTip(String nodeId) {
        RakshaCharm charm = library.getCharm(nodeId);
        return charm == null ? null : new RakshaCharmToolTip(resources).build(charm);
      }
    }, new NodeProperties() {
      @Override
      public String getNodeText(String nodeId) {
        return resources.supportsKey(nodeId) ? resources.getString(nodeId) : nodeId;
      }
    });
  }

  @Override
  public void initPresentation() {
    Map<String, String> labels = new HashMap<>();
    List<String> groups = library.getGroups();
    for (String group : groups) {
      labels.put(group, resources.getString(group));
    }
    view.addInteractionListener(new NodeInteractionListener() {
      @Override
      public void nodeSelected(String nodeId) {
        RakshaCharm charm = library.getCharm(nodeId);
        if (charm != null) {
          model.toggleLearned(charm);
        }
      }

      @Override
      public void nodeDetailsDemanded(String nodeId) {
        // nothing more to show than the tooltip
      }
    });
    view.setGroups(groups.toArray(new String[groups.size()]), new RakshaCharmView.GroupListener() {
      @Override
      public void groupSelected(String group) {
        showGroup(group);
      }
    }, labels, resources.getString("FairFolk.Charms.Help"));
    view.initGui();
    model.addLearnListener(new IChangeListener() {
      @Override
      public void changeOccurred() {
        colourCharms();
      }
    });
    model.getContext().getCharacterListening().addChangeListener(new GlobalCharacterChangeAdapter() {
      @Override
      public void characterChanged() {
        colourCharms();
      }
    });
    if (!groups.isEmpty()) {
      showGroup(groups.get(0));
    }
  }

  private void showGroup(String group) {
    if (group == null) {
      view.getCharmTreeRenderer().clearView();
      return;
    }
    List<RakshaCharm> charms = library.getCharms(group);
    Map<String, IIdentifiedRegularNode> nodes = new LinkedHashMap<>();
    for (RakshaCharm charm : charms) {
      nodes.put(charm.getId(), NodeFactory.createChildlessNode(charm.getId()));
    }
    for (RakshaCharm charm : charms) {
      for (String prerequisite : charm.getCharmPrerequisites()) {
        if (!nodes.containsKey(prerequisite)) {
          // a prerequisite from another tree: shown lowered, without links of its own
          IIdentifiedRegularNode foreign = NodeFactory.createChildlessNode(prerequisite);
          foreign.setLowerToChildren(true);
          nodes.put(prerequisite, foreign);
        }
      }
    }
    for (RakshaCharm charm : charms) {
      IIdentifiedRegularNode child = nodes.get(charm.getId());
      for (String prerequisite : charm.getCharmPrerequisites()) {
        IIdentifiedRegularNode parent = nodes.get(prerequisite);
        parent.addChild(child);
        child.addParent(parent);
      }
    }
    List<IIdentifiedRegularNode> sorted = new ArrayList<>(nodes.values());
    Collections.sort(sorted, new Comparator<IIdentifiedRegularNode>() {
      @Override
      public int compare(IIdentifiedRegularNode first, IIdentifiedRegularNode second) {
        return first.getId().compareTo(second.getId());
      }
    });
    shownIds.clear();
    for (IIdentifiedRegularNode node : sorted) {
      shownIds.add(node.getId());
    }
    view.getCharmTreeRenderer().renderTree(true, getPresentationProperties(), sorted.toArray(new IRegularNode[sorted.size()]));
    colourCharms();
  }

  private ITreePresentationProperties getPresentationProperties() {
    return model.getContext().getPresentationProperties().getCharmPresentationProperties();
  }

  private void colourCharms() {
    RGBColor learnedColor = getPresentationProperties().getColor();
    for (String id : shownIds) {
      RakshaCharm charm = library.getCharm(id);
      if (charm == null) {
        continue;
      }
      view.setCharmVisuals(id, model.isLearned(charm) ? learnedColor : RGBColor.White,
              model.isLearnable(charm) || model.isLearned(charm) ? MAXIMUM_OPACITY : REDUCED_OPACITY);
    }
  }
}
