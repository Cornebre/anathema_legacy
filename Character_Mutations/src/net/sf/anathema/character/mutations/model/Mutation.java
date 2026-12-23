package net.sf.anathema.character.mutations.model;

import net.sf.anathema.character.generic.rules.IExaltedSourceBook;
import net.sf.anathema.character.library.quality.model.Quality;
import net.sf.anathema.character.library.quality.model.QualityPrerequisite;
import net.sf.anathema.character.library.quality.presenter.IQuality;
import net.sf.anathema.character.library.quality.presenter.IQualityPredicate;
import org.apache.commons.lang3.ArrayUtils;

import java.util.List;

public class Mutation extends Quality implements IMutation {

  private final IExaltedSourceBook source;
  private final Integer page;
  private final int cost;
  private int maximumCount = 1;
  private String exclusionGroup;

  public Mutation(String id, MutationType type, IExaltedSourceBook book, Integer page) {
    super(id, type);
    this.cost = mapCost(type);
    this.exclusionGroup = id;
    this.source = book;
    this.page = page;
  }

  public Mutation(String id, MutationType type) {
    this(id, type, null, null);
  }

  public Mutation(String id) {
    this(id, MutationType.Pox, null, null);
  }

  public Mutation repeatable(int maximum) {
    this.maximumCount = maximum;
    return this;
  }

  public Mutation exclusive(String group) {
    this.exclusionGroup = group;
    return this;
  }

  @Override
  public int getMaximumCount() {
    return maximumCount;
  }

  @Override
  public String getExclusionGroup() {
    return exclusionGroup;
  }

  private static int mapCost(MutationType type) {
    switch (type) {
      case Pox:
        return 1;
      case Affliction:
        return 2;
      case Blight:
        return 4;
      case Abomination:
        return 6;
      case Deformity:
        return -4;
      case Debility:
        return -2;
      case Deficiency:
        return -1;
    }
    return 0;
  }

  @Override
  public IExaltedSourceBook getSource() {
    return source;
  }

  @Override
  public Integer getPage() {
    return page;
  }

  @Override
  public void accept(IMutationVisitor visitor) {
    // Nothing to do
  }

  @Override
  public int getCost() {
    return cost;
  }

  protected final boolean isPrerequisite(IQuality gift) {
    List<IQualityPredicate> prerequisiteList = getPrerequisiteList();
    for (IQualityPredicate predicate : prerequisiteList) {
      if (predicate instanceof QualityPrerequisite) {
        IQuality[] prerequisiteQualities = ((QualityPrerequisite) predicate).getPrerequisiteQualities();
        return ArrayUtils.contains(prerequisiteQualities, gift);
      }
    }
    return false;
  }
}
