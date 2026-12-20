package net.sf.anathema.character.generic.magic.charms.special;

public interface IMultiLearnableCharm extends ISpecialCharm {

  int getAbsoluteLearnLimit();
  
  int getMinimumLearnCount(LearnRangeContext learnRangeContext);

  int getMaximumLearnCount(LearnRangeContext learnRangeContext);

  /** Flat experience cost of each purchase after the first, or -1 if the normal charm cost applies. */
  default int getRepurchaseExperienceCost() {
    return -1;
  }
}