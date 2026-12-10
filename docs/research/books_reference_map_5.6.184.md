# Workspace book references - 5.6.184

Read-only profile: C:/Users/YOUR_USERNAME/curseforge/minecraft/Instances/books/mods. The audit inventory is retained in build/books-reference-179/manifest.json, with jar hashes and exact matching resource/class paths.

Installed book references are Patchouli 1.20.1-85-FORGE and Modonomicon 1.20.1-forge-1.79.3, plus Blood Magic's Patchouli guide and Enchanted's authored Patchouli books. GeckoLib, SmartBrainLib and State Observer are the other three installed dependency jars. Seven jars were inventoried. Six selected framework screen classes received detailed bytecode inspection: Patchouli GuiBookLanding, GuiBookCategory and GuiBookEntry; Modonomicon BookOverviewScreen, BookContentScreen and BookCategoryScreen. The purple Patchouli book texture and Modonomicon content texture were inspected visually. This is targeted inspection, not behavioral certification of every framework feature.

The references inform separate facing pages, contextual left-page material, icon destinations, consistent gutters and bounded page turns. No foreign artwork, implementation classes or runtime dependencies were copied into our release.

Current implementation: 11 compact book screens now share the original Archive renderer/scale, including Notebook, Reactions, Library, private observation reading and both milestone/unlock flows. Reports and catalogs use whole-page turns. The shared selected-tab renderer uses the existing purple/gold treatment. Existing unlock and server transaction rules remain authoritative.

Storage exception: its Index entry follows the book navigation, while the terminal and movable workstations retain their storage-specific layout.

Remaining work: dense book editor workspaces still need individual compact/paginated reflow with their actual control and hit areas moved together. Keeping those existing forms intact does not count as completing the whole-book redesign. Live GUI-scale, resource-pack, pointer, keyboard and multiplayer acceptance remains pending.
