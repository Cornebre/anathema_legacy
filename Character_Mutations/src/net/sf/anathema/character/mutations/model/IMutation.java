package net.sf.anathema.character.mutations.model;

import net.sf.anathema.character.generic.rules.IExaltedSourceBook;
import net.sf.anathema.character.library.quality.presenter.IQuality;

public interface IMutation extends IQuality {

  void accept(IMutationVisitor visitor);

  IExaltedSourceBook getSource();

  Integer getPage();

  int getCost();

  /** How often this mutation may be selected. */
  int getMaximumCount();

  /** Only one mutation of a group may be selected, such as one level of a variable mutation. */
  String getExclusionGroup();

  /** Whether a being of this template sub type may take the mutation. */
  boolean isAllowedFor(String subType);

  /** Whether only some kinds of beings may take the mutation. */
  boolean isRestricted();
}
