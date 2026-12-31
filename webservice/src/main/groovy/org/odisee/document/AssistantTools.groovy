/*
 * Odisee
 *
 * Copyright (C) 2011-2019 art of coding UG, http://www.art-of-coding.eu
 * Copyright (C) 2005-2010 Informationssysteme Ralf Bensmann, http://www.bensmann.com
 *
 * Nutzung unterliegt Lizenzbedingungen. Use is subject to license terms.
 */
package org.odisee.document

import groovy.json.JsonOutput

/**
 * The body of {@code GET /tools}: the tools for the assistant and {@code /mcp} of OrgMe
 * (rule 17 of rbe/orgme-contract). Each path is a route of {@code shared/openapi.json}.
 * No tool reaches a host outside the machine.
 */
final class AssistantTools {

    private static final Map TEMPLATE_NAME = [type: 'string', minLength: 1, description: 'The name of the template, from list_templates']

    private static final List<Map> TOOLS = [
            [
                    name       : 'list_templates',
                    kind       : 'read',
                    method     : 'GET',
                    path       : '/template',
                    description: 'Lists the document templates of the owner by name, with the newest revision. '
                            + 'When next is there, there are more: ask again with it as offset.',
                    input      : objectOf([offset: [type: 'integer', minimum: 0, description: 'The next of the last answer']], []),
            ],
            [
                    name       : 'describe_template',
                    kind       : 'read',
                    method     : 'GET',
                    path       : '/template/{name}',
                    description: 'Shows what a template can be filled with: userFields, bookmarks, and tables. '
                            + 'Ask this before make_document.',
                    input      : objectOf([name: TEMPLATE_NAME], ['name']),
            ],
            [
                    name       : 'make_document',
                    kind       : 'write',
                    method     : 'POST',
                    path       : '/template/{name}/documents',
                    description: 'Makes one document from a Writer template and the values that you give. The template does not change. '
                            + 'With state done, result.file is the path of the document. '
                            + 'With state failed, error names the value that did not fit. '
                            + 'With state queued or running, ask document_state later with the id. '
                            + 'The document is deleted after some days, 7 by default.',
                    input      : objectOf([
                            name      : TEMPLATE_NAME,
                            format    : [type: 'string', enum: TemplateValues.FORMATS, description: 'The file format; pdf when you leave it out'],
                            userFields: listOf([name: [type: 'string'], value: [type: 'string']]),
                            bookmarks : listOf([name: [type: 'string'], value: [type: 'string']]),
                            tableCells: listOf([
                                    table: [type: 'string'],
                                    cell : [type: 'string', description: 'Such as B2'],
                                    value: [type: 'string'],
                            ]),
                    ], ['name']),
            ],
            [
                    name       : 'document_state',
                    kind       : 'read',
                    method     : 'GET',
                    path       : '/jobs/{id}',
                    description: 'Tells whether a document of make_document is ready. The answer has the same form as that of make_document.',
                    input      : objectOf([id: [type: 'string', minLength: 1, description: 'The id from make_document']], ['id']),
            ],
    ].asImmutable()

    private AssistantTools() {
    }

    static String json() {
        JsonOutput.toJson([tools: TOOLS.collect { Map tool -> tool + [external: false] }])
    }

    private static Map objectOf(Map properties, List<String> required) {
        Map schema = [type: 'object', properties: properties, additionalProperties: false]
        required ? schema + [required: required] : schema
    }

    private static Map listOf(Map properties) {
        [type: 'array', items: objectOf(properties, properties.keySet() as List<String>)]
    }

}
