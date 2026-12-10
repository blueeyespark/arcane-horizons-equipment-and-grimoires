# Illage and Spillage proxy factory check

The isolated dedicated-server fixture exposed a startup error in Respillaged 1.2.8 before IAS Spellbooks tests ran. Forge's development-only `DistExecutor.validateSafeReferent` evaluates both outer factories supplied to `safeRunForDist`. Evaluating the client factory resolves `ClientProxy`, which Forge rejects on `DEDICATED_SERVER`.

The local `illage-dist-factory` candidate changes exactly one call in `IllageAndSpillage.<init>` from `safeRunForDist` to `unsafeRunForDist`, retaining its descriptor, both original factory lambdas, the selected proxy, and subsequent initialization. The latter Forge API still dispatches by the actual physical side. It omits development validation of the opposite-side factory. This does not strip client annotations or load client code on the server.

The transformation refuses any other class, descriptor, method, or call count. Every other class and resource remains byte-identical. Both this candidate and the IAS owner adapter pass archive integrity and ASM stack/type verification (407 classes, 3,745 methods combined). Runtime results are stored under `build/addon-candidate-runs/ias-owner-*/RESULT.json`.

The first failed fixture remains available at `ias-owner-1794512394437426800`. A later run logged a successful test but was interrupted before Gradle completed; it is not a completed fixture certificate. Only results with a final successful Gradle exit and the expected completed test count are accepted.

These are workspace candidates, not changes installed in the six profiles and not yet a distributable Arcane Horizons bridge. Dedicated-server fixture success does not certify production-client rendering or full gameplay.
