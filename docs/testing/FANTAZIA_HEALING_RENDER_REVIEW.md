# Fantazia healing and render review

Fantazia 1.5.0 is still disabled in the six crash-repair profiles. These are native bytecode findings, not a completed repair.

Its MobEffect redirects call `AdvancedHealing.tryHeal` with a source-specific regeneration or instant-heal source. FoodData uses a natural-regeneration source. The advanced pipeline emits its own healing event, checks cancellation and invulnerability tags, applies Despair scaling, writes health directly, applies exhaustion, and handles particles. Calling vanilla `heal` in addition would duplicate healing and bypass or alter source-specific rules. Merely turning either redirect off would lose behavior.

Chronomancy 1.4's `BorrowedRegenerationEffectMixin` redirects the same vanilla regeneration call. It computes a factor for the current entity only when the effect is regeneration and multiplies the incoming amount before calling vanilla heal. A cooperative repair must pass this adjusted amount into Fantazia's existing source-specific pipeline, exactly once. It must also retain Chronomancy's standalone path and preserve instant-heal and food-regeneration behavior.

Fantazia's living-entity renderer separately skips the base model while evasion i-frames are active, or a sufficiently advanced dash is active. Apoli owns another redirect of the same model render. A cooperative rendering repair must preserve both the decision to skip and Apoli's rendering behavior when rendering proceeds. The unrelated red-tint and invisibility injections should remain intact.

Inspection inputs and javap output are preserved under `build/addon-backports/fantazia-review/`; redirect annotations are indexed in `FANTAZIA_REDIRECT_REVIEW.json`. Next acceptance needs actual composed native hooks plus healing amount/cancellation tests and render linkage, across the affected profile families. No Fantazia restoration is claimed here.
