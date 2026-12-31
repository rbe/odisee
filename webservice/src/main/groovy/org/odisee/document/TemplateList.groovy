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
import org.odisee.io.TenantPaths

import java.nio.file.Path

/**
 * The body of {@code GET /template}: the templates of one user by name, each with its newest revision.
 * An answer has at most {@link #MAX_CHARS} characters, or one longer template. {@code next} is the offset of the rest.
 */
final class TemplateList {

    static final int MAX_CHARS = 18000

    private TemplateList() {
    }

    static String json(String user, int offset) {
        Path dir = TenantPaths.templateDir(user)
        List<String> names = TemplateLocator.names(dir)
        List<Map> templates = []
        int size = 0
        int index = offset
        while (index < names.size()) {
            Map template = [name: names[index], revision: TemplateLocator.revisions(dir, names[index]).last()]
            size += JsonOutput.toJson(template).length() + 1
            if (templates && size > MAX_CHARS) {
                break
            }
            templates << template
            index++
        }
        Map body = [templates: templates, total: names.size()]
        JsonOutput.toJson(index < names.size() ? body + [next: index] : body)
    }

}
