---
id: H-2027-01-01-rename-to-odisee
title: The repository and the program are named odisee
adrs: [ADR-0004, ADR-0006]
skills: [r-plan, r-develop, r-review, r-shell, r-jvm, r-security, r-privacy, r-ux-ui-design, r-api-design, r-observability, r-performance]
roadmap: []
proposals: []
---

# The repository and the program are named odisee

## Plan

The program answers `odisee` as its name, and the image, the package, the local pod, and the demo folder use that name, while the four volumes of `make run` keep their names and their data. Out of scope: a move of volumes or data, `rbe/ralfskills` in `apm.yml`, the data folder of OrgMe, and a delete of old images.

- The request came on 2027-01-01 from the project RalfSkills. GitHub already answers `rbe/odisee` for `rbe/odisee26`.
- Start condition: nothing merges before rbe/orgme-contract has a tag with the new names. `CONTRACT_REF` moves to that tag in this change.
- Decided: the volumes keep the names `odisee26-var`, `odisee26-etc`, `odisee26-minio`, and `odisee26-keycloak`, because the request allows it and no data moves. If wrong: only the old name stays visible in `podman volume ls`.
- Declined: a command that copies the volumes, because it adds a step that can fail and gives no function.
- Question: may [ADR-0004](../adr/ADR-0004.md) and `shared/openapi.json` name `odisee`, and may this merge after the tag of rbe/orgme-contract? The owner chose the option "Approve, merge after the tag" on 2027-01-01.
- rule change: [ADR-0004](../adr/ADR-0004.md): "Approve, merge after the tag", 2027-01-01.
- size: normal, because 14 files change and the name in `/health` is a public interface.
- boundary: the Makefile owns the names of the image, the pod, and the volumes, `SubsystemHealth` owns the program name, and `demo-data.sh` writes only its two own folders.
- security: no new listener, no secret, no new input. A new command removes only the pod `odisee26-pod`.
- privacy: no personal data.
- ux-ui-design: no screen. The README names the switch of OrgMe.
- api-design: `GET /health` answers the same shape with the name `odisee`. `shared/openapi.json` changes with it. OrgMe needs the new contract first.
- observability: `make clean-volumes` names the pod that holds the volumes.
- performance: no data is read in a new way.

## Develop

The name changed in the Makefile, `apm.yml`, the image label, `SubsystemHealth`, `shared/openapi.json`, the demo data, the tests, and the documents. Skills: `r-shell` for the Makefile and `demo-data.sh`, `r-jvm` for the Groovy files.

- Found: the names of the volumes are fixed text and do not come from the address of `origin`, but the names of the pod and the container do. With the new address and the old pod still up, `make run` of the former Makefile failed with `address already in use`. Podman showed this with a stand-in image.
- Decided: `make run` and `make stop` also remove the pod `odisee26-pod`, and `make clean-volumes` refuses while either pod exists, because the old pod holds the same port and volumes. If wrong: a person who wants both pods at once must use another port and other volumes, which the former Makefile did not allow either.
- Shown with a stand-in image in Podman: two files written under the old pod were readable after `make run` under the new name, and `make clean-volumes` refused while a pod existed and deleted only after `make stop`.
- Decided: the Makefile sets `NAME = odisee`, so a clone whose `origin` has the former address uses the same pod, container, and launcher name. If wrong: another clone name has no effect on the local names.
- Decided: `make demo-data` leaves the folders `orgme/odisee26` and `to-import/odisee26` of an existing demo folder. The move of data in OrgMe belongs to rbe/orgme. If wrong: two old invoice templates stay in a demo folder.
- `CONTRACT_REF` is v0.19.0, the tag of rbe/orgme-contract whose rule 8 names `odisee` on port 8080. `make contract-check` passed against it.
- Missed check: the first CI run of this branch failed in `setup`. The Actions cache of the tool image is named by a checksum without the repository name, so CI loaded `localhost/odisee26-tools` and looked for `localhost/odisee-tools`. Each run after the rename on GitHub meets this, also on `master`. `TOOL_IMAGE_BUILD_ARGS` now puts the repository name into the checksum.

## Review

- Gates: `editorconfig`, `format`, `lint`, `test`, and `coverage` passed. `integration` did not run here because it starts containers. CI runs it. Skipped tests: 1, `OfficeProcessTest`, which carries `@Ignore` without a reason since before this change and proves no rule of it.
- security: no secret, no new listener, no new input. The one new command removes the pod that the plan names.
- privacy: does not apply, because the change handles no personal data.
- ux-ui-design: does not apply, because the change has no screen.
- api-design: `GET /health` and `shared/openapi.json` changed together. The finding that no test compared them is fixed: `testHealthAnswersTheNameAndContractOfTheOpenApiFile`.
- observability: the finding that a failed removal of the former pod was silent is fixed. The target prints one line, and a failure stops it.
- Fixed: Gradle did not count `shared/openapi.json` as an input of the unit tests, so an edit of only that file could skip the new test.
- performance: does not apply, because no data is read in a new way.
- Fixed: the local names came from the address of `origin`, so a clone with the former address kept the old names. `NAME` is fixed now.
- plan: proven: the program answers `odisee`, `SubsystemContractTest`.
- plan: proven: the image, the package, the pod, the container, and the launcher are named `odisee`, `make -n` and a run with a stand-in image.
- plan: proven: the demo folder is named `odisee`, `DemoDataTest`.
- plan: proven: the four volumes keep their names and their data, a run with a stand-in image: a file written under the former pod was readable after `make run`.
- plan: proven: `make run` and `make stop` remove the former pod, and `make clean-volumes` refuses while a pod exists, the same run.
- plan: proven: `CONTRACT_REF` is v0.19.0, `make contract-check`.
- plan: proven: CI builds its own tool image after the rename, the job `setup` of the second CI run passed.
- regression: none, this change fixes no fault of the program.
- Left alone: the full `make run` with the real images did not run. The image `ghcr.io/rbe/odisee` exists only after the next publish, and older images stay under the former name.
