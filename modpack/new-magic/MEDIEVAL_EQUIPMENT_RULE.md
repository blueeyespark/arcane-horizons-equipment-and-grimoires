# Optional native medieval equipment rule

Implemented in Arcane Horizons `5.1.0-gateway.14-dev`, product ID
`school_equipment_complements`. The standalone mod defaults to **off**. This
medieval pack supplies an owned default configuration enabling it for new worlds.
No provider jar, provider config, recipe JSON or loot table is edited. No
scripting mod is required for this feature.

Operators (permission level 2) can run:

```text
/arcane-medieval status
/arcane-medieval on
/arcane-medieval off
```

The command saves our setting in the current world's own server config:
`serverconfig/school_equipment_complements-medieval-server.toml`. The pack's
`defaultconfigs/` file supplies a starting value for new worlds; it does not
overwrite existing worlds' server configs. Existing worlds can enable the rule
with the command. In a dedicated server console, omit the leading slash.

```toml
[medievalEquipment]
enabled = true
blockedItems = ["cataclysm:laser_gatling", "cataclysm:wither_assault_shoulder_weapon", "cataclysm:void_assault_shoulder_weapon", "cataclysm:meat_shredder"]
```

The configurable list accepts up to 256 exact item IDs. Absent optional items
are harmless. These four defaults restrict advanced player weapons while
retaining Cataclysm's fantasy encounters and content. This is an equipment rule,
not a replacement of every boss attack, effect or visual theme.

While enabled, server-side guards reject use/attacks, filter crafting lookups,
generated loot and nonplayer drops, and remove matching Grimoire shop offers.
Clients receive an authoritative snapshot; creative contents and our optional
JEI integration hide the configured items. A setting change resends recipes so
clients that logged in while enabled can recover them when disabled. Reopen
crafting screens after changing the rule.

The original recipe maps and item registrations stay intact. Existing inventory
items and their NBT are preserved, including player-owned death drops. Turning
the setting off restores normal acquisition/use and cached shop offers. This is
not an inventory purge or a security boundary against operators using commands.

Both sides need Gateway 14: its network protocol is 102, preventing older
clients from accepting an unknown snapshot packet. The profile installer backs
up the previous owner jar; reference packs are left unchanged.

Native regression exercises on/off behavior with a real vanilla recipe, cached
recipe lookup, registered global loot modifier, use/attack events, shop cache,
player drops, saved-item NBT and bounded snapshot encoding. Production smoke
checks the reobfuscated jar, all four resolved Cataclysm IDs, operator commands,
data loading and a disposable Forgotten Realm chunk. Client visibility,
rendering and live multiplayer remain playtest items.

## 0.8 New Magic profile addition

The 0.8 pack-authored default also includes Born in Chaos' Pumpkin Pistol,
`born_in_chaos_v1:pumpkinhandgun`. This uses the same native configurable rule,
including recipe, use, loot, shop and client visibility enforcement. The global
operator on/off commands restore or suppress all configured IDs. Provider files
are preserved. Existing per-world server settings remain authoritative.
