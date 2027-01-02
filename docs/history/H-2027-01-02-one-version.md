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

Not invoked yet.
