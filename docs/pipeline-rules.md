# Pipeline rules

The rules of the pipeline stand once, in the skills `r-project-setup` (the Make contract) and `r-github-pipeline` (the GitHub contract, the publish rules with `AUTO_PUBLISH`, versions, cleanup, and retention). This file does not repeat them. It holds only the facts of this repository and its divergences.

## This repository

| | |
| --- | --- |
| Image | `ghcr.io/rbe/odisee` |
| Package | `rbe/odisee` |
| Default branch | `main` |
| Local project version | `version` in `apm.yml`. Gradle reads it. Publish does not read it |

`test-java`, `test-office`, `test-minio`, `rm`, and `clean-images` run `GRADLE_PODMAN` of `jvm.mk`, because their Gradle tasks start containers through the Podman socket of the host.

`make setup`, `make build`, and `make test` are the Gradle calls. The workflow checks out, uploads and downloads artifacts, and calls `make`. `make login` reads `REGISTRY_USER` and `REGISTRY_TOKEN` and runs `podman login ghcr.io`. `build` stages `build/dist/application.jar` and `build/dist/Odisee.oxt`. `docs` renders the HTML book into `build/docs`. `test` needs `setup`, so it runs beside `build`. The `test` job runs the six gates. `make integration` runs `make test-java`, the LibreOffice proof, so a failure gates the publish job.

`make publish-container` (`container.mk`) pushes one manifest for `linux/amd64` and `linux/arm64`.

The image Containerfile is `webservice/src/main/container/Containerfile`. The image is Ubuntu with headless Writer, Calc, and Impress. `IMAGE_PREPARE` copies that folder without `var/`, the tested boot JAR as `webservice.jar`, `Odisee.oxt`, the licence texts, and `.containerignore` into `build/image-context`. `IMAGE_CONTEXT` and `CONTAINERFILE` name that copy. The copies are named files, so `.claude/`, `CLAUDE.md`, `docs/`, and the HTML book are not in the image.

The published version is `make version`. A repository tag `v3.0.0` plus run `42` is `3.0.0-42`. `TAG_VERSION_FILE` is `apm.yml`: when a merge raises the version there, the CI job `release-tag` creates the git tag after `setup`, `build`, `test`, and `docs` pass. Gradle reads the version from `apm.yml` too. `shared/openapi.json` repeats it, and `oxt/Odisee/ext/basic/Odisee/_Global.xba` repeats MAJOR.MINOR. The same change raises them, and `OpenApiVersionTest` or `ExtensionArchiveTest` fails when one differs. The tag does not publish. With `AUTO_PUBLISH`, the run that creates the tag can still publish with the previous version, because `publish-container` does not wait for the tag. After the tag exists, start `publish-container` from the Actions tab, or push the default branch when `AUTO_PUBLISH` is `true`.

`user`, `bucket`, `token`, `pull`, `rm`, `clean-images`, `clean-volumes`, `test-office`, and `test-minio` are the operator commands of a laptop, and no job calls them. `run` and `stop` come from `container.mk` with `RUN_IMAGE = 1`, so `make run` starts the local image with MinIO and Keycloak in the pod `odisee-pod`.

`.editorconfig` holds the template of `r-project-setup` and below it the settings of this repository. The Gradle files use 4 spaces. Groovy, XML, AsciiDoc, and the help text of `odictl` set no indent size, because they align columns. LibreOffice, Visual Studio, and third parties write the files in `oxt/Odisee/`, `clients/client-vbnet/`, the licence texts, and the XHTML DTDs, so these set no property.

## Divergences

None.
