# Notebook native interactions: 5.6.142

Open Spell Notebook > REACTIONS, or Ctrl+R. Save an edited annotation first. Use Ctrl+F to filter, mouse wheel or PREV/NEXT to read, and REFRESH after discovering a reaction. A matching filter retains the reaction heading and all its effect details. RETURN preserves the parent Notebook.

Atlas 1.88.0 public server API was inspected from the installed jar: SpellAtlasApi.reactions(ServerPlayer) returns a copied player-owned discovery set; Reactions.active() returns active reaction records. IDs are full resource identifiers. Reaction.first/second are school groups, including the native wildcard, not spell IDs. Public Effect record fields are authored parameters and do not represent measured damage. The adapter never invokes discovery, points, mastery or effect mutators.

Only discovered IDs receive definition details. Retired or disabled definitions retain their historical discovery ID with an explicit unavailable notice. No inference associates a saved casting sequence with a triggered reaction. A provider discovery record may also originate through provider-authorized paths; this reader does not fabricate an activation timestamp or causal cast sequence.

Safety: carried persistent book identity, server-side API reads, one-second refresh throttle, correlated book/request response, timeout/late-reply rejection, immutable sanitized bounded reports, max 64 displayed records/1024 native definitions/8 effects per definition and 256 KiB text budget. Unsupported data/API fails explicitly; no partial malformed report is treated as confirmed. No saved-data schema changes. Network protocol 69 requires matching builds on clients/server.

Validation: 1411/1411 required server regressions passed in build/verification-5.6.142-final.log. New coverage includes earned-only disclosure, inactive history, empty history, malformed effects/keys/duplicates, wildcard schools, bounds, request/reply identities and the installed Atlas record shape/current loaded definitions. The final client filter grouping was compiled afterward. Live full-pack visual/input and multiplayer acceptance remain pending in Magic Test, Yay Test Pack and Magic Play Test.
