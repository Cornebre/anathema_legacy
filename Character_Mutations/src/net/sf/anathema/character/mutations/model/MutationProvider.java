package net.sf.anathema.character.mutations.model;

import net.sf.anathema.character.generic.impl.rules.SourceBook;
import net.sf.anathema.character.generic.rules.IExaltedSourceBook;

import java.util.ArrayList;
import java.util.List;

import static com.google.common.collect.Lists.newArrayList;
import static net.sf.anathema.character.mutations.model.MutationType.Abomination;
import static net.sf.anathema.character.mutations.model.MutationType.Affliction;
import static net.sf.anathema.character.mutations.model.MutationType.Blight;
import static net.sf.anathema.character.mutations.model.MutationType.Debility;
import static net.sf.anathema.character.mutations.model.MutationType.Deficiency;
import static net.sf.anathema.character.mutations.model.MutationType.Deformity;
import static net.sf.anathema.character.mutations.model.MutationType.Pox;

public class MutationProvider {

  public static final IExaltedSourceBook Infernals = new SourceBook("Infernals");
  public static final IExaltedSourceBook CompassEast = new SourceBook("CompassEast");
  public static final IExaltedSourceBook CompassWest = new SourceBook("CompassWest");
  public static final IExaltedSourceBook CompassWyld = new SourceBook("CompassWyld");
  public static final IExaltedSourceBook LandsOfCreation = new SourceBook("LandsOfCreation");
  public static final IExaltedSourceBook Lunars2nd = new SourceBook("Lunars2nd");
  public static final IExaltedSourceBook ScrollHeroes = new SourceBook("ScrollHeroes");
  public static final IExaltedSourceBook SecondEdition = new SourceBook("SecondEdition");

  /* Template sub types, for mutations of the Scroll of Heroes. The app has no Fae-Blooded yet. */
  private static final String GOD_BLOODED = "GodBlooded";
  private static final String DEMON_BLOODED = "DemonBlooded";
  private static final String GHOST_BLOODED = "GhostBlooded";
  private static final String FAE_BLOODED = "FaeBlooded";
  private static final String HALF_ABYSSAL = "HalfCasteAbyssal";
  private static final String HALF_LUNAR = "HalfCasteLunar";
  private static final String HALF_SIDEREAL = "HalfCasteSidereal";
  private static final String HALF_SOLAR = "HalfCasteSolar";

  public static IMutation[] getMutations(IMutationRules rules) {
    List<IMutation> mutations = newArrayList();
    mutations.addAll(getSecondEditionMutations());
    List<IMutation> toRemove = new ArrayList<>();
    for (IMutation mutation : mutations) {
      if (!rules.acceptMutation(mutation)) {
        toRemove.add(mutation);
      }
    }
    mutations.removeAll(toRemove);
    return mutations.toArray(new IMutation[mutations.size()]);
  }

  private static List<IMutation> getSecondEditionMutations() {
    Mutations mutations = new Mutations();
    addPoxes(mutations);
    addAfflictions(mutations);
    addBlights(mutations);
    addAbominations(mutations);
    addDeficiencies(mutations);
    addDebilities(mutations);
    addDeformities(mutations);
    addScrollOfHeroes(mutations);
    return mutations.asList();
  }

  /** God-Blooded mutations (pages = printed page numbers); those already in other books are not repeated. */
  private static void addScrollOfHeroes(Mutations mutations) {
    mutations.add("AttributeReallocation", Pox, ScrollHeroes, 130).repeatable(Integer.MAX_VALUE);
    mutations.add("DeceptiveFrailty", Pox, ScrollHeroes, 131);
    mutations.add("DynasticInheritance", Pox, ScrollHeroes, 131);
    mutations.add("FetterSense", Pox, ScrollHeroes, 131).only(GHOST_BLOODED, HALF_ABYSSAL);
    mutations.add("NightEyes", Pox, ScrollHeroes, 131);
    mutations.add("StoneHands", Pox, ScrollHeroes, 131);
    mutations.add("EssenceAbundancePox", Pox, ScrollHeroes, 136).exclusive("EssenceAbundance");
    mutations.add("SupernaturalQuicknessPox", Pox, ScrollHeroes, 136).exclusive("SupernaturalQuickness");
    mutations.add("SupernaturalFortitudePox", Pox, ScrollHeroes, 136).exclusive("SupernaturalFortitude");
    mutations.add("BeastSpeak", Affliction, ScrollHeroes, 131);
    mutations.add("BreedTrue", Affliction, ScrollHeroes, 131);
    mutations.add("Deathsight", Affliction, ScrollHeroes, 132).only(GHOST_BLOODED, HALF_ABYSSAL);
    mutations.add("HereditaryPosition", Affliction, ScrollHeroes, 132);
    mutations.add("MaterialResonance", Affliction, ScrollHeroes, 133).only(HALF_ABYSSAL, HALF_LUNAR, HALF_SIDEREAL, HALF_SOLAR);
    mutations.add("NaturalExorcist", Affliction, ScrollHeroes, 133).repeatable(3);
    mutations.add("EssenceAbundanceAffliction", Affliction, ScrollHeroes, 136).exclusive("EssenceAbundance");
    mutations.add("SupernaturalQuicknessAffliction", Affliction, ScrollHeroes, 136).exclusive("SupernaturalQuickness");
    mutations.add("SupernaturalFortitudeAffliction", Affliction, ScrollHeroes, 136).exclusive("SupernaturalFortitude");
    mutations.add("CasteAffinity", Blight, ScrollHeroes, 133).only(HALF_ABYSSAL, HALF_LUNAR, HALF_SIDEREAL, HALF_SOLAR);
    mutations.add("ChildOfTheWaters", Blight, ScrollHeroes, 133);
    mutations.add("Deathwalker", Blight, ScrollHeroes, 133).only(GHOST_BLOODED, HALF_ABYSSAL);
    mutations.add("ElementalPuissance", Blight, ScrollHeroes, 133).only(GOD_BLOODED, DEMON_BLOODED, GHOST_BLOODED, FAE_BLOODED, HALF_ABYSSAL);
    mutations.add("GodBloodedProdigy", Blight, ScrollHeroes, 134).repeatable(4);
    mutations.add("HealingFactor", Blight, ScrollHeroes, 134);
    mutations.add("Immortality", Blight, ScrollHeroes, 134);
    mutations.add("PossessionImmunity", Blight, ScrollHeroes, 134);
    mutations.add("SpiritShift", Blight, ScrollHeroes, 134).only(GOD_BLOODED, DEMON_BLOODED, GHOST_BLOODED, FAE_BLOODED);
    mutations.add("EssenceAbundanceBlight", Blight, ScrollHeroes, 136).exclusive("EssenceAbundance");
    mutations.add("SupernaturalQuicknessBlight", Blight, ScrollHeroes, 136).exclusive("SupernaturalQuickness");
    mutations.add("SupernaturalFortitudeBlight", Blight, ScrollHeroes, 136).exclusive("SupernaturalFortitude");
    mutations.add("ElementalRejuvenation", Abomination, ScrollHeroes, 134).only(GOD_BLOODED);
    mutations.add("EssenceAttack", Abomination, ScrollHeroes, 134);
    mutations.add("GodBody", Abomination, ScrollHeroes, 135).repeatable(Integer.MAX_VALUE);
    mutations.add("GreatMien", Abomination, ScrollHeroes, 135);
    mutations.add("NaturalImmunity", Abomination, ScrollHeroes, 135).only(GOD_BLOODED, GHOST_BLOODED, DEMON_BLOODED, HALF_ABYSSAL);
    mutations.add("PerfectHealingFactor", Abomination, ScrollHeroes, 136);
    mutations.add("WyldWalk", Abomination, ScrollHeroes, 136).only(FAE_BLOODED);
    mutations.add("WyldWard", Abomination, ScrollHeroes, 136).only(FAE_BLOODED);
    mutations.add("EssenceAbundanceAbomination", Abomination, ScrollHeroes, 136).exclusive("EssenceAbundance");
    mutations.add("SupernaturalQuicknessAbomination", Abomination, ScrollHeroes, 136).exclusive("SupernaturalQuickness");
    mutations.add("SupernaturalFortitudeAbomination", Abomination, ScrollHeroes, 136).exclusive("SupernaturalFortitude");
    mutations.add("LimitedManifestation", Deficiency, ScrollHeroes, 136).repeatable(Integer.MAX_VALUE);
    mutations.add("TooPerfect", Deficiency, ScrollHeroes, 137);
    mutations.add("TwistedSense", Deficiency, ScrollHeroes, 137).repeatable(5);
    mutations.add("VisibleCasteMark", Deficiency, ScrollHeroes, 138).only(HALF_ABYSSAL, HALF_LUNAR, HALF_SIDEREAL, HALF_SOLAR);
    mutations.add("CrippledEssenceDeficiency", Deficiency, ScrollHeroes, 140).exclusive("CrippledEssence");
    mutations.add("ErraticTemperamentDeficiency", Deficiency, ScrollHeroes, 140).exclusive("ErraticTemperament");
    mutations.add("NaturalEnmityDeficiency", Deficiency, ScrollHeroes, 140).exclusive("NaturalEnmity");
    mutations.add("VulnerabilityDeficiency", Deficiency, ScrollHeroes, 141).exclusive("Vulnerability");
    mutations.add("BehavioralArchetype", Debility, ScrollHeroes, 138);
    mutations.add("DemonSpectreMeat", Debility, ScrollHeroes, 138).only(DEMON_BLOODED, GHOST_BLOODED);
    mutations.add("InvoluntaryMedium", Debility, ScrollHeroes, 138).only(GOD_BLOODED, DEMON_BLOODED, GHOST_BLOODED);
    mutations.add("Oathsworn", Debility, ScrollHeroes, 138);
    mutations.add("UnnaturalBeing", Debility, ScrollHeroes, 138).only(GOD_BLOODED, DEMON_BLOODED, FAE_BLOODED, GHOST_BLOODED);
    mutations.add("BeastFormHumanoid", Debility, ScrollHeroes, 138).exclusive("BeastForm").only(GOD_BLOODED, DEMON_BLOODED, FAE_BLOODED);
    mutations.add("CrippledEssenceDebility", Debility, ScrollHeroes, 140).exclusive("CrippledEssence");
    mutations.add("ErraticTemperamentDebility", Debility, ScrollHeroes, 140).exclusive("ErraticTemperament");
    mutations.add("NaturalEnmityDebility", Debility, ScrollHeroes, 140).exclusive("NaturalEnmity");
    mutations.add("VulnerabilityDebility", Debility, ScrollHeroes, 141).exclusive("Vulnerability");
    mutations.add("BeastForm", Deformity, ScrollHeroes, 138).exclusive("BeastForm").only(GOD_BLOODED, DEMON_BLOODED, FAE_BLOODED);
    mutations.add("DenizenOfBeyond", Deformity, ScrollHeroes, 139).only(DEMON_BLOODED, FAE_BLOODED, GHOST_BLOODED);
    mutations.add("TheGreatCurse", Deformity, ScrollHeroes, 139).only(HALF_ABYSSAL, HALF_LUNAR, HALF_SIDEREAL, HALF_SOLAR);
    mutations.add("TooHuman", Deformity, ScrollHeroes, 139);
    mutations.add("WanderingPo", Deformity, ScrollHeroes, 139).only(GHOST_BLOODED, DEMON_BLOODED);
    mutations.add("CrippledEssenceDeformity", Deformity, ScrollHeroes, 140).exclusive("CrippledEssence");
    mutations.add("ErraticTemperamentDeformity", Deformity, ScrollHeroes, 140).exclusive("ErraticTemperament");
    mutations.add("NaturalEnmityDeformity", Deformity, ScrollHeroes, 140).exclusive("NaturalEnmity");
    mutations.add("VulnerabilityDeformity", Deformity, ScrollHeroes, 141).exclusive("Vulnerability");
  }

  private static void addDeformities(Mutations mutations) {
    mutations.add("AuraOfPower", Deformity, Infernals, 63);
    mutations.add("CreatureOfDarkness", Deformity, Infernals, 64);
    mutations.add("Decomposing", Deformity, SecondEdition, 289);
    mutations.add("MagicalPlagueCarrier", Deformity, Lunars2nd, 209);
    mutations.add("OngoingMutation", Deformity, LandsOfCreation, 131);
    mutations.add("PlagueCarrier", Deformity, SecondEdition, 290);
    mutations.add("ShortLife", Deformity, CompassWyld, 148);
    mutations.add("SurrenderingFlesh", Deformity, CompassWyld, 148);
    mutations.add("WalkingBlasphemy", Deformity, Infernals, 64);
    mutations.add("Wracking", Deformity, CompassWyld, 148);
  }

  private static void addDebilities(Mutations mutations) {
    mutations.add("Blindness", Debility, CompassWyld, 147);
    mutations.add("Deterioration", Debility, CompassWyld, 147);
    mutations.add("Delusion", Debility, CompassWyld, 149);
    mutations.add("Diet", Debility, SecondEdition, 289);
    mutations.add("EyesOfWickedMadness", Debility, Infernals, 64);
    mutations.add("Fragile", Debility, CompassWyld, 147);
    mutations.add("HeartsBloodAddiction", Debility, Lunars2nd, 208);
    mutations.add("Lame", Debility, CompassWyld, 147).repeatable(2);
    mutations.add("SlowHealing", Debility, CompassWyld, 147);
    mutations.add("WyldAddiction", Debility, SecondEdition, 289);
  }

  private static void addDeficiencies(Mutations mutations) {
    mutations.add("Allergy", Deficiency, CompassWyld, 146);
    mutations.add("Atrophy", Deficiency, SecondEdition, 288);
    mutations.add("DisgustingScent", Deficiency, Lunars2nd, 207);
    mutations.add("DisturbingVoice", Deficiency, Lunars2nd, 207);
    mutations.add("Hungry", Deficiency, CompassWyld, 146);
    mutations.add("LostSenseHearing", Deficiency, CompassWyld, 146);
    mutations.add("LostSenseTouch", Deficiency, CompassWyld, 146);
    mutations.add("LostSenseSmellTaste", Deficiency, CompassWyld, 146);
    mutations.add("MoodSwings", Deficiency, SecondEdition, 288).repeatable(2);
    mutations.add("Rotundity", Deficiency, CompassWyld, 146);
    mutations.add("SecondMouth", Deficiency, Lunars2nd, 207);
    mutations.add("TemperatureSensitivity", Deficiency, CompassWyld, 146);
    mutations.add("Ugly", Deficiency, SecondEdition, 289);
  }

  private static void addAbominations(Mutations mutations) {
    mutations.add("AwakenedEssence", Abomination, Infernals, 64);
    mutations.add("DragonsBreath", Abomination, CompassWyld, 148);
    mutations.add("FishBody", Abomination, CompassWest, 152);
    mutations.add("FogCarrier", Abomination, CompassWest, 152);
    mutations.add("Gargantuan", Abomination, LandsOfCreation, 131);
    mutations.add("Hive", Abomination, SecondEdition, 290);
    mutations.add("ImmortalFlesh", Abomination, LandsOfCreation, 131);
    mutations.add("ExtraArmLegHead", Abomination, SecondEdition, 290);
    mutations.add("OrdinationOfLies", Abomination, Infernals, 64);
    mutations.add("OrdinationOfPain", Abomination, Infernals, 64);
    mutations.add("SerpentsBody", Abomination, Lunars2nd, 209);
    mutations.add("SpiderLegs", Abomination, Lunars2nd, 209);
    mutations.add("StoneBody", Abomination, CompassWyld, 148);
    mutations.add("TerrifyingMane", Abomination, Lunars2nd, 209);
    mutations.add("Wings", Abomination, SecondEdition, 290);
  }

  private static void addBlights(Mutations mutations) {
    mutations.add("AcidicPustules", Blight, Lunars2nd, 208);
    mutations.add("ArmoredHide", Blight, SecondEdition, 289);
    mutations.add("CheetahsPace", Blight, Lunars2nd, 208);
    mutations.add("EnlightenedEssence", Blight, CompassWyld, 148);
    mutations.add("Giant", Blight, CompassWyld, 148);
    mutations.add("Glider", Blight, SecondEdition, 289);
    mutations.add("HideousMaw", Blight, Lunars2nd, 208);
    mutations.add("LidlessDemonEye", Blight, Lunars2nd, 208);
    mutations.add("Miniscule", Blight, CompassWyld, 148);
    mutations.add("PrehensileBodyHair", Blight, Lunars2nd, 208);
    mutations.add("Quills", Blight, SecondEdition, 289);
    mutations.add("SerpentineHair", Blight, Lunars2nd, 208);
    mutations.add("Tentacles", Blight, SecondEdition, 289);
    mutations.add("WallWalking", Blight, SecondEdition, 289);
  }

  private static void addAfflictions(Mutations mutations) {
    mutations.add("Brachiation", Affliction, CompassEast, 149);
    mutations.add("ChakraEye", Affliction, Lunars2nd, 207);
    mutations.add("Chameleon", Affliction, SecondEdition, 289);
    mutations.add("ExaltedHealing", Affliction, CompassWyld, 146);
    mutations.add("EyesOfWickedMadness", Affliction, Infernals, 64);
    mutations.add("FrogTongue", Affliction, SecondEdition, 289);
    mutations.add("GazellesPace", Affliction, Lunars2nd, 207);
    mutations.add("Gills", Affliction, SecondEdition, 289);
    mutations.add("GreatHooves", Affliction, Lunars2nd, 207);
    mutations.add("Huge", Affliction, CompassWyld, 146);
    mutations.add("ImpossibleJoints", Affliction, CompassWyld, 146);
    mutations.add("Inexhaustible", Affliction, CompassWyld, 146);
    mutations.add("MagicalAttunement", Affliction, Infernals, 64);
    mutations.add("MarkOfInfernalFavor", Affliction, Infernals, 64);
    mutations.add("Omnidexterity", Affliction, CompassEast, 149);
    mutations.add("PrehensileTail", Affliction, SecondEdition, 289);
    mutations.add("ScorpionsTail", Affliction, Lunars2nd, 207);
    mutations.add("SharkSight", Affliction, CompassWest, 152);
    mutations.add("ShortGestation", Affliction, CompassWyld, 147);
    mutations.add("TalonsTusksHorns", Affliction, Lunars2nd, 208);
    mutations.add("ThickSkin", Affliction, Lunars2nd, 208);
    mutations.add("Tiny", Affliction, CompassWyld, 147);
    mutations.add("Toxin", Affliction, SecondEdition, 289).repeatable(Integer.MAX_VALUE);
    mutations.add("WyldAssimilation", Affliction, CompassWyld, 147);
  }

  private static void addPoxes(Mutations mutations) {
    mutations.add("BioLuminescence", Pox, CompassWest, 152);
    mutations.add("BlurredFate", Pox, Infernals, 63);
    mutations.add("Brachiation", Pox, CompassEast, 149);
    mutations.add("ChangingColoration", Pox, CompassWest, 152);
    mutations.add("Claws", Pox, SecondEdition, 288);
    mutations.add("EnhancedSense", Pox, SecondEdition, 288);
    mutations.add("Fangs", Pox, SecondEdition, 288);
    mutations.add("ElementalAdaptationAir", Pox, CompassWyld, 145).exclusive("ElementalAdaptation");
    mutations.add("ElementalAdaptationFire", Pox, CompassWyld, 145).exclusive("ElementalAdaptation");
    mutations.add("ElementalAdaptationWater", Pox, CompassWyld, 145).exclusive("ElementalAdaptation");
    mutations.add("ElementalAdaptationWood", Pox, CompassWyld, 145).exclusive("ElementalAdaptation");
    mutations.add("EnhancedSensesFogsense", Pox, CompassWest, 152);
    mutations.add("FurFeathersLeavesScales", Pox, SecondEdition, 288);
    mutations.add("Gatekeeper", Pox, Infernals, 64);
    mutations.add("Hooves", Pox, Lunars2nd, 207);
    mutations.add("KinSense", Pox, LandsOfCreation, 131);
    mutations.add("Large", Pox, CompassWyld, 144);
    mutations.add("Longevity", Pox, CompassWyld, 144).repeatable(2);
    mutations.add("MouthTentacles", Pox, CompassWest, 152);
    mutations.add("NightVision", Pox, CompassWyld, 144);
    mutations.add("SerpentineTongue", Pox, Lunars2nd, 207);
    mutations.add("SkinHair", Pox, SecondEdition, 288);
    mutations.add("Small", Pox, CompassWyld, 144);
    mutations.add("Sonar", Pox, CompassWest, 152);
    mutations.add("Tail", Pox, SecondEdition, 288);
    mutations.add("ThirdEye", Pox, Lunars2nd, 207);
    mutations.add("WolfsPace", Pox, Lunars2nd, 207);
  }
}