package org.odisee.document

// id: ADR-0007

import groovy.json.JsonSlurper
import groovy.test.GroovyTestCase

/**
 * The API description of OrgMe names the project version of apm.yml.
 */
class OpenApiVersionTest extends GroovyTestCase {

    void testTheOpenApiFileNamesTheProjectVersion() {
        String versionLine = repositoryFile('apm.yml').readLines().find { it.startsWith('version: ') }
        Map openApi = (Map) new JsonSlurper().parse(repositoryFile('shared/openapi.json'))
        assertEquals('info.version of shared/openapi.json differs from version in apm.yml',
                versionLine.substring('version: '.length()).trim(), openApi.info.version)
    }

    private static File repositoryFile(String path) {
        [new File(path), new File("../${path}")].find { it.isFile() }
    }
}
