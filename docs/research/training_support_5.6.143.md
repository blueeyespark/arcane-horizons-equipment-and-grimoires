# Support training measurements: 5.6.143

Open Chapters > Practice > Training Chamber. Choose Bare, Armored or Burst and 30/60/120 seconds; Shift-START. Close the book to cast, then reopen and REFRESH. Keep the same identified Grimoire carried and stay within the practice target's range. Native costs, cooldowns and effects still apply.

Existing configurable field practice now measures native healing and the owner's native mana pool alongside casts, spell variety, damage and elapsed time. This is the supported core of original #4. It does not complete #3's durable healing/defensive trials.

Healing: the installed Iron 3.16.3 SpellHealEvent API supplies caster, recipient, amount and school, but no spell ID. The native HealSpell implementation posts this event and then invokes LivingEntity.heal. An event proposal must be followed by exactly one matching positive uncanceled Forge heal, stable health maximum, and the expected actual clamped HP increase. Record at the session sampler only while the owner/book/dimension/range identity remains valid. Self or a loaded nearby recipient can count. A second proposal, unrelated heal, damage window, cancellation, unload, stale sample or health-scale change is rejected. Effigy restoration is excluded. Unknown paths are not reconstructed.

Mana: capture the actual native MagicData pool at session start, then read it once per game tick. Sum net decreases and increases separately. These are pool changes, including regeneration/equipment/other effects; simultaneous changes may cancel each other. They are not gross per-spell mana costs. Unavailable/nonfinite/changing native data or skipped/reversed time marks coverage incomplete. A backward clock never replays intervals. An end-of-duration sample is bounded to the session deadline; stop does not commit pending measurements. Counters freeze on stop; restart/disconnect clears ephemeral sessions. No native mana is changed by instrumentation.

Bounds: at most 64 sessions, 8 pending recipient heals per owner, existing hit/count and 10,000,000 amount caps, school IDs limited to 192 characters and mana samples limited to 2400. The strict snapshot includes validated support counters and correlated book/request identity. Protocol 70 requires matching clients/server. No saved-data schema migration or reward changes.

Tests and final artifact/install verification are recorded below after the release run. Full-pack visual/input and real multiplayer acceptance remain pending.

Validation: **1423/1423 required server tests passed**, exit 0 and BUILD SUCCESSFUL (`build/verification-5.6.143-release.log`). Coverage includes an actual Iron Heal cast, full-health/generic/canceled/mixed healing, loaded recipient/caster ownership, unload/max-health changes, lost-book/stop behavior, real native mana-pool changes, duplicate sampling, rollback recovery and response/packet preservation.

Delivery: 5.6.143 installed and SHA256-verified in Magic Test, Yay Test Pack and Magic Play Test, exactly one active jar per profile. Prior 5.6.142 jars are retained under disabled_previous_versions. SHA256: 46D21A1A6499A1D4071B4D67D4BEEB6C55DFE3C629970B251C1800D0646BA3B8. Restart required to load it. Live visual/input and multiplayer acceptance remain pending.
