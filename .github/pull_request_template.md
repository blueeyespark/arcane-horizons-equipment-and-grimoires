## Summary

<!-- Describe the change and its user-visible effect. -->

## Verification

- [ ] `./gradlew --no-daemon verifyDependencyManifest check build`
- [ ] `python tools/validate_project_inputs.py`
- [ ] Applicable headless GameTests or a clear explanation of why they could not run
- [ ] Full-pack/client/multiplayer acceptance explicitly reported as pending unless performed

## Compatibility and persistence

- [ ] Modern and historical Iron API families remain accounted for
- [ ] Yay target versions and scope/deferrals are preserved
- [ ] Data/config/world migration impact is described
- [ ] No third-party archive, modpack, save, or player configuration was modified or redistributed
- [ ] No gameplay behavior change outside the stated scope

## Release

- [ ] No public CurseForge release is requested by this pull request
- [ ] No license change is included without owner approval
