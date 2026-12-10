# Active addon native API review

November 11, 2026. These are static review findings in installed addons, separate from the 77 crash-quarantined profile copies. A missing reference can be unused, datagen-only, optional, or supplied by runtime transformation; it is not automatically a proven gameplay crash. None of these addons were disabled by this review.

| Profile | Iron | Iron-related archives | Archives needing runtime review |
| --- | --- | ---: | ---: |
| magic play test | 1.20.1-3.16.3 | 169 | 5 |
| magic play test 2 | 1.20.1-3.16.3 | 171 | 5 |
| magic play test 3 | 1.20.1-3.15.6 | 113 | 8 |
| magic play test 4 | 1.20.1-3.15.0 | 100 | 11 |
| magic play test 5 | 1.20.1-3.4.0.11 | 40 | 0 |
| magic play test 6 | 1.20.1-3.4.0 | 33 | 0 |

All six inventories remained unchanged during the scan. There are no declared version conflicts. Unresolved dependency-review entries include multiple bundled versions whose selection belongs to Forge; they are not a count of missing mandatory dependencies.

## Findings to investigate

### advs_spells_arts-1.0.0.a-forge-1.20.1.jar / Iron 1.20.1-3.16.3

Profiles: magic play test, magic play test 2.

- `com/havnnek/advspellarts/entity/RealHellfist`: missing_native_field; `io/redspace/ironsspellbooks/registries/ParticleRegistry.BLOOD_PARTICLELnet/minecraftforge/registries/RegistryObject;`.
- `com/havnnek/advspellarts/spells/nature/GroundSlamSpell`: missing_native_class; `io/redspace/ironsspellbooks/network/spell/ClientboundParticleShockwave`.

### create_wizardry-1.20.1-0.4.2.jar / Iron 1.20.1-3.16.3

Profiles: magic play test, magic play test 2.

- `net/ttzplayz/create_wizardry/datagen/recipe/CWRecipeProvider`: missing_native_field; `io/redspace/ironsspellbooks/registries/ItemRegistry.POISONWARD_RINGLnet/minecraftforge/registries/RegistryObject;`.
- `net/ttzplayz/create_wizardry/datagen/recipe/CWRecipeProvider`: missing_native_field; `io/redspace/ironsspellbooks/registries/ItemRegistry.SIGNET_OF_THE_BETRAYERLnet/minecraftforge/registries/RegistryObject;`.
- `net/ttzplayz/create_wizardry/datagen/recipe/CWRecipeProvider`: missing_native_field; `io/redspace/ironsspellbooks/registries/ItemRegistry.VISIBILITY_RINGLnet/minecraftforge/registries/RegistryObject;`.
- `net/ttzplayz/create_wizardry/datagen/recipe/CWRecipeProvider`: missing_native_field; `io/redspace/ironsspellbooks/registries/ItemRegistry.INVISIBILITY_RINGLnet/minecraftforge/registries/RegistryObject;`.
- `net/ttzplayz/create_wizardry/datagen/recipe/CWRecipeProvider`: missing_native_field; `io/redspace/ironsspellbooks/registries/ItemRegistry.FIREWARD_RINGLnet/minecraftforge/registries/RegistryObject;`.
- `net/ttzplayz/create_wizardry/datagen/recipe/CWRecipeProvider`: missing_native_field; `io/redspace/ironsspellbooks/registries/ItemRegistry.FROSTWARD_RINGLnet/minecraftforge/registries/RegistryObject;`.

### ias_spellbooks-1.1.0-1.20.1.jar / Iron 1.20.1-3.16.3

Profiles: magic play test, magic play test 2.

- `com/gametechbc/iasspellbooks/entity/summons/SummonedChagrinSentry`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtByTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedChagrinSentry`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedChagrinSentry`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericCopyOwnerTargetGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedMobSpirit`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtByTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedMobSpirit`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedMobSpirit`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericCopyOwnerTargetGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedMobSpirit`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericFollowOwnerGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;DFFZF)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedRagno`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtByTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedRagno`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedRagno`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericCopyOwnerTargetGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedRagno`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericFollowOwnerGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;DFFZF)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedSpiritHand`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtByTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedSpiritHand`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedSpiritHand`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericCopyOwnerTargetGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedSpiritHand`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericFollowOwnerGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;DFFZF)V`.

### power_of_the_void-0.3.4-BETA.jar / Iron 1.20.1-3.16.3

Profiles: magic play test, magic play test 2.

- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderFireSpell`: missing_native_class; `io/redspace/ironsspellbooks/network/spell/ClientboundParticleShockwave`.
- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderFireSpell`: missing_native_field; `io/redspace/ironsspellbooks/registries/ParticleRegistry.FIRE_PARTICLELnet/minecraftforge/registries/RegistryObject;`.
- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderNewSpell`: missing_native_class; `io/redspace/ironsspellbooks/network/spell/ClientboundParticleShockwave`.
- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderNewSpell`: missing_native_field; `io/redspace/ironsspellbooks/registries/ParticleRegistry.FIRE_PARTICLELnet/minecraftforge/registries/RegistryObject;`.
- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderSpell`: missing_native_class; `io/redspace/ironsspellbooks/network/spell/ClientboundParticleShockwave`.
- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderSpell`: missing_native_field; `io/redspace/ironsspellbooks/registries/ParticleRegistry.FIRE_PARTICLELnet/minecraftforge/registries/RegistryObject;`.

### traveloptics-6.3.0-1.20.1.jar / Iron 1.20.1-3.16.3

Profiles: magic play test, magic play test 2.

- `com/gametechbc/traveloptics/entity/mobs/EnragedDeadKingBoss`: missing_native_class; `io/redspace/ironsspellbooks/entity/mobs/dead_king_boss/DeadKingAnimatedWarlockAttackGoal`.

### Frozen_Dominion_Spells-forge-1.20.1-1.0.4.jar / Iron 1.20.1-3.15.6

Profiles: magic play test 3.

- `com/jastkub/fdspells/spells/FrostShacklesSpell`: missing_native_field; `io/redspace/ironsspellbooks/api/spells/SpellAnimations.ONE_HANDED_RAY_CHARGELio/redspace/ironsspellbooks/api/util/AnimationHolder;`.
- `com/jastkub/fdspells/spells/FrostShacklesSpell`: missing_native_field; `io/redspace/ironsspellbooks/api/spells/SpellAnimations.ONE_HANDED_RAY_SHOOTLio/redspace/ironsspellbooks/api/util/AnimationHolder;`.

### advs_spells_arts-1.0.0.a-forge-1.20.1.jar / Iron 1.20.1-3.15.6

Profiles: magic play test 3.

- `com/havnnek/advspellarts/entity/RealHellfist`: missing_native_field; `io/redspace/ironsspellbooks/registries/ParticleRegistry.BLOOD_PARTICLELnet/minecraftforge/registries/RegistryObject;`.
- `com/havnnek/advspellarts/spells/nature/GroundSlamSpell`: missing_native_class; `io/redspace/ironsspellbooks/network/spell/ClientboundParticleShockwave`.

### cc core sng-1.20.1-3.0.7.jar / Iron 1.20.1-3.15.6

Profiles: magic play test 3.

- `com/example/myspellsaddon/spellmaker/SpellAnimationIds`: missing_native_field; `io/redspace/ironsspellbooks/api/spells/SpellAnimations.ONE_HANDED_RAY_CHARGELio/redspace/ironsspellbooks/api/util/AnimationHolder;`.

### farmers_spell-1.0.7-1.20.1.jar / Iron 1.20.1-3.15.6

Profiles: magic play test 3.

- `com/chenjdy/farmers_spell/event/EffectsEventHandler`: missing_native_field; `io/redspace/ironsspellbooks/registries/ItemRegistry.FIREWARD_RINGLjava/util/function/Supplier;`.
- `com/chenjdy/farmers_spell/event/EffectsEventHandler`: missing_native_field; `io/redspace/ironsspellbooks/registries/ItemRegistry.POISONWARD_RINGLjava/util/function/Supplier;`.

### ias_spellbooks-1.1.0-1.20.1.jar / Iron 1.20.1-3.15.6

Profiles: magic play test 3.

- `com/gametechbc/iasspellbooks/entity/summons/SummonedChagrinSentry`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtByTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedChagrinSentry`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedChagrinSentry`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericCopyOwnerTargetGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedMobSpirit`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtByTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedMobSpirit`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedMobSpirit`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericCopyOwnerTargetGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedMobSpirit`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericFollowOwnerGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;DFFZF)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedRagno`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtByTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedRagno`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedRagno`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericCopyOwnerTargetGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedRagno`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericFollowOwnerGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;DFFZF)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedSpiritHand`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtByTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedSpiritHand`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedSpiritHand`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericCopyOwnerTargetGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedSpiritHand`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericFollowOwnerGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;DFFZF)V`.

### iss_ponder-forge1.20.1-1.0.3-all.jar / Iron 1.20.1-3.15.6

Profiles: magic play test 3.

- `com/p1nero/iss_ponder/client/PreviewProjection`: missing_native_class; `io/redspace/ironsspellbooks/particle/SoulfireRayParticleOptions`.
- `com/p1nero/iss_ponder/server/PreviewSessionManager`: missing_native_class; `io/redspace/ironsspellbooks/particle/SoulfireRayParticleOptions`.
- `com/p1nero/iss_ponder/server/PreviewSessionManager`: missing_native_class; `io/redspace/ironsspellbooks/particle/TintedBubblePopParticleOptions`.

### overlord_spells-1.20.1-1.5.0.jar / Iron 1.20.1-3.15.6

Profiles: magic play test 3.

- `com/overlordspells/overlord_spells/effect/GoalOfDeathEffect`: missing_native_field; `io/redspace/ironsspellbooks/util/ParticleHelper.SOUL_FIRELnet/minecraft/core/particles/ParticleOptions;`.

### power_of_the_void-0.3.4-BETA.jar / Iron 1.20.1-3.15.6

Profiles: magic play test 3.

- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderFireSpell`: missing_native_class; `io/redspace/ironsspellbooks/network/spell/ClientboundParticleShockwave`.
- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderFireSpell`: missing_native_field; `io/redspace/ironsspellbooks/registries/ParticleRegistry.FIRE_PARTICLELnet/minecraftforge/registries/RegistryObject;`.
- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderNewSpell`: missing_native_class; `io/redspace/ironsspellbooks/network/spell/ClientboundParticleShockwave`.
- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderNewSpell`: missing_native_field; `io/redspace/ironsspellbooks/registries/ParticleRegistry.FIRE_PARTICLELnet/minecraftforge/registries/RegistryObject;`.
- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderSpell`: missing_native_class; `io/redspace/ironsspellbooks/network/spell/ClientboundParticleShockwave`.
- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderSpell`: missing_native_field; `io/redspace/ironsspellbooks/registries/ParticleRegistry.FIRE_PARTICLELnet/minecraftforge/registries/RegistryObject;`.

### Frozen_Dominion_Spells-forge-1.20.1-1.0.4.jar / Iron 1.20.1-3.15.0

Profiles: magic play test 4.

- `com/jastkub/fdspells/spells/FrostShacklesSpell`: missing_native_field; `io/redspace/ironsspellbooks/api/spells/SpellAnimations.ONE_HANDED_RAY_CHARGELio/redspace/ironsspellbooks/api/util/AnimationHolder;`.
- `com/jastkub/fdspells/spells/FrostShacklesSpell`: missing_native_field; `io/redspace/ironsspellbooks/api/spells/SpellAnimations.ONE_HANDED_RAY_SHOOTLio/redspace/ironsspellbooks/api/util/AnimationHolder;`.

### advs_spells_arts-1.0.0.a-forge-1.20.1.jar / Iron 1.20.1-3.15.0

Profiles: magic play test 4.

- `com/havnnek/advspellarts/entity/RealHellfist`: missing_native_field; `io/redspace/ironsspellbooks/registries/ParticleRegistry.BLOOD_PARTICLELnet/minecraftforge/registries/RegistryObject;`.
- `com/havnnek/advspellarts/spells/nature/GroundSlamSpell`: missing_native_class; `io/redspace/ironsspellbooks/network/spell/ClientboundParticleShockwave`.

### cc core sng-1.20.1-3.0.7.jar / Iron 1.20.1-3.15.0

Profiles: magic play test 4.

- `com/example/myspellsaddon/spellmaker/SpellAnimationIds`: missing_native_field; `io/redspace/ironsspellbooks/api/spells/SpellAnimations.ONE_HANDED_RAY_CHARGELio/redspace/ironsspellbooks/api/util/AnimationHolder;`.
- `com/example/myspellsaddon/spells/GenericTemplateSpell`: missing_native_class; `io/redspace/ironsspellbooks/render/animation/AnimationHelper`.

### esoteric_spell-1.3.71-all.jar / Iron 1.20.1-3.15.0

Profiles: magic play test 4.

- `com/inolia_zaicek/barrier_spell/entity/barrier/FamiliaBlizzardAoeEntity`: missing_native_class; `io/redspace/ironsspellbooks/particle/SwirlingParticleOptions`.
- `com/inolia_zaicek/barrier_spell/entity/barrier/StormAoeEntity`: missing_native_class; `io/redspace/ironsspellbooks/particle/SwirlingParticleOptions`.

### farmers_spell-1.0.7-1.20.1.jar / Iron 1.20.1-3.15.0

Profiles: magic play test 4.

- `com/chenjdy/farmers_spell/event/EffectsEventHandler`: missing_native_field; `io/redspace/ironsspellbooks/registries/ItemRegistry.FIREWARD_RINGLjava/util/function/Supplier;`.
- `com/chenjdy/farmers_spell/event/EffectsEventHandler`: missing_native_field; `io/redspace/ironsspellbooks/registries/ItemRegistry.POISONWARD_RINGLjava/util/function/Supplier;`.

### ias_spellbooks-1.1.0-1.20.1.jar / Iron 1.20.1-3.15.0

Profiles: magic play test 4.

- `com/gametechbc/iasspellbooks/entity/summons/SummonedChagrinSentry`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtByTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedChagrinSentry`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedChagrinSentry`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericCopyOwnerTargetGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedMobSpirit`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtByTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedMobSpirit`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedMobSpirit`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericCopyOwnerTargetGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedMobSpirit`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericFollowOwnerGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;DFFZF)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedRagno`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtByTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedRagno`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedRagno`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericCopyOwnerTargetGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedRagno`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericFollowOwnerGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;DFFZF)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedSpiritHand`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtByTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedSpiritHand`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericOwnerHurtTargetGoal.<init>(Lnet/minecraft/world/entity/Mob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedSpiritHand`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericCopyOwnerTargetGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;)V`.
- `com/gametechbc/iasspellbooks/entity/summons/SummonedSpiritHand`: missing_native_method; `io/redspace/ironsspellbooks/entity/mobs/goals/GenericFollowOwnerGoal.<init>(Lnet/minecraft/world/entity/PathfinderMob;Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;DFFZF)V`.

### iss_csw-0.3.7.jar / Iron 1.20.1-3.15.0

Profiles: magic play test 4.

- `org/xszb/interlace_spellweaves/compat/cataclysm/spell/SandMaelstrom`: missing_native_class; `io/redspace/ironsspellbooks/api/util/RaycastBuilder`.

### iss_ponder-forge1.20.1-1.0.3-all.jar / Iron 1.20.1-3.15.0

Profiles: magic play test 4.

- `com/p1nero/iss_ponder/client/PreviewProjection`: missing_native_class; `io/redspace/ironsspellbooks/particle/SoulfireRayParticleOptions`.
- `com/p1nero/iss_ponder/client/PreviewProjection`: missing_native_class; `io/redspace/ironsspellbooks/particle/SwirlingParticleOptions`.
- `com/p1nero/iss_ponder/server/PreviewSessionManager`: missing_native_class; `io/redspace/ironsspellbooks/particle/SoulfireRayParticleOptions`.
- `com/p1nero/iss_ponder/server/PreviewSessionManager`: missing_native_class; `io/redspace/ironsspellbooks/particle/SwirlingParticleOptions`.
- `com/p1nero/iss_ponder/server/PreviewSessionManager`: missing_native_class; `io/redspace/ironsspellbooks/particle/TintedBubblePopParticleOptions`.

### overlord_spells-1.20.1-1.5.0.jar / Iron 1.20.1-3.15.0

Profiles: magic play test 4.

- `com/overlordspells/overlord_spells/effect/GoalOfDeathEffect`: missing_native_field; `io/redspace/ironsspellbooks/util/ParticleHelper.SOUL_FIRELnet/minecraft/core/particles/ParticleOptions;`.

### power_of_the_void-0.3.4-BETA.jar / Iron 1.20.1-3.15.0

Profiles: magic play test 4.

- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderFireSpell`: missing_native_class; `io/redspace/ironsspellbooks/network/spell/ClientboundParticleShockwave`.
- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderFireSpell`: missing_native_field; `io/redspace/ironsspellbooks/registries/ParticleRegistry.FIRE_PARTICLELnet/minecraftforge/registries/RegistryObject;`.
- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderNewSpell`: missing_native_class; `io/redspace/ironsspellbooks/network/spell/ClientboundParticleShockwave`.
- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderNewSpell`: missing_native_field; `io/redspace/ironsspellbooks/registries/ParticleRegistry.FIRE_PARTICLELnet/minecraftforge/registries/RegistryObject;`.
- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderSpell`: missing_native_class; `io/redspace/ironsspellbooks/network/spell/ClientboundParticleShockwave`.
- `org/yunz21/powerofthevoid/spells/orokin/ThermalSunderSpell`: missing_native_field; `io/redspace/ironsspellbooks/registries/ParticleRegistry.FIRE_PARTICLELnet/minecraftforge/registries/RegistryObject;`.

### spell_actionbar-1.1.7-forge-1.20.1.jar / Iron 1.20.1-3.15.0

Profiles: magic play test 4.

- `com/these/spellactionbar/client/SpellActionbarKeyHandler`: missing_native_class; `io/redspace/ironsspellbooks/player/ExtendedKeyMapping`.
- `com/these/spellactionbar/client/SpellActionbarKeyHandler`: missing_native_field; `io/redspace/ironsspellbooks/player/KeyMappings.SPELLBOOK_CAST_ACTIVE_KEYMAPLio/redspace/ironsspellbooks/player/ExtendedKeyMapping;`.
- `com/these/spellactionbar/client/SpellActionbarKeyHandler`: missing_native_field; `io/redspace/ironsspellbooks/player/KeyMappings.SPELLBAR_SCROLL_MODIFIER_KEYMAPLio/redspace/ironsspellbooks/player/ExtendedKeyMapping;`.

## Acceptance

Targeted runtime checks must exercise the listed spells, summons, entities, or datagen paths before treating a reference as repaired. Preserve original behavior and native ownership; do not invent missing spells or silence failing hooks to mark compatibility complete. The restored candidate batch has its own clean native linkage report and successful startup evidence.
