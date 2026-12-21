package net.sf.anathema.character.fairfolk.wyld;

import net.sf.anathema.character.generic.framework.additionaltemplate.listening.GlobalCharacterChangeAdapter;
import net.sf.anathema.character.generic.magic.ICharm;
import net.sf.anathema.character.generic.magic.IDreamingForm;
import net.sf.anathema.lib.gui.Presenter;
import net.sf.anathema.lib.resources.Resources;

/** Fills the Wyld combat page and keeps it in step with the character. */
public class WyldCombatPresenter implements Presenter {

  private final Resources resources;
  private final IWyldCombatModel model;
  private final WyldCombatView view;

  public WyldCombatPresenter(Resources resources, IWyldCombatModel model, WyldCombatView view) {
    this.resources = resources;
    this.model = model;
    this.view = view;
  }

  @Override
  public void initPresentation() {
    refresh();
    model.getContext().getCharacterListening().addChangeListener(new GlobalCharacterChangeAdapter() {
      @Override
      public void characterChanged() {
        refresh();
      }
    });
  }

  private void refresh() {
    StringBuilder html = new StringBuilder("<html><body style='font-family:sans-serif'>");
    html.append("<h3>").append(text("FairFolk.Wyld.Attacks")).append("</h3><table border='0' cellpadding='3'>");
    html.append("<tr><th align='left'>").append(text("FairFolk.Wyld.Grace")).append("</th><th>")
            .append(text("FairFolk.Wyld.AttackPool")).append("</th><th>").append(text("FairFolk.Wyld.DV")).append("</th></tr>");
    for (ShapingGrace grace : ShapingGrace.values()) {
      html.append("<tr><td>").append(text(grace.name())).append("</td><td align='center'>")
              .append(grace.canAttack() ? String.valueOf(model.getShapingPool(grace)) : "-").append("</td><td align='center'>")
              .append(model.getShapingDefence(grace)).append("</td></tr>");
    }
    html.append("</table><p><i>").append(text("FairFolk.Wyld.WeaponNote")).append("</i></p>");
    html.append("<h3>").append(text("FairFolk.Wyld.Dreaming")).append("</h3>");
    if (model.getCharmsWithDreamingForm().isEmpty()) {
      html.append("<p>").append(text("FairFolk.Wyld.NoDreaming")).append("</p>");
    } else {
      html.append("<table border='0' cellpadding='3'><tr><th align='left'>").append(text("FairFolk.Wyld.Charm")).append("</th><th>")
              .append(text("FairFolk.Wyld.Cost")).append("</th><th>").append(text("FairFolk.Wyld.Type")).append("</th><th>")
              .append(text("FairFolk.Wyld.Duration")).append("</th></tr>");
      for (ICharm charm : model.getCharmsWithDreamingForm()) {
        IDreamingForm form = charm.getDreamingForm();
        html.append("<tr><td>").append(text(charm.getId())).append("</td><td>").append(form.getCost()).append("</td><td>")
                .append(form.getType()).append("</td><td>").append(form.getDuration()).append("</td></tr>");
      }
      html.append("</table>");
    }
    view.setHtml(html.append("</body></html>").toString());
  }

  private String text(String key) {
    return resources.supportsKey(key) ? resources.getString(key) : key;
  }
}
