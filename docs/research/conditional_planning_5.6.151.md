# Native conditional equipment previews - 5.6.151

Build Planning > PREVIEW now includes a separate conditional enchantment report for the resolved standard-slot scenario. Appraise and per-target equipment inspection use the same implementation. Unchanged armor and main-hand gear are retained; no equipment is moved, equipped, consumed or granted.

Defense scenarios use native EnchantmentHelper protection and native CombatRules reduction, with current versus proposed values for ordinary damage, fire, projectile, explosion, fall and enchantment-bypassing damage. Protection points are shown before the active native reduction calculation, including installed combat patches. No fixed vanilla cap/formula is assumed. Remaining damage uses 100 points entering ONLY the enchantment stage. It is not the player's final damage after armor, toughness, resistance, shields or mod-specific mitigation.

Offense scenarios use the native main-hand enchantment bonus for ordinary creature types, undead and arthropods. They exclude base weapon attributes, criticals, armor, spell damage, attack cooldowns and external combat effects. Offhand weapons do not add main-hand melee bonuses.

This report uses disposable item copies, bounded validated native enchantment data, stable repeated native reads and a final live-equipment identity check. Malformed, unresolved or unsupported foreign enchantments withhold the whole conditional component. Unresolved/conflicting saved plans publish no conditional scenario; BASE EXAMPLES remains explicitly hypothetical.

The preview never dispatches equip/combat events or changes health, mana, attributes, progression or native research. Curios and equip-triggered armor sets remain outside these conditional scenarios and need explicit integrations. #6 remains partial; the original 25 count is still 24 built / 1 partial. #26/#27 are deferred.

Protocol remains 76; existing bounded equipment/build report packets carry these additional lines without a new storage schema. Live visual/input, full-pack gameplay and real two-player acceptance remain pending.

Release verification: **1540/1540 required server tests passed**, final process exit 0 and BUILD SUCCESSFUL (`build/verification-5.6.151-final.log`). Eleven new tests cover native protection/tag conditions, installed combat-rule patches, retained/removal slots, bypass behavior, creature-specific melee bonuses, offhand isolation, malformed/duplicate/alias/fractional/overflow enchantment data, named-plan/appraisal integration and conflict withholding. Jar metadata and new preview class verified. SHA256: B21F663A14D9E5F97A6086BA83374A57D9436D6EB591B2FBBE76A9B019B00F2C.

Delivery verified: 5.6.151 installed and SHA256-checked in Magic Test, Yay Test Pack and Magic Play Test; exactly one active jar per profile, with hash-verified 5.6.150 backups under disabled_previous_versions. Restart matching clients/server to load.
