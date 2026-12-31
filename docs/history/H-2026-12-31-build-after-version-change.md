---
id: H-2026-12-31-build-after-version-change
title: make build passes after a change of the version
adrs: [ADR-0007]
skills: [r-plan, r-develop, r-review, r-record, r-jvm, r-shell]
roadmap: []
proposals: []
---

# make build passes after a change of the version

## Plan

After a change of the version, `make build` passes, and the image gets the JAR of the current version. Out of scope: `make clean`, which does not remove `webservice/build`.

The owner reported on 2026-12-31 that `make images` of OrgMe stops at erechnung. The recipe of Odisee has the same fault: `webservice/build/libs` keeps the JAR of each earlier version, and the recipe stopped without a message when it found more than one. Reproduced: a build as 2.6.0 and then as 2.6.1 stops with `_build` Error 1.

- size: small, because the change touches 3 files outside `docs/` and fewer than 50 lines.

## Develop

`r-jvm`, `r-shell`. The new Gradle task `:webservice:distJar` copies the output of `bootJar` to `build/dist/application.jar`. The recipe that searched `webservice/build/libs` is gone.
Decided: nothing without the owner.
Missed check: no test built a second version in one folder.

## Review

All six gates passed in Podman, also `integration` with LibreOffice. 1 test of `make test` is skipped, as before.
- security: no secret in the diff, no listener, no input.
- privacy: no personal data.
- ux-ui-design: no screen.
- api-design: no route.
- observability: the step that failed without a message is gone.
- performance: one copy of the JAR as before.
- method rule, names: kept.
- Left alone: `PackagingTest` reads the Makefile only and does not build the JAR, because that makes `make test` slower. `make clean` leaves `webservice/build` in place.
- plan: proven: `make build` passes after a change of the version, by a build as 2.6.0, a build as 2.6.1, and then `make build` as 2.6.0 with both JARs in `webservice/build/libs`.
- plan: proven: the image gets the JAR of the current version. In the same run, `cmp` found `build/dist/application.jar` equal to `webservice-2.6.0.jar`.
regression: `testMakeBuildLeavesTheChoiceOfTheJarToGradle` failed on the old Makefile.
Not run: `make images` on a Mac with this change.
