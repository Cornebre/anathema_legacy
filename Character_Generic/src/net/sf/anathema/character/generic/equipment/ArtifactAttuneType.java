package net.sf.anathema.character.generic.equipment;

public enum ArtifactAttuneType {
  Unattuned, PartiallyAttuned, ExpensivePartiallyAttuned, UnharmoniouslyAttuned, FullyAttuned,
  /** Attuned by someone else (a handler or lorekeeper): costs this character nothing, bonuses still apply. */
  Delegated;
  
  public boolean grantsMaterialBonuses() {
	  switch (this) {
	      case Unattuned:
	      case PartiallyAttuned:
	      case ExpensivePartiallyAttuned:
	        return false;
	      default:
	      case FullyAttuned:
	      case Delegated:
	      case UnharmoniouslyAttuned:
	        return true;
	  }
  }
}
