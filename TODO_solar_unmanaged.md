# Solar: unmanaged permanent effects — todo

Rules: permanent effects only; minimal descriptions (no book text). Status: [ ] todo, [?] verify first.
Sources: Errata 2.5 (not 2.0), books, Ink Monkeys.

## A. Errata gaps (XML only)
- [x] `Solar.GloriousSolarPlate`: repurchases (Resistance) with `extraXp="2"` (branch feature/repurchase-extra-cost).
- [x] `Solar.HillHurlingMight` (MoEP Abyssals Solar file): add `FavoredCaste.Dawn`.
- [x] Dawn list (Godspeed Steps, Speed of Light Approach, Unbroken Chain Resolve, Ruin-Abasing Shrug): present in Dreams of the First Age, already Dawn.
- [x] `Solar.HungryTigerTechnique`: add `Crippling` and `Enhanced` (errata).
- Checked OK: `Enhanced` on core Solar Hero charms. Martial keywords: errata extraction ambiguous, no confirmed gap.

## B. Repurchases (existing builder)
- [x] `Solar.HorizonToHorizonPerformanceMethod6/7/9` -> one charm, repurchased (GloUCS Performance).
- [x] `Solar.PrimordialPrincipleEmulation` -> repurchasable (GloUCS Occult).

## C. Upgrades — NO ACTION (already managed)
Each upgrade is its own charm with a `charmReference` prerequisite on the charm it upgrades; the `upgradeable` builder is for in-charm surcharge options only.
- [-] ArmoredInRighteousnessStance, SteppingBetweenHeartbeats, GoldenSavantsLargess, ServantUpliftingAffirmation, SheddingInfiniteRadiance, FlashingEdgeOfDawn, RacingTheSun.

## D. Sub-effect picks (existing builder)
- [-] (already four separate charms, one per Virtue) EpicZealOf{Compassion,Conviction,Temperance,Valor} (MoEP Inf Integrity): per-Virtue choice. Permanent.

## E. Needs engine work
- [x] Cross-Exalt charm access via `GrantsAccess` attribute (branch feature/cross-exalt-charm-access; built, untested in UI).
- [x] Hide Sorcery/Necromancy tabs unless a charm grants access (branch feature/hide-spell-tabs, compiled only, not run).
- [ ] Fair-folk charm/grace access => With the option to show/hide the Grace selection tab, and set the cost as raw or as Eclipse

- [ ] Solar charm that reduces the cost of weapons (`Solar.ThousandArmsPrana` [?] verify the id and where weapon costs are computed, then model it like `ParryBonus`).
- [ ] Dragon-Blooded: automatic filter so Celestial Martial Arts charms stay hidden until the character can actually learn them (prerequisite check, like the hidden Sorcery/Necromancy tabs).

## F. Ink Monkeys / Solar Hero (new)
Already modeled: Immanent Solar Glory pools, Immortal Captain/Rider pools, Invincible Essence Reinforcement soak, Overdrive pools.
- [x] `Solar.PerfectBladeAegis`: permanent Parry DV bonus -> sheet DV.
- [-] `Solar.SupremeMartialInstinct`: temporary effect despite Permanent type — dropped.
- [-] `Solar.PeerlessParagonOf*`: Anathema simulates no rolls/successes — dropped.
- [?] `Solar.GloriousTempleBody`: no description in data; check Ink PDF.
- [-] Solar Hero upgrade chain (Ink), prerequisites already present: DomeShatteringSmite, LightningStrikesTwice, SplitTheChase, FlickerFadeRecursion, WorldRupturingBlow, CancelTheApocalypse, CastDownStarsCondemnation, SecondImpactFlourish, StormBurstExplosion -> same treatment as section C.

## Out of scope (not permanent)
Saber Overdrive drip, Final Ray of Light, Fiery Solar Chakram, anima/social effects, Eclipse anima rules, stored-attack cap, Overdrive 25 cap (already an option).
`SunAndMoonMethod`: grants a Background to the Lunar mate => Not worth the effort

## Next
- [x] Ink Monkeys Solar files and Solar Hero files scanned.
- [-] Dreams of the First Age Solar files: skipped for now (image-only PDFs, would need OCR).
