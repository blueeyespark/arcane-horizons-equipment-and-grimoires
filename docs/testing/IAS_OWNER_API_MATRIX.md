# Illage and Spillage Spellbooks owner API adapter

Candidate: `ias_spellbooks-1.1.0-1.20.1.jar`, mode `summon-owner-supplier`.

| Native Iron release | Original native API findings | Supplier adapter findings | Intended variant |
|---|---:|---:|---|
| 3.16.3 | 15 | 0 | Supplier adapter |
| 3.15.6 | 15 | 0 | Supplier adapter |
| 3.15.0 | 15 | 0 | Supplier adapter |
| 3.4.0.11 | 0 | 15 | Unmodified original |
| 3.4.0 | 0 | 15 | Unmodified original |

These are static checks against the actual native class/method/field surfaces, not runtime certificates. All ten comparisons completed without class parsing errors. Evidence: `build/addon-backports/IAS_OWNER_NATIVE_API_REVIEW.json`.

The adapter keeps the addon's original live `getSummoner` method references. It changes their lambda interface from the historical OwnerGetter to Supplier, with the correct erased Supplier return type, and updates the native targeting/following goal constructor descriptors. Four summon classes change. No entity, spell, goal, owner persistence routine, or resource is removed. Existing 3.4 native paths must retain their original jars.

Archive integrity and ASM stack/type verification passed: 33 classes, 305 methods. Candidate packaging failed closed on an earlier unsupported producer assumption; that assumption was replaced with adaptation of the addon's actual original lambda factories. This candidate is not installed and is not part of the current six-pack knockback probe plans.

November 12 runtime fixtures now pass on all four modern targets: Forge 47.4.10/Iron 3.16.3, Forge 47.4.28/Iron 3.16.3, Forge 47.4.0/Iron 3.15.6 and Forge 47.4.0/Iron 3.15.0. Each fixture constructs all four summon types through their real entity registry, invokes native owner goals, checks live supplier resolution before and after owner reassignment, and verifies owner UUID recovery after NBT save/reload. Expected targeting goals must remain present. These checks do not simulate combat or assert pathfinding success. The dependency needs the separately documented [proxy side-factory candidate](ILLAGE_PROXY_SIDE_FACTORY.md) to pass dedicated-server development initialization.

Completed results, input hashes and logs are indexed in `build/addon-backports/IAS_OWNER_RUNTIME_ACCEPTANCE.json`. No IAS jar is installed in historical packs 5 and 6; static compatibility there selects the original OwnerGetter path. Full-pack production-client startup, actual combat/follow behavior and multiplayer remain separate gates. These candidates remain uninstalled and do not certify every addon or Iron release.

Pack 1's isolated production client subsequently reached its title screen in 411 seconds with `5.6.207-dev`, the IAS supplier adapter, and the proxy side-factory candidate. Probe: `build/production-client-probes/pack-1-1794533133589869000/RESULT.json`. Candidate hashes match `NEXT_BUILD_PACK1_OVERRIDES.json`; the superseded Grimoire jar is absent only from that isolated copy. The exported native LivingEntity also passes the cooperative knockback composition verifier. This run predates the new pre-launch inventory snapshot support; its candidate hashes were compared against the test archives. The other five full-pack candidate combinations and gameplay remain pending. No user worlds were opened and installed profiles remain unchanged.
