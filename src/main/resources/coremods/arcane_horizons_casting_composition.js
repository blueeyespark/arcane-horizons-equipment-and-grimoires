/* Shared caller repair. Keep addon jars and native handler policies unchanged. */
var CAST_CONTRACTS = {
  "io/myf/fortune/mixin/client/BossCooldownTooltipMixin": [
    {
      "name": "fortune$bookCooldown",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/entity/player/Player;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lnet/minecraft/world/item/ItemStack;Lio/redspace/ironsspellbooks/api/spells/SpellData;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lnet/minecraft/client/player/LocalPlayer;)I",
      "target": "Lio/redspace/ironsspellbooks/capabilities/magic/MagicManager;getEffectiveSpellCooldown(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/entity/player/Player;Lio/redspace/ironsspellbooks/api/spells/CastSource;)I",
      "fallbacks": 1
    },
    {
      "name": "fortune$scrollCooldown",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/entity/player/Player;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)I",
      "target": "Lio/redspace/ironsspellbooks/capabilities/magic/MagicManager;getEffectiveSpellCooldown(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/entity/player/Player;Lio/redspace/ironsspellbooks/api/spells/CastSource;)I",
      "fallbacks": 1
    }
  ],
  "jp/aquafactory/apprenticecodex/mixin/TooltipsUtilsMixin": [
    {
      "name": "apprentice_codex$redirectActiveSpellTooltipCooldown",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/entity/player/Player;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lnet/minecraft/world/item/ItemStack;Lio/redspace/ironsspellbooks/api/spells/SpellData;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lnet/minecraft/client/player/LocalPlayer;)I",
      "target": "Lio/redspace/ironsspellbooks/capabilities/magic/MagicManager;getEffectiveSpellCooldown(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/entity/player/Player;Lio/redspace/ironsspellbooks/api/spells/CastSource;)I",
      "fallbacks": 0,
      "isStatic": true
    }
  ],
  "cn/blockforge/generated/mod246e6364/mixin/OriginRarityTooltipMixin": [
    {
      "name": "origin$showScrollRarity",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/SpellRarity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/network/chat/MutableComponent;",
      "target": "Lio/redspace/ironsspellbooks/api/spells/SpellRarity;getDisplayName()Lnet/minecraft/network/chat/MutableComponent;",
      "fallbacks": 1
    }
  ],
  "org/ironspellsoul/mixin/AbstractSpellMixin": [
    {
      "name": "ironSpellSoul$checkManaCost",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;IILio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;Lnet/minecraft/world/entity/player/Player;)I",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getManaCost(I)I",
      "fallbacks": 1
    }
  ],
  "com/starguardian/mixin/NemesisArmorMixin": [
    {
      "name": "starguardian$applyNemesisPenetration",
      "descriptor": "(FFFLnet/minecraft/world/damagesource/DamageSource;F)F",
      "target": "Lnet/minecraft/world/damagesource/CombatRules;getDamageAfterAbsorb(FFF)F",
      "callName": "m_19272_",
      "fallbacks": 1
    }
  ],
  "net/norevy/irons_chronomancy/mixin/BorrowedRegenerationEffectMixin": [
    {
      "name": "chrono$ongoingRegeneration",
      "descriptor": "(Lnet/minecraft/world/entity/LivingEntity;F)V",
      "target": "Lnet/minecraft/world/entity/LivingEntity;heal(F)V",
      "callName": "m_5634_",
      "fallbacks": 1
    }
  ],
  "com/gabri/magicteam/mixin/AbstractSpellCallContextMixin": [
    {
      "name": "wrapOnCast",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;Lnet/minecraft/world/level/Level;ILnet/minecraft/server/level/ServerPlayer;Lio/redspace/ironsspellbooks/api/spells/CastSource;Z)V",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;onCast(Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V",
      "fallbacks": 1
    },
    {
      "name": "wrapOnServerPreCast",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/magic/MagicData;Lnet/minecraft/world/item/ItemStack;ILnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lio/redspace/ironsspellbooks/api/spells/CastSource;ZLjava/lang/String;)V",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;onServerPreCast(Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V",
      "callName": "onServerPreCast",
      "fallbacks": 1
    }
  ],
  "com/cappleapple/temponottime/mixin/AbstractSpellMixin": [
    {
      "name": "temponottime$normalizeCastTime",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;ILnet/minecraft/world/entity/LivingEntity;)I",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getEffectiveCastTime(ILnet/minecraft/world/entity/LivingEntity;)I",
      "callName": "getEffectiveCastTime",
      "fallbacks": 1
    },
    {
      "name": "temponottime$ignoreManaRequirement",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/magic/MagicData;ILio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;Lnet/minecraft/world/entity/player/Player;)F",
      "target": "Lio/redspace/ironsspellbooks/api/magic/MagicData;getMana()F",
      "callName": "getMana",
      "fallbacks": 1
    },
    {
      "name": "temponottime$useTempoCooldownGate",
      "descriptor": "(Lio/redspace/ironsspellbooks/capabilities/magic/PlayerCooldowns;Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;ILio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;Lnet/minecraft/world/entity/player/Player;)Z",
      "target": "Lio/redspace/ironsspellbooks/capabilities/magic/PlayerCooldowns;isOnCooldown(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;)Z",
      "callName": "isOnCooldown",
      "fallbacks": 1
    },
    {
      "name": "temponottime$skipManaSpend",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/magic/MagicData;FLnet/minecraft/world/level/Level;ILnet/minecraft/server/level/ServerPlayer;Lio/redspace/ironsspellbooks/api/spells/CastSource;Z)V",
      "target": "Lio/redspace/ironsspellbooks/api/magic/MagicData;setMana(F)V",
      "callName": "setMana",
      "fallbacks": 1
    }
  ],
  "com/cappleapple/temponottime/mixin/TooltipsUtilsMixin": [
    {
      "name": "temponottime$showChargeCooldown",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/entity/player/Player;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lnet/minecraft/world/item/ItemStack;Lio/redspace/ironsspellbooks/api/spells/SpellData;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lnet/minecraft/client/player/LocalPlayer;)I",
      "target": "Lio/redspace/ironsspellbooks/capabilities/magic/MagicManager;getEffectiveSpellCooldown(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/entity/player/Player;Lio/redspace/ironsspellbooks/api/spells/CastSource;)I",
      "fallbacks": 1
    }
  ],
  "com/inolia_zaicek/order_quarter_spell/mixin/TemporalServerWorldTickMixin": [
    {
      "name": "orderQuarter$pauseScheduledTicks",
      "descriptor": "(Lnet/minecraft/world/ticks/LevelTicks;JILjava/util/function/BiConsumer;)V",
      "target": "Lnet/minecraft/world/ticks/LevelTicks;tick(JILjava/util/function/BiConsumer;)V",
      "callName": "m_193225_",
      "fallbacks": 1
    }
  ],
  "dev/xzcnox/tensho/mixin/RewindWorldTickMixin": [
    {
      "name": "tensho$freezeScheduledOfficial",
      "descriptor": "(Lnet/minecraft/world/ticks/LevelTicks;JILjava/util/function/BiConsumer;)V",
      "target": "Lnet/minecraft/world/ticks/LevelTicks;tick(JILjava/util/function/BiConsumer;)V",
      "callName": "m_193225_",
      "fallbacks": 1
    },
    {
      "name": "tensho$freezeScheduledSrg",
      "descriptor": "(Lnet/minecraft/world/ticks/LevelTicks;JILjava/util/function/BiConsumer;)V",
      "target": "Lnet/minecraft/world/ticks/LevelTicks;m_193225_(JILjava/util/function/BiConsumer;)V",
      "fallbacks": 1
    }
  ],
  "jp/aquafactory/apprenticecodex/mixin/AbstractSpellMixin": [
    {
      "name": "apprentice_codex$checkCastingCooldown",
      "descriptor": "(Lio/redspace/ironsspellbooks/capabilities/magic/PlayerCooldowns;Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;ILio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;Lnet/minecraft/world/entity/player/Player;)Z",
      "target": "Lio/redspace/ironsspellbooks/capabilities/magic/PlayerCooldowns;isOnCooldown(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;)Z",
      "fallbacks": 1
    },
    {
      "name": "apprentice_codex$wrapSpellgunPowerOverride",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;onCast(Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V",
      "fallbacks": 2
    }
  ],
  "dev/modmind/ws_effect_lib/mixin/ManaCostCheckMixin": [
    {
      "name": "ws$discountedManaCost",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;I)I",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getManaCost(I)I",
      "fallbacks": 0,
      "isStatic": false
    }
  ],
  "dev/modmind/ws_effect_lib/mixin/PlayerCritMixin": [
    {
      "name": "ws$disableVanillaCritical",
      "descriptor": "(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;ZF)Lnet/minecraftforge/event/entity/player/CriticalHitEvent;",
      "target": "Lnet/minecraftforge/common/ForgeHooks;getCriticalHit(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;ZF)Lnet/minecraftforge/event/entity/player/CriticalHitEvent;",
      "callName": "getCriticalHit",
      "fallbacks": 1
    }
  ],
  "com/starguardian/mixin/DivineCastMixin": [
    {
      "name": "starguardian$maraiCheckPrice",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;IILio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;Lnet/minecraft/world/entity/player/Player;)I",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getManaCost(I)I",
      "callName": "getManaCost",
      "fallbacks": 1
    },
    {
      "name": "starguardian$maraiReleasePrice",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;ILnet/minecraft/world/level/Level;ILnet/minecraft/server/level/ServerPlayer;Lio/redspace/ironsspellbooks/api/spells/CastSource;Z)I",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getManaCost(I)I",
      "callName": "getManaCost",
      "fallbacks": 1
    }
  ],
  "com/starguardian/mixin/PlayerAttackMixin": [
    {
      "name": "stellar$critical",
      "descriptor": "(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;ZF)Lnet/minecraftforge/event/entity/player/CriticalHitEvent;",
      "target": "Lnet/minecraftforge/common/ForgeHooks;getCriticalHit(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;ZF)Lnet/minecraftforge/event/entity/player/CriticalHitEvent;",
      "callName": "getCriticalHit",
      "fallbacks": 1
    }
  ],
  "com/example/chaotic_world_content/mixin/irons_spellbooks/AbstractSpellThornRingMixin": [
    {
      "name": "bielggSpells$configuredManaForValidation",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;IILio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;Lnet/minecraft/world/entity/player/Player;)I",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getManaCost(I)I",
      "fallbacks": 0,
      "isStatic": false
    },
    {
      "name": "bielggSpells$honorThornRingAtPayment",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/events/SpellOnCastEvent;)I",
      "target": "Lio/redspace/ironsspellbooks/api/events/SpellOnCastEvent;getManaCost()I",
      "callName": "getSpellLevel",
      "fallbacks": 2
    }
  ],
  "com/example/chaotic_world_content/mixin/irons_spellbooks/TeamSpellCastMixin": [
    {
      "name": "bielgg$target",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/magic/MagicData;)Z",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;checkPreCastConditions(Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/magic/MagicData;)Z",
      "fallbacks": 0,
      "isStatic": false
    },
    {
      "name": "bielgg$cast",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;onCast(Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V",
      "fallbacks": 0,
      "isStatic": false
    },
    {
      "name": "bielgg$precast",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;onServerPreCast(Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V",
      "fallbacks": 0,
      "isStatic": false
    },
    {
      "name": "bielgg$godModeCastTime",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;ILnet/minecraft/world/entity/LivingEntity;)I",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getEffectiveCastTime(ILnet/minecraft/world/entity/LivingEntity;)I",
      "callName": "getEffectiveCastTime",
      "fallbacks": 1
    }
  ],
  "dev/stormbreaker/mixin/LightningFormHandMixin": [
    {
      "name": "stormbreaker$fadeVanillaHand",
      "descriptor": "(Lnet/minecraft/client/model/geom/ModelPart;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V",
      "target": "Lnet/minecraft/client/model/geom/ModelPart;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V",
      "callName": "m_104301_",
      "fallbacks": 1
    }
  ],
  "com/example/chaotic_world_content/mixin/irons_spellbooks/MagicManagerThornRingMixin": [
    {
      "name": "bielggSpells$useThornRingManaForContinuousSpells",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;IZLnet/minecraft/world/entity/player/Player;)I",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getManaCost(I)I",
      "fallbacks": 0,
      "isStatic": false
    }
  ],
  "com/example/chaotic_world_content/mixin/irons_spellbooks/TeamSpellTickMixin": [
    {
      "name": "bielgg$continuous",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;onServerCastTick(Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V",
      "fallbacks": 0,
      "isStatic": false
    }
  ],
  "com/rpgs/arcana/mixin/MagicManagerManaMixin": [
    {
      "name": "arcana$continuousReserve",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;I)I",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getManaCost(I)I",
      "callName": "getManaCost",
      "fallbacks": 1
    }
  ],
  "jp/aquafactory/apprenticecodex/mixin/MagicManagerMixin": [
    {
      "name": "apprentice_codex$suppressInstantTickDuringChargecast",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V",
      "target": "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;onServerCastTick(Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V",
      "fallbacks": 0,
      "isStatic": false
    }
  ],
  "com/rpgs/arcana/mixin/ReleaseNativeInputMixin": [
    {
      "name": "arcana$consume",
      "descriptor": "(Lio/redspace/ironsspellbooks/player/ExtendedKeyMapping;)Z",
      "target": "Lio/redspace/ironsspellbooks/player/ExtendedKeyMapping;consume()Z",
      "callName": "consume",
      "fallbacks": 1
    }
  ],
  "dev/pathbound/codex/mixin/IronStaffCastKeyGuard": [
    {
      "name": "pathbound$reserveStaffWheel",
      "descriptor": "(Lio/redspace/ironsspellbooks/player/ExtendedKeyMapping;)Z",
      "target": "Lio/redspace/ironsspellbooks/player/ExtendedKeyMapping;consume()Z",
      "callName": "consume",
      "fallbacks": 1
    }
  ],
  "dev/xzcnox/tensuramagic/mixin/CoreFocusRetentionMixin": [
    {
      "name": "tensura$keepTrueDragonCore",
      "descriptor": "(Lnet/minecraft/world/inventory/Slot;I)Lnet/minecraft/world/item/ItemStack;",
      "target": "Lnet/minecraft/world/inventory/Slot;m_6201_(I)Lnet/minecraft/world/item/ItemStack;",
      "callName": "m_6201_",
      "fallbacks": 1
    }
  ],
  "com/igoa/issspellresearch/mixin/ScrollForgeResultSlotMixin": [
    {
      "name": "issspell_research$useReport",
      "descriptor": "(Lnet/minecraft/world/inventory/Slot;I)Lnet/minecraft/world/item/ItemStack;",
      "target": "Lnet/minecraft/world/inventory/Slot;remove(I)Lnet/minecraft/world/item/ItemStack;",
      "callName": "m_6201_",
      "fallbacks": 1
    }
  ],
  "com/cappleapple/temponottime/mixin/SpellBarOverlayMixin": [
    {
      "name": "temponottime$getVisibleSpellCount",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/magic/SpellSelectionManager;)I",
      "target": "Lio/redspace/ironsspellbooks/api/magic/SpellSelectionManager;getSpellCount()I",
      "fallbacks": 0,
      "isStatic": false
    },
    {
      "name": "temponottime$generateVisibleSlotLocations",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/magic/SpellSelectionManager;II)V",
      "target": "Lio/redspace/ironsspellbooks/player/ClientRenderCache;generateRelativeLocations(Lio/redspace/ironsspellbooks/api/magic/SpellSelectionManager;II)V",
      "fallbacks": 0,
      "isStatic": true
    },
    {
      "name": "temponottime$getVisibleSpells",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/magic/SpellSelectionManager;)Ljava/util/List;",
      "target": "Lio/redspace/ironsspellbooks/api/magic/SpellSelectionManager;getAllSpells()Ljava/util/List;",
      "fallbacks": 0,
      "isStatic": false
    },
    {
      "name": "temponottime$getVisibleSelectionIndex",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/magic/SpellSelectionManager;)I",
      "target": "Lio/redspace/ironsspellbooks/api/magic/SpellSelectionManager;getGlobalSelectionIndex()I",
      "fallbacks": 0,
      "isStatic": false
    }
  ],
  "dev/pathbound/codex/mixin/CompactSpellBar": [
    {
      "name": "arcane$onlyCurrent",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/magic/SpellSelectionManager;)Ljava/util/List;",
      "target": "Lio/redspace/ironsspellbooks/api/magic/SpellSelectionManager;getAllSpells()Ljava/util/List;",
      "fallbacks": 0,
      "isStatic": false
    },
    {
      "name": "arcane$highlightCompactSlot",
      "descriptor": "(Lio/redspace/ironsspellbooks/api/magic/SpellSelectionManager;)I",
      "target": "Lio/redspace/ironsspellbooks/api/magic/SpellSelectionManager;getGlobalSelectionIndex()I",
      "fallbacks": 0,
      "isStatic": false
    }
  ]
};

function initializeCoreMod() {
    var O = Java.type('org.objectweb.asm.Opcodes');
    var Type = Java.type('org.objectweb.asm.Type');
    var ArrayList = Java.type('java.util.ArrayList');
    var MethodNode = Java.type('org.objectweb.asm.tree.MethodNode');
    var InsnNode = Java.type('org.objectweb.asm.tree.InsnNode');
    var IntInsnNode = Java.type('org.objectweb.asm.tree.IntInsnNode');
    var TypeInsnNode = Java.type('org.objectweb.asm.tree.TypeInsnNode');
    var MethodInsnNode = Java.type('org.objectweb.asm.tree.MethodInsnNode');
    var VarInsnNode = Java.type('org.objectweb.asm.tree.VarInsnNode');
    var IincInsnNode = Java.type('org.objectweb.asm.tree.IincInsnNode');
    var FrameNode = Java.type('org.objectweb.asm.tree.FrameNode');
    var OP = 'com/llamalad7/mixinextras/injector/wrapoperation/Operation';
    var WRAP = 'Lcom/llamalad7/mixinextras/injector/wrapoperation/WrapOperation;';
    var REDIRECT = 'Lorg/spongepowered/asm/mixin/injection/Redirect;';

    function value(annotation, key) {
        if (annotation == null || annotation.values == null) return null;
        for (var i = 0; i < annotation.values.size(); i += 2)
            if (String(annotation.values.get(i)) === key) return annotation.values.get(i + 1);
        return null;
    }
    function annotation(method, descriptor) {
        var lists = [method.visibleAnnotations, method.invisibleAnnotations];
        for (var n = 0; n < lists.length; n++) if (lists[n] != null)
            for (var i = 0; i < lists[n].size(); i++)
                if (String(lists[n].get(i).desc) === descriptor) return lists[n].get(i);
        return null;
    }
    function frameType(type) {
        switch (type.getSort()) {
            case Type.BOOLEAN: case Type.BYTE: case Type.CHAR: case Type.SHORT: case Type.INT: return O.INTEGER;
            case Type.FLOAT: return O.FLOAT;
            case Type.LONG: return O.LONG;
            case Type.DOUBLE: return O.DOUBLE;
            case Type.ARRAY: return type.getDescriptor();
            case Type.OBJECT: return type.getInternalName();
        }
        throw new Error('Unexpected local type');
    }
    function width(type) { return type === O.LONG || type === O.DOUBLE ? 2 : 1; }
    function framePlans(owner, method, slot) {
        var previous = new ArrayList();
        if ((method.access & O.ACC_STATIC) === 0) previous.add(owner);
        var args = Type.getArgumentTypes(String(method.desc));
        for (var a = 0; a < args.length; a++) previous.add(frameType(args[a]));
        var plans = [];
        var snapshot = null;
        // Nashorn resolves FrameNode.type to AbstractInsnNode.getType() (14).
        // Read the actual frame kind through ASM's visitor API instead.
        var Capture = Java.extend(MethodNode, {visitFrame: function(kind, count, locals, stackCount, stack) {
            var frameLocals = new ArrayList(), frameStack = new ArrayList();
            if (locals != null) for (var l = 0; l < count; l++) frameLocals.add(locals[l]);
            if (stack != null) for (var s = 0; s < stackCount; s++) frameStack.add(stack[s]);
            snapshot = {kind: kind, count: count, locals: frameLocals, stack: frameStack};
        }});
        var capture = new Capture(O.ASM9);
        for (var i = method.instructions.getFirst(); i != null; i = i.getNext()) if (i instanceof FrameNode) {
            i.accept(capture);
            var original = new ArrayList(previous);
            if (snapshot.kind === O.F_NEW || snapshot.kind === O.F_FULL) original = new ArrayList(snapshot.locals);
            else if (snapshot.kind === O.F_APPEND) original.addAll(snapshot.locals);
            else if (snapshot.kind === O.F_CHOP) {
                for (var remove = 0; remove < snapshot.count; remove++) original.remove(original.size() - 1);
            } else if (snapshot.kind !== O.F_SAME && snapshot.kind !== O.F_SAME1) throw new Error('Unexpected frame kind');
            previous = original;
            var extended = new ArrayList(original), cursor = 0, index = 0;
            while (index < extended.size() && cursor < slot) cursor += width(extended.get(index++));
            if (cursor > slot) throw new Error('Operation bisects a wide local');
            while (cursor < slot) { extended.add(O.TOP); cursor++; index++; }
            extended.add(index, OP);
            var replacement = new MethodNode();
            replacement.visitFrame(O.F_NEW, extended.size(), extended.toArray(), snapshot.stack.size(), snapshot.stack.toArray());
            plans.push({frame: i, replacement: replacement.instructions.getFirst()});
        }
        return plans;
    }
    function box(code, type) {
        var owner = null;
        switch (type.getSort()) {
            case Type.BOOLEAN: owner = 'java/lang/Boolean'; break;
            case Type.INT: owner = 'java/lang/Integer'; break;
            case Type.FLOAT: owner = 'java/lang/Float'; break;
            case Type.LONG: owner = 'java/lang/Long'; break;
            case Type.DOUBLE: owner = 'java/lang/Double'; break;
            case Type.OBJECT: case Type.ARRAY: return;
            default: throw new Error('Unsupported primitive argument');
        }
        code.add(new MethodInsnNode(O.INVOKESTATIC, owner, 'valueOf', '(' + type.getDescriptor() + ')L' + owner + ';', false));
    }
    function helper(name, inputs, result) {
        var desc = '(';
        for (var n = 0; n < inputs.length; n++) desc += inputs[n].getDescriptor();
        desc += 'L' + OP + ';)' + result.getDescriptor();
        var method = new MethodNode(O.ASM9, O.ACC_PRIVATE | O.ACC_STATIC | O.ACC_SYNTHETIC, name, desc, null, null);
        method.visitAnnotation('Lorg/spongepowered/asm/mixin/Unique;', true);
        var slot = 0;
        for (var j = 0; j < inputs.length; j++) slot += inputs[j].getSize();
        var code = method.instructions;
        code.add(new VarInsnNode(O.ALOAD, slot));
        code.add(new IntInsnNode(O.BIPUSH, inputs.length));
        code.add(new TypeInsnNode(O.ANEWARRAY, 'java/lang/Object'));
        var local = 0;
        for (var k = 0; k < inputs.length; k++) {
            code.add(new InsnNode(O.DUP)); code.add(new IntInsnNode(O.BIPUSH, k));
            code.add(new VarInsnNode(inputs[k].getOpcode(O.ILOAD), local)); box(code, inputs[k]);
            code.add(new InsnNode(O.AASTORE)); local += inputs[k].getSize();
        }
        code.add(new MethodInsnNode(O.INVOKEINTERFACE, OP, 'call', '([Ljava/lang/Object;)Ljava/lang/Object;', true));
        if (result.getSort() === Type.VOID) { code.add(new InsnNode(O.POP)); code.add(new InsnNode(O.RETURN)); }
        else if (result.getSort() === Type.OBJECT || result.getSort() === Type.ARRAY) {
            code.add(new TypeInsnNode(O.CHECKCAST, result.getInternalName()));
            code.add(new InsnNode(O.ARETURN));
        } else {
            var owner = result.getSort() === Type.BOOLEAN ? 'java/lang/Boolean' : result.getSort() === Type.FLOAT ? 'java/lang/Float' : 'java/lang/Integer';
            code.add(new TypeInsnNode(O.CHECKCAST, owner));
            code.add(new MethodInsnNode(O.INVOKEVIRTUAL, owner, result.getSort() === Type.BOOLEAN ? 'booleanValue' : result.getSort() === Type.FLOAT ? 'floatValue' : 'intValue', '()' + result.getDescriptor(), false));
            code.add(new InsnNode(result.getOpcode(O.IRETURN)));
        }
        method.maxLocals = slot + 1; method.maxStack = 8;
        return method;
    }
    function plan(owner, method, contract) {
        if (String(method.desc) !== contract.descriptor) return null;
        if (method.visibleParameterAnnotations != null || method.invisibleParameterAnnotations != null ||
            method.visibleLocalVariableAnnotations != null || method.invisibleLocalVariableAnnotations != null) return null;
        var redirect = annotation(method, REDIRECT);
        if (redirect == null) return null;
        var at = value(redirect, 'at');
        if (String(value(at, 'value')) !== 'INVOKE' || String(value(at, 'target')) !== contract.target) return null;
        var text = contract.target, semi = text.indexOf(';'), paren = text.indexOf('(');
        var targetOwner = text.substring(1, semi), targetName = text.substring(semi + 1, paren), desc = text.substring(paren);
        var calls = [];
        for (var insn = method.instructions.getFirst(); insn != null; insn = insn.getNext())
            if (insn instanceof MethodInsnNode && String(insn.owner) === targetOwner &&
                (String(insn.name) === targetName || (contract.callName != null && String(insn.name) === contract.callName)) && String(insn.desc) === desc) calls.push(insn);
        if (calls.length !== contract.fallbacks) return null;
        var inputs = [], args = Type.getArgumentTypes(desc), isStatic = calls.length === 0 ? contract.isStatic : calls[0].getOpcode() === O.INVOKESTATIC;
        if (!isStatic) inputs.push(Type.getObjectType(targetOwner));
        for (var a = 0; a < args.length; a++) inputs.push(args[a]);
        for (var c = 1; c < calls.length; c++) if ((calls[c].getOpcode() === O.INVOKESTATIC) !== isStatic) return null;
        var parameters = Type.getArgumentTypes(String(method.desc));
        if (parameters.length < inputs.length) return null;
        var slot = (method.access & O.ACC_STATIC) !== 0 ? 0 : 1;
        for (var p = 0; p < inputs.length; p++) {
            if (!parameters[p].equals(inputs[p])) return null;
            slot += inputs[p].getSize();
        }
        var result = Type.getReturnType(desc);
        if (result.getSort() !== Type.VOID && result.getSort() !== Type.BOOLEAN && result.getSort() !== Type.INT && result.getSort() !== Type.FLOAT && result.getSort() !== Type.OBJECT && result.getSort() !== Type.ARRAY) return null;
        var extended = '(';
        for (var param = 0; param < parameters.length; param++) {
            if (param === inputs.length) extended += 'L' + OP + ';';
            extended += parameters[param].getDescriptor();
        }
        if (parameters.length === inputs.length) extended += 'L' + OP + ';';
        extended += ')' + Type.getReturnType(String(method.desc)).getDescriptor();
        return {method: method, annotation: redirect, slot: slot, calls: calls, descriptor: extended,
            frames: framePlans(owner, method, slot), helper: helper('ah$cooperative$' + String(method.name).replace(/\$/g, '_'), inputs, result)};
    }
    function transform(node) {
        var contracts = CAST_CONTRACTS[String(node.name)], plans = [];
        if (contracts == null) return node;
        for (var c = 0; c < contracts.length; c++) {
            var method = null;
            for (var m = 0; m < node.methods.size(); m++) if (String(node.methods.get(m).name) === contracts[c].name) {
                if (method != null) { print('AH_CASTING_BRIDGE_UNSUPPORTED ' + node.name); return node; }
                method = node.methods.get(m);
            }
            if (method == null) { print('AH_CASTING_BRIDGE_UNSUPPORTED ' + node.name); return node; }
            if (annotation(method, WRAP) != null) continue;
            var prepared = plan(String(node.name), method, contracts[c]);
            if (prepared == null) { print('AH_CASTING_BRIDGE_UNSUPPORTED ' + node.name + '.' + method.name); return node; }
            plans.push(prepared);
        }
        // Validate every handler before touching any existing node.
        for (var n = 0; n < plans.length; n++) {
            var prepared = plans[n], method = prepared.method;
            for (var i = method.instructions.getFirst(); i != null; i = i.getNext()) {
                if (i instanceof VarInsnNode && i['var'] >= prepared.slot) i['var']++;
                if (i instanceof IincInsnNode && i['var'] >= prepared.slot) i['var']++;
            }
            if (method.localVariables != null) for (var v = 0; v < method.localVariables.size(); v++)
                if (method.localVariables.get(v).index >= prepared.slot) method.localVariables.get(v).index++;
            for (var f = 0; f < prepared.frames.length; f++) {
                var frame = prepared.frames[f]; method.instructions.set(frame.frame, frame.replacement);
            }
            method.desc = prepared.descriptor; method.signature = null; method.parameters = null;
            prepared.annotation.desc = WRAP; node.methods.add(prepared.helper);
            for (var invoke = 0; invoke < prepared.calls.length; invoke++) {
                var call = prepared.calls[invoke];
                method.instructions.insertBefore(call, new VarInsnNode(O.ALOAD, prepared.slot));
                method.instructions.set(call, new MethodInsnNode(O.INVOKESTATIC, node.name, prepared.helper.name, prepared.helper.desc, false));
            }
            method.maxLocals++; method.maxStack++;
        }
        // Pathbound intentionally owns the global compact presentation. Run it last
        // while retaining Tempo's independent casting and slot-management hooks.
        var classPriority=String(node.name)==='jp/aquafactory/apprenticecodex/mixin/TooltipsUtilsMixin'?1100:900;
        if(plans.length>0 && (String(node.name)==='dev/pathbound/codex/mixin/CompactSpellBar'||String(node.name)==='jp/aquafactory/apprenticecodex/mixin/TooltipsUtilsMixin') && node.invisibleAnnotations!=null) {
            for(var i=0;i<node.invisibleAnnotations.size();i++){var a=node.invisibleAnnotations.get(i);if(String(a.desc)==='Lorg/spongepowered/asm/mixin/Mixin;'){
                var found=false;for(var j=0;a.values!=null&&j<a.values.size();j+=2)if(String(a.values.get(j))==='priority'){a.values.set(j+1,classPriority);found=true;}
                if(!found){a.values.add('priority');a.values.add(classPriority);}
            }}
        }
        if (plans.length > 0) print('AH_CASTING_BRIDGE_APPLIED ' + node.name + ' handlers=' + plans.length);
        return node;
    }
    var transformers = {};
    for (var name in CAST_CONTRACTS) {
        transformers['arcane_horizons_cast_' + name.replace(/[\/$]/g, '_')] = {
            target: {type: 'CLASS', name: name.replace(/\//g, '.')}, optional: true, transformer: transform
        };
    }
    return transformers;
}
