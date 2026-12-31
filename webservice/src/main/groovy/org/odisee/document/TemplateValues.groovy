/*
 * Odisee
 *
 * Copyright (C) 2011-2019 art of coding UG, http://www.art-of-coding.eu
 * Copyright (C) 2005-2010 Informationssysteme Ralf Bensmann, http://www.bensmann.com
 *
 * Nutzung unterliegt Lizenzbedingungen. Use is subject to license terms.
 */
package org.odisee.document

import groovy.json.JsonException
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.odisee.api.OdiseeException
import org.odisee.json.JsonRequest
import org.w3c.dom.Element

import java.nio.charset.StandardCharsets

/**
 * The body of {@code POST /template/{name}/documents}: a format and the values of a Writer template.
 * It becomes a v2 request that can only set user fields, bookmarks, and table cells.
 * So this route cannot run a macro, load an image, name a callback, or store the file in a bucket.
 */
final class TemplateValues {

    static final List<String> FORMATS = ['pdf', 'odt', 'docx'].asImmutable()

    private static final Set<String> KEYS = ['format', 'userFields', 'bookmarks', 'tableCells'] as Set<String>

    private static final Set<String> VALUE_KEYS = ['name', 'value'] as Set<String>

    private static final Set<String> CELL_KEYS = ['table', 'cell', 'value'] as Set<String>

    private TemplateValues() {
    }

    static Element toRequest(String templateName, byte[] body) {
        Element xml = JsonRequest.toElement(JsonOutput.toJson(requestOf(templateName, parse(body))))
        RequestSchema.validate(xml)
        xml
    }

    static Map requestOf(String templateName, Map values) {
        rejectOtherKeys(values, KEYS, 'body')
        [request: [
                name        : templateName,
                template    : [name: templateName, outputFormat: formatOf(values.format)],
                instructions: named('userfield', values.userFields, 'userFields')
                        + named('bookmark', values.bookmarks, 'bookmarks')
                        + cells(values.tableCells)
        ]]
    }

    private static Map parse(byte[] body) {
        Object parsed
        try {
            parsed = new JsonSlurper().parseText(new String(body, StandardCharsets.UTF_8))
        } catch (JsonException | IllegalArgumentException e) {
            throw new OdiseeException('The body is not JSON', OdiseeException.BAD_REQUEST)
        }
        if (!(parsed instanceof Map)) {
            throw new OdiseeException('The body must be a JSON object', OdiseeException.BAD_REQUEST)
        }
        (Map) parsed
    }

    private static String formatOf(Object format) {
        if (format == null) {
            return FORMATS[0]
        }
        if (!FORMATS.contains(format)) {
            throw new OdiseeException("format must be one of ${FORMATS.join(', ')}", OdiseeException.BAD_REQUEST)
        }
        format.toString()
    }

    private static List<Map> named(String instruction, Object items, String key) {
        objects(items, VALUE_KEYS, key).collect { Map item ->
            [instruction: instruction, name: text(item, 'name', key), value: valueOf(item, key)]
        }
    }

    private static List<Map> cells(Object items) {
        objects(items, CELL_KEYS, 'tableCells').collect { Map item ->
            String cell = text(item, 'cell', 'tableCells')
            if (!(cell ==~ /[A-Za-z]+[1-9][0-9]*/)) {
                throw new OdiseeException("tableCells: '${cell}' is not a cell such as B2", OdiseeException.BAD_REQUEST)
            }
            [instruction: 'texttable', name: text(item, 'table', 'tableCells'), coordinate: cell, value: valueOf(item, 'tableCells')]
        }
    }

    private static List<Map> objects(Object items, Set<String> keys, String label) {
        if (items == null) {
            return []
        }
        if (!(items instanceof List) || !((List) items).every { it instanceof Map }) {
            throw new OdiseeException("${label} must be a list of objects", OdiseeException.BAD_REQUEST)
        }
        ((List<Map>) items).each { Map item -> rejectOtherKeys(item, keys, label) }
    }

    private static String text(Map item, String key, String label) {
        Object value = item[key]
        if (!(value instanceof String) || ((String) value).isBlank()) {
            throw new OdiseeException("${label}: ${key} is missing", OdiseeException.BAD_REQUEST)
        }
        (String) value
    }

    /** An empty text is a value: it clears the place in the document. */
    private static String valueOf(Map item, String label) {
        if (!(item.value instanceof String)) {
            throw new OdiseeException("${label}: value must be a text", OdiseeException.BAD_REQUEST)
        }
        (String) item.value
    }

    private static void rejectOtherKeys(Map values, Set<String> keys, String label) {
        Object other = values.keySet().find { !keys.contains(it) }
        if (other != null) {
            throw new OdiseeException("${label} has the unknown key '${other}'", OdiseeException.BAD_REQUEST)
        }
    }

}
