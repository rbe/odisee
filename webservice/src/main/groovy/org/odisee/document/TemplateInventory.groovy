/*
 * Odisee
 *
 * Copyright (C) 2011-2019 art of coding UG, http://www.art-of-coding.eu
 * Copyright (C) 2005-2010 Informationssysteme Ralf Bensmann, http://www.bensmann.com
 *
 * Nutzung unterliegt Lizenzbedingungen. Use is subject to license terms.
 */
package org.odisee.document

import org.odisee.xml.XmlLimits
import org.xml.sax.Attributes
import org.xml.sax.helpers.DefaultHandler

import javax.xml.XMLConstants
import javax.xml.parsers.SAXParser
import javax.xml.parsers.SAXParserFactory

/**
 * Collects the names of the user fields, bookmarks, and tables while it reads {@code content.xml}.
 * It keeps only the names, so the size of the document does not decide the memory.
 */
final class TemplateInventory extends DefaultHandler {

    private final Set<String> userFields = [] as LinkedHashSet<String>

    private final Set<String> bookmarks = [] as LinkedHashSet<String>

    private final Set<String> tables = [] as LinkedHashSet<String>

    private TemplateInventory() {
    }

    static Map read(InputStream content) {
        TemplateInventory inventory = new TemplateInventory()
        newParser().parse(content, inventory)
        [
                userFields: inventory.userFields.toList(),
                bookmarks : inventory.bookmarks.toList(),
                tables    : inventory.tables.toList(),
        ]
    }

    @Override
    void startElement(String uri, String localName, String qName, Attributes attributes) {
        switch (qName) {
            case ['text:user-field-decl', 'text:user-field-get']:
                add(userFields, attributes.getValue('text:name'))
                break
            case ['text:bookmark', 'text:bookmark-start']:
                add(bookmarks, attributes.getValue('text:name'))
                break
            case 'table:table':
                add(tables, attributes.getValue('table:name'))
                break
            default:
                break
        }
    }

    private static void add(Set<String> names, String value) {
        String trimmed = value?.trim()
        if (trimmed) {
            names.add(trimmed)
        }
    }

    private static SAXParser newParser() {
        SAXParserFactory factory = SAXParserFactory.newInstance()
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
        factory.setFeature('http://apache.org/xml/features/disallow-doctype-decl', true)
        SAXParser parser = factory.newSAXParser()
        XmlLimits.each { String name, String value -> parser.setProperty(name, value) }
        parser
    }

}
