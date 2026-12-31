package org.odisee.document

// id: ADR-2026-12-30-znp

import grails.testing.web.controllers.ControllerUnitTest
import groovy.json.JsonSlurper
import org.odisee.io.TenantPaths
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.w3c.dom.Element
import spock.lang.Specification

import java.nio.file.Files
import java.nio.file.Path
import java.security.Principal
import java.util.concurrent.Executor

/**
 * The routes that make a document from a template and answer its file, each for the logged-in user only.
 */
class TemplateDocumentRouteSpec extends Specification implements ControllerUnitTest<DocumentController> {

    private static final String ADA = 'routeada'

    private static final String BEE = 'routebee'

    void setup() {
        Path templates = TenantPaths.templateDir(ADA)
        Files.createDirectories(templates)
        Files.writeString(templates.resolve('Letter.ott'), 'x')
        JobService jobs = new JobService()
        jobs.executor = { Runnable command -> command.run() } as Executor
        jobs.odiseeService = new OdiseeService() {
            @Override
            List<Document> generateDocument(Principal principal, Element xml, boolean dryRun, String requestId) {
                [new Document(filename: 'Letter.pdf', bytes: '%PDF-ada'.getBytes('UTF-8'))]
            }
        }
        controller.jobService = jobs
        logIn(ADA)
    }

    void cleanup() {
        SecurityContextHolder.clearContext()
        [ADA, BEE].each { TenantPaths.userRoot(it).toFile().deleteDir() }
    }

    void 'a document is made and its file is answered'() {
        when:
        Map job = makeDocument('Letter')

        then:
        response.status == 202
        job.state == 'done'
        job.result.file == "/document/jobs/${job.id}/file"

        when:
        response.reset()
        params.id = job.id
        controller.showJobFile()

        then:
        response.status == 200
        response.contentType.startsWith('application/pdf')
        response.contentAsString == '%PDF-ada'
    }

    void 'another user does not get the file'() {
        given:
        Map job = makeDocument('Letter')
        response.reset()

        when:
        logIn(BEE)
        params.id = job.id
        controller.showJobFile()

        then:
        response.status == 404
        !response.contentAsString.contains('%PDF')
    }

    void 'a template that is missing and a job without a file are 404'() {
        when:
        makeDocument('Nothing')

        then:
        response.status == 404
        !Files.exists(JobStore.directory(ADA))

        when:
        response.reset()
        JobStore.create(ADA, 'empty', null)
        params.id = 'empty'
        controller.showJobFile()

        then:
        response.status == 404
    }

    private Map makeDocument(String template) {
        params.name = template
        request.contentType = 'application/json'
        request.content = '{"userFields":[{"name":"City","value":"Bonn"}]}'.getBytes('UTF-8')
        controller.makeDocument()
        new JsonSlurper().parseText(response.contentAsString) as Map
    }

    private static void logIn(String user) {
        SecurityContextHolder.context.authentication = new UsernamePasswordAuthenticationToken(user, 'secret', [])
    }

}
