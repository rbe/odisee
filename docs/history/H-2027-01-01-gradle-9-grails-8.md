---
id: H-2027-01-01-gradle-9-grails-8
title: Build with Gradle 9.9.4 and run on Grails 8.1.1
adrs: [ADR-0003, ADR-0007]
skills: [r-component-upgrade, r-plan, r-develop, r-jvm, r-review, r-security, r-privacy, r-ux-ui-design, r-api-design, r-observability, r-performance]
roadmap: []
proposals: []
---

# Build with Gradle 9.9.4 and run on Grails 8.1.1

## Plan

The build runs on Gradle 9.9.4 (from 8.14.5) and the service runs on Grails 8.1.1 (from 7.2.4), and each documented route answers with the same status and body as before. Out of scope: JDK 25, the lint tools, and the container images, which follow in their own pull requests.

The owner asked on 2027-01-01 for the latest LTS releases of Java, Gradle, and the rest. Gradle and Grails publish no LTS line, so the target is the latest stable release of each.

The two components change in one slice, because neither step works alone. The Grails 7.2.5 plugin fails on Gradle 9.9.4 (`groovyOptions.configurationScriptFile is final`), and the Grails 8 plugins need Gradle 9.7 or later. Java 25 needs Gradle 9.1 or later to run Gradle, so this slice comes first.

Breaking changes between the versions that this project uses:
- Spring Boot 3.5 becomes 4.1, Spring Security 6 becomes 7, and Tomcat 10.1 becomes 11.
- Groovy 4 becomes 5. A property read `map.properties` on a map now finds the getter and not the entry.
- The starter `spring-boot-starter-oauth2-resource-server` is now `spring-boot-starter-security-oauth2-resource-server`.
- Spring Security 7 no longer checks the header `typ` of a JWT by default.
- Gradle 9 deprecates `val name: String by project` in the Kotlin DSL.

- size: normal, because it is a major version step of two components and touches 16 files.
- boundary: the build files and `Makefile` name the versions, and the only class of the service that changes is `MachineJwtDecoder`, which owns the token checks.

## Develop

`r-jvm`: the language skill for the Gradle and Groovy files. `GRADLE_VERSION` in `Makefile`, the wrapper, `grailsVersion`, and the plugin version moved. The checksum of `gradle-wrapper.jar` equals the one that services.gradle.org publishes. `webservice/build.gradle.kts` uses the new name of the starter and reads the two version properties with `property()`. Two tests read the key `properties` of a JSON map with `get`, because of Groovy 5; what they expect did not change.
Failed: Gradle 9.9.4 with Grails 7.2.5, because `compileGroovy` of the Grails 7 plugin changes a final property.
Decided: Grails 8.1.1 although the request names no library, because Gradle 9 and so Java 25 need it. If wrong: the service runs on a new major version of Spring Boot that the owner did not expect.
`MachineJwtDecoder` sets `JwtTypeValidator.jwt()`, so a token of another type, such as a logout token, stays HTTP 401. [ADR-0003](../adr/ADR-0003.md) names this rule now.
`application.yml` loses `spring.groovy.template`, because no library on the classpath reads it.
Decided: keep three new defaults of Grails 8 and Spring 7. The header `X-HTTP-Method-Override` has no effect. A CORS preflight gets HTTP 200 without an `Access-Control-Allow-*` header, where it got HTTP 403. Each answer has the headers `X-Content-Type-Options`, `X-Frame-Options`, and `Referrer-Policy`, and no `Vary`. No client, test, or document of this repository uses the override header. If wrong: a caller outside this repository that relies on the override header gets HTTP 401.
`gradlew.bat` is not added, because the repository does not hold it.

## Review

CI ran the six gates on commit 6e98861 and all passed, `integration` with LibreOffice included. Locally `editorconfig`, `format`, `lint`, `test`, and `coverage` passed, and `integration` did not run, because the cloud container skips container gates. `make test` skips 1 test, `OfficeProcessTest.shouldStartOfficeProcess`, as before. The gates passed on the old versions first.
- security: no secret in the diff, listener unchanged, input bounds unchanged. Finding, fixed: a token of the type `logout+jwt` was HTTP 401 before and became a login with Spring Security 7.
- privacy: no personal data.
- ux-ui-design: no screen.
- api-design: no route, body, or documented status changes. 24 requests to the old and the new JAR gave the same status and body, except an upload with the content type of a form, which got HTTP 400 and now gets HTTP 401.
- observability: the log lines and the levels stay.
- performance: no claim. Nobody measured the speed.
- method rule, names, pattern: kept.
- Findings of the review, all fixed: the token type, its missing test, the unused key `spring.groovy.template`, and the changed defaults that the plan did not name.
- Left alone: Gradle 9.9.4 warns that plugins use features that Gradle 10 removes.
- Not run: the final stage of the service image and `make run`. No CI job before `publish-container` builds that stage.
- plan: proven: the build runs on Gradle 9.9.4, by CI run 53128511919.
- plan: proven: the service runs on Grails 8.1.1, by the start of the JAR and by `make integration` in the same run.
- plan: proven: each documented route answers with the same status and body, by the comparison of the two JARs and by `make integration`.
- regression: `testDecoderRejectsATokenOfAnotherType` failed on Spring Security 7 without the check.
