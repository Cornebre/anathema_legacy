package net.sf.anathema.character.fairfolk.assumption;

import java.util.LinkedHashSet;
import java.util.Set;

public class AssumptionForm {
  public String name = "";
  public String notes = "";
  public final Set<String> charmIds = new LinkedHashSet<>();
  public final Set<String> mutationIds = new LinkedHashSet<>();

  @Override
  public String toString() {
    return name.isEmpty() ? "?" : name;
  }
}
