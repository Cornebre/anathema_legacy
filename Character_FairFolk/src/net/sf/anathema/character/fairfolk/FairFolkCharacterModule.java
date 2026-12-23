package net.sf.anathema.character.fairfolk;

import net.sf.anathema.character.fairfolk.assumption.AssumptionFactories;
import net.sf.anathema.character.fairfolk.assumption.AssumptionTemplate;
import net.sf.anathema.character.fairfolk.stasis.StasisFactories;
import net.sf.anathema.character.fairfolk.stasis.StasisTemplate;
import net.sf.anathema.character.library.virtueflaw.persistence.DefaultVirtueFlawPersisterFactory;
import net.sf.anathema.character.fairfolk.wyld.WyldCombatFactories;
import net.sf.anathema.character.fairfolk.wyld.WyldCombatTemplate;
import net.sf.anathema.character.fairfolk.graces.GraceModelFactory;
import net.sf.anathema.character.fairfolk.graces.GracePersisterFactory;
import net.sf.anathema.character.fairfolk.graces.GraceTemplate;
import net.sf.anathema.character.fairfolk.graces.GraceViewFactory;
import net.sf.anathema.character.generic.backgrounds.IBackgroundTemplate;
import net.sf.anathema.character.generic.framework.additionaltemplate.IAdditionalViewFactory;
import net.sf.anathema.character.generic.framework.additionaltemplate.model.IAdditionalModelFactory;
import net.sf.anathema.character.generic.framework.additionaltemplate.persistence.IAdditionalPersisterFactory;
import net.sf.anathema.character.fairfolk.caste.FairFolkCaste;
import net.sf.anathema.character.generic.caste.ICasteType;
import net.sf.anathema.character.generic.impl.caste.CasteCollection;
import net.sf.anathema.character.generic.template.ITemplateType;
import net.sf.anathema.character.generic.template.TemplateType;
import net.sf.anathema.lib.util.Identifier;
import net.sf.anathema.lib.registry.IRegistry;

import java.util.HashMap;
import java.util.Map;
import net.sf.anathema.character.generic.framework.ICharacterGenerics;
import net.sf.anathema.character.generic.framework.module.CharacterModule;
import net.sf.anathema.character.generic.framework.module.CharacterTypeModule;
import net.sf.anathema.character.generic.impl.backgrounds.CharacterTypeBackgroundTemplate;
import net.sf.anathema.character.generic.type.ICharacterType;
import net.sf.anathema.lib.registry.IIdentificateRegistry;

@CharacterModule
public class FairFolkCharacterModule extends CharacterTypeModule {
  public static final ICharacterType type = new FairFolkCharacterType();
  public static final String BACKGROUND_ID_BIRTH = "RakshaBirth";
  public static final String BACKGROUND_ID_FREEHOLD = "Freehold";
  public static final String BACKGROUND_ID_GOSSAMER = "Gossamer";
  public static final String BACKGROUND_ID_RETINUE = "RakshaRetinue";
  public static final String BACKGROUND_ID_STYLE = "RakshaStyle";

  @Override
  public void registerCommonData(ICharacterGenerics characterGenerics) {
    Map<ITemplateType, ICasteType[]> templateMap = new HashMap<>();
    templateMap.put(new TemplateType(type), FairFolkCaste.nobleValues());
    templateMap.put(new TemplateType(type, new Identifier("Commoner")), FairFolkCaste.values());
    templateMap.put(new TemplateType(type, new Identifier("HeroicCommoner")), FairFolkCaste.values());
    templateMap.put(new TemplateType(type, new Identifier(FairFolkCharacterType.FAE_BLOODED)), new ICasteType[0]);
    characterGenerics.getCasteCollectionRegistry().register(type, new CasteCollection(FairFolkCaste.values(), templateMap));
  }

  @Override
  public void addAdditionalTemplateData(ICharacterGenerics characterGenerics) {
    IRegistry<String, IAdditionalModelFactory> models = characterGenerics.getAdditionalModelFactoryRegistry();
    IRegistry<String, IAdditionalViewFactory> views = characterGenerics.getAdditionalViewFactoryRegistry();
    IRegistry<String, IAdditionalPersisterFactory> persisters = characterGenerics.getAdditonalPersisterFactoryRegistry();
    models.register(GraceTemplate.ID, new GraceModelFactory());
    views.register(GraceTemplate.ID, new GraceViewFactory());
    characterGenerics.getGlobalAdditionalTemplateRegistry().add(new GraceTemplate());
    persisters.register(GraceTemplate.ID, new GracePersisterFactory());
    models.register(WyldCombatTemplate.ID, new WyldCombatFactories.Model());
    characterGenerics.getGlobalAdditionalTemplateRegistry().add(new WyldCombatTemplate());
    persisters.register(WyldCombatTemplate.ID, new WyldCombatFactories.Persister());
    models.register(AssumptionTemplate.ID, new AssumptionFactories.Model());
    views.register(AssumptionTemplate.ID, new AssumptionFactories.View());
    characterGenerics.getGlobalAdditionalTemplateRegistry().add(new AssumptionTemplate());
    persisters.register(AssumptionTemplate.ID, new AssumptionFactories.Persister());
    models.register(StasisTemplate.ID, new StasisFactories.Model());
    views.register(StasisTemplate.ID, new StasisFactories.View());
    persisters.register(StasisTemplate.ID, new DefaultVirtueFlawPersisterFactory());
  }

  @Override
  public void addBackgroundTemplates(ICharacterGenerics generics) {
    IIdentificateRegistry<IBackgroundTemplate> registry = generics.getBackgroundRegistry();
    registry.add(new CharacterTypeBackgroundTemplate(BACKGROUND_ID_BIRTH, type));
    registry.add(new CharacterTypeBackgroundTemplate(BACKGROUND_ID_FREEHOLD, type));
    registry.add(new CharacterTypeBackgroundTemplate(BACKGROUND_ID_GOSSAMER, type));
    registry.add(new CharacterTypeBackgroundTemplate(BACKGROUND_ID_RETINUE, type));
    registry.add(new CharacterTypeBackgroundTemplate(BACKGROUND_ID_STYLE, type));
  }

  @Override
  protected ICharacterType getType() {
    return type;
  }
}
