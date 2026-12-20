package net.sf.anathema.character.model.traits.essence;

import net.sf.anathema.lib.control.IChangeListener;
import net.sf.anathema.lib.util.IdentifiedInteger;

public interface IEssencePoolStrategy {

  int getFullPersonalPool();

  int getFullPeripheralPool();

  int getExtendedPersonalPool();

  int getExtendedPeripheralPool();

  int getStandardPersonalPool();

  int getStandardPeripheralPool();

  int getUnmodifiedPersonalPool();

  int getUnmodifiedPeripheralPool();

  int getOverdrivePool();

  int getOverdrivePersonalPool();

  IdentifiedInteger[] getComplexPools();

  int getComplexPoolTotal(boolean personal);

  int getAttunementExpenditures();

  void addPoolChangeListener(IChangeListener listener);
}