package net.sf.anathema.character.generic.framework.additionaltemplate.model;

/** An additional model whose tab, costs, effects and sheet output exist only while a per-character option enables it. */
public interface IOptionGatedModel {

  boolean isEnabledBy(ICharacterOptions options);
}
