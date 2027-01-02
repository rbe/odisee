---
id: H-2027-01-02-one-version
title: The version stands in apm.yml
adrs: [ADR-0007]
skills: [r-plan, r-develop, r-jvm, r-shell, r-review, r-release]
roadmap: [W-2027-01-02-a82]
proposals: []
---

# The version stands in apm.yml

## Plan

Gradle and `ExtensionArchiveTest` read the project version from `apm.yml`, and a unit test fails when `info.version` of `shared/openapi.json` differs. Out of scope: a new version, the examples in the documents, and the name of the default branch.

- size: normal, because the change touches more than 3 files.
- boundary: `apm.yml` owns the version. `build.gradle.kts` reads it once and gives it to the modules. `shared/openapi.json` stays a static file, and a test compares it.
- Question: should the repeated version numbers go, with a check of the one that must stay? The owner chose "Yes, remove the copies" on 2027-01-02.
- rule change: [ADR-0007](../adr/ADR-0007.md): "Yes, remove the copies", 2027-01-02.
- Result: a build without a valid version in `apm.yml` stops with a message that names the file and the form.
- security: no listener, no secret, no outside input.
- privacy: no personal data.
- ux-ui: no screen and no control.
- api: no route, body, or status code changes.
- observability: one new error message of the build, which names the file and the expected form.
- performance: the build reads one small file more.

## Develop

`build.gradle.kts` reads the version from `apm.yml`, and the modules get it as before. `ExtensionArchiveTest` compares the fallback version with `apm.yml`. The new `OpenApiVersionTest` compares `info.version` of `shared/openapi.json` with `apm.yml`. Both test tasks name `apm.yml` as an input, so Gradle runs them again after a change of the version. [ADR-0007](../adr/ADR-0007.md) has the rule, and the pipeline rules name the files to change. `ExtensionArchiveTest` also compares MAJOR.MINOR in the Basic module `_Global.xba` with `apm.yml`, and its test task names the folder `ext/` as an input. r-jvm was the language skill for the Gradle, Java, and Groovy files, and r-shell for the comment in the Makefile.

Trials with Gradle: with 3.0.1 only in `shared/openapi.json`, `OpenApiVersionTest` failed. With `version: x` in `apm.yml`, the build stopped with the message that names the file and the form. With 3.0.1 in both files, both tests passed and Gradle printed the version 3.0.1. With `Odisee 3.1` in `_Global.xba`, `ExtensionArchiveTest` failed.

Failed: a first trial of that test without `ext/` as an input, because Gradle did not run the test again. `r-review` runs the gates.

- Decided: `_Global.xba` keeps its MAJOR.MINOR and a test compares it, because LibreOffice Basic cannot read `apm.yml` and template developers use the library. If wrong: a new minor version needs one edit more.

## Review

- security: no listener, secret, command, or outside input. Gradle accepts only MAJOR.MINOR.PATCH from `apm.yml`.
- privacy: no personal data in the diff.
- ux-ui: not applicable, no screen, control, or visual changes.
- api-design: not applicable, no route, body, status code, or export changes.
- observability: the one new build error names `apm.yml` and the expected line.
- performance: the build reads one small file more. No gain is claimed.
- [ADR-0007](../adr/ADR-0007.md): gains one rule on the version, which the line `rule change:` covers.

Gates: `make gates` passed with `TOOLS=host`: editorconfig, format, lint, test, and coverage. `make test-changed` passed. `make integration` did not run, because it starts containers. CI runs it. One test was skipped, `OfficeProcessTest.shouldStartOfficeProcess`, which has `@Ignore` on the default branch too and proves no id of this change.

Findings: `r-reviewer` found that the Basic module `_Global.xba` holds MAJOR.MINOR too, while the texts said that only `shared/openapi.json` repeats the version. Fixed with a test and with the texts, and a second review confirmed the fix.

Left alone: the two assertions on `_Global.xba` have no message of their own, because the name of the test says what differs. The examples in the documents keep their version.

- plan: proven: Gradle and `ExtensionArchiveTest` read the version from `apm.yml`, `descriptorsUseTheGitTagVersion` in `make test`.
- plan: proven: another version in `shared/openapi.json` fails, `OpenApiVersionTest` failed in the trial with 3.0.1.
- plan: proven: another version in `_Global.xba` fails, `basicLibraryNamesTheMajorAndMinorVersionOfTheProject` failed in the trial with 3.1.
- plan: proven: an `apm.yml` without a valid version stops the build, `./gradlew help` with `version: x` printed the message.
- regression: none, this change fixes no fault.
