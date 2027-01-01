package org.odisee.document

// id: ADR-2026-12-30-znp

import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import groovy.test.GroovyTestCase
import org.odisee.api.OdiseeException
import org.odisee.io.TenantPaths
import org.w3c.dom.Element

import java.nio.file.Files
import java.nio.file.Path

/**
 * The tools for the assistant of OrgMe, and what a tool can put into a document request.
 */
class AssistantToolsTest extends GroovyTestCase {

    private static final String USER = 'toolsada'

    @Override
    protected void tearDown() {
        TenantPaths.userRoot(USER).toFile().deleteDir()
    }

    void testEachToolIsARouteOfTheOpenApiFileWithTheSameArguments() {
        Map contract = new JsonSlurper().parse(openApiFile()) as Map
        List<Map> tools = (new JsonSlurper().parseText(AssistantTools.json()) as Map).tools as List<Map>

        assertEquals(['list_templates', 'describe_template', 'make_document', 'document_state'], tools*.name)
        tools.each { Map tool ->
            Map operation = contract.paths[tool.path][tool.method.toLowerCase()] as Map
            assertNotNull(tool.name, operation)
            assertFalse(tool.external)
            assertTrue(tool.description.length() <= 1000)
            Set<String> arguments = (operation.parameters ?: [])*.name as Set
            if (tool.method == 'POST') {
                Map body = contract.components.schemas.TemplateValues as Map
                arguments.addAll(body.get('properties').keySet())
                assertEquals(body.get('properties').format.enum, tool.input.get('properties').format.enum)
            }
            assertEquals(tool.name, arguments, tool.input.get('properties').keySet())
            assertFalse(tool.input.additionalProperties)
        }
        assertEquals(['read', 'read', 'write', 'read'], tools*.kind)
    }

    void testTheValuesBecomeUserFieldsBookmarksAndTableCells() {
        Element xml = values([
                userFields: [[name: 'City', value: 'Köln & <Bonn>']],
                bookmarks : [[name: 'Header', value: '']],
                tableCells: [[table: 'Items', cell: 'B2', value: '3']],
        ])
        def request = new groovy.xml.XmlSlurper().parseText(groovy.xml.XmlUtil.serialize(xml)).request
        assertEquals('Letter', request.template.@name.text())
        assertEquals('pdf', request.template.@outputFormat.text())
        assertEquals(['userfield', 'bookmark', 'texttable'], request.instructions.children()*.name())
        assertEquals('Köln & <Bonn>', request.instructions.userfield.text())
        assertEquals('Items', request.instructions.texttable.@name.text())
        assertEquals('B2', request.instructions.texttable.@coordinate.text())
    }

    void testAValueCannotNameAMacroAnImageADeliveryOrAnotherFormat() {
        [
                [delivery: 'store'],
                [postProcess: [action: []]],
                [format: 'html'],
                [userFields: [[name: 'City', value: 'x', postMacro: 'Standard.M.run']]],
                [userFields: [[name: 'City', value: 7]]],
                [userFields: [name: 'City', value: 'x']],
                [bookmarks: [[value: 'x']]],
                [tableCells: [[table: 'Items', cell: 'B0', value: 'x']]],
        ].each { Map body -> assertRefused(JsonOutput.toJson(body)) }
        assertRefused('[]')
        assertRefused('no json')
        assertRefused('')
    }

    void testTheListNamesEachTemplateOfBothLayoutsOnceWithItsNewestRevision() {
        Path dir = TenantPaths.templateDir(USER)
        Files.createDirectories(dir.resolve('invoice').resolve('rev'))
        Files.createDirectories(dir.resolve('empty'))
        ['Letter.ott', 'Letter_rev3.ott', 'Budget.ots', 'Budget_rev20261230120000.ots', 'notes.txt', 'invoice/rev/2.ott'].each {
            Files.writeString(dir.resolve(it), 'x')
        }
        Map body = new JsonSlurper().parseText(TemplateList.json(USER, 0)) as Map
        assertEquals([[name: 'Budget', revision: '1'], [name: 'invoice', revision: '2'], [name: 'Letter', revision: '3']], body.templates)
        assertEquals(3, body.total)
        assertFalse(body.containsKey('next'))
        assertEquals([templates: [], total: 0], new JsonSlurper().parseText(TemplateList.json('toolsnobody', 0)))
    }

    void testALongListComesInPartsBelowTheLimitOfOrgme() {
        Path dir = TenantPaths.templateDir(USER)
        Files.createDirectories(dir)
        (100..<400).each { Files.writeString(dir.resolve("${'T' * 80}${it}.ott"), 'x') }
        List<String> names = []
        Integer next = 0
        while (next != null) {
            String json = TemplateList.json(USER, next)
            assertTrue(json.length() < 20000)
            Map body = new JsonSlurper().parseText(json) as Map
            names.addAll(body.templates*.name)
            next = body.next as Integer
        }
        assertEquals(300, names.toSet().size())
        assertEquals(300, names.size())
    }

    void testAnOffsetIsAWholeNumber() {
        assertEquals(0, TemplateController.offsetOf(null))
        assertEquals(12, TemplateController.offsetOf('12'))
        ['-1', '1.5', 'x', '99999999999'].each { String offset ->
            try {
                TemplateController.offsetOf(offset)
                fail(offset)
            } catch (OdiseeException e) {
                assertEquals(OdiseeException.BAD_REQUEST, e.httpStatus)
            }
        }
    }

    private static Element values(Map body) {
        TemplateValues.toRequest('Letter', JsonOutput.toJson(body).getBytes('UTF-8'))
    }

    private static void assertRefused(String body) {
        try {
            TemplateValues.toRequest('Letter', body.getBytes('UTF-8'))
            fail(body)
        } catch (OdiseeException e) {
            assertEquals(body, OdiseeException.BAD_REQUEST, e.httpStatus)
        }
    }

    private static File openApiFile() {
        [new File('shared/openapi.json'), new File('../shared/openapi.json')].find { it.isFile() }
    }

}
