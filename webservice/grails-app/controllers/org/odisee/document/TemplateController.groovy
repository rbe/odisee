/*
 * Odisee
 *
 * Copyright (C) 2011-2019 art of coding UG, http://www.art-of-coding.eu
 * Copyright (C) 2005-2010 Informationssysteme Ralf Bensmann, http://www.bensmann.com
 *
 * Nutzung unterliegt Lizenzbedingungen. Use is subject to license terms.
 */
package org.odisee.document

import org.grails.web.servlet.mvc.GrailsWebRequest
import org.odisee.api.OdiseeException
import org.springframework.web.context.request.RequestContextHolder

import java.nio.file.Path
import java.security.Principal

/**
 * {@code GET /template} lists the templates of the logged-in user.
 * {@code GET /template/{name}} lists fields and revisions for the logged-in user.
 * {@code POST /template/{name}} stores the body as the next revision of that template.
 * The caller is the security context, the same source {@code POST /document/generate} uses.
 */
class TemplateController {

    static final int CREATED = 201

    def list() {
        answer(200) { Principal caller ->
            TemplateList.json(caller.name, offsetOf(params.offset?.toString()))
        }
    }

    def show() {
        answerCatalog(200) { Principal caller ->
        }
    }

    def upload() {
        answerCatalog(CREATED) { Principal caller ->
            byte[] bytes = TemplateUpload.readBody(request.inputStream)
            Path stored = TemplateUpload.store(caller.name, params.name?.toString(), bytes)
            log.info "Template '${stored.parent.parent.fileName}' revision ${TemplateLocator.revisionOf(stored)} stored for user '${caller.name}', ${bytes.length} bytes"
        }
    }

    static int offsetOf(String offset) {
        if (!offset) {
            return 0
        }
        if (!(offset ==~ /[0-9]{1,9}/)) {
            throw new OdiseeException('offset must be a number from 0', OdiseeException.BAD_REQUEST)
        }
        Integer.parseInt(offset)
    }

    /**
     * Runs the action for the logged-in caller, then answers the catalog of the template.
     */
    private void answerCatalog(int status, Closure action) {
        answer(status) { Principal caller ->
            action.call(caller)
            TemplateCatalog.toJson(TemplateCatalog.describe(caller.name, params.name?.toString()))
        }
    }

    /**
     * Answers the JSON text that the closure makes for the logged-in caller.
     */
    private void answer(int status, Closure<String> json) {
        boolean errorResponse = false
        try {
            Principal caller = DocumentController.requireCaller(DocumentController.callerFromContext(request.userPrincipal))
            String body = json.call(caller)
            response.status = status
            response.contentType = 'application/json'
            response.outputStream << body
            response.outputStream.flush()
        } catch (IOException | OdiseeException | IllegalArgumentException | IllegalStateException e) {
            errorResponse = true
            log.error e.message, e
            HttpStatuses.apply(response, e)
        } finally {
            skipView()
            if (!errorResponse) {
                try {
                    response.outputStream.close()
                } catch (IOException ignored) {
                }
            }
        }
    }

    private static void skipView() {
        def attributes = RequestContextHolder.getRequestAttributes()
        if (attributes instanceof GrailsWebRequest) {
            attributes.renderView = false
        }
    }

}
