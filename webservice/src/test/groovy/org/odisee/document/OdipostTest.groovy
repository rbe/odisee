package org.odisee.document

// id: ADR-0004

import groovy.test.GroovyTestCase

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.util.concurrent.TimeUnit

/** The address and the certificate that odipost gives to curl. A script in the PATH stands in for curl. */
class OdipostTest extends GroovyTestCase {

    private Path home

    @Override
    protected void setUp() {
        home = Files.createTempDirectory('odipost')
        Files.createDirectories(home.resolve('var/tls'))
        Files.writeString(home.resolve('var/tls/cert.pem'), 'certificate')
        Files.writeString(home.resolve('request.xml'), '<odisee/>')
        Files.createDirectories(home.resolve('bin'))
        Path curl = home.resolve('bin/curl')
        Files.writeString(curl, '#!/bin/sh\nprintf "%s\\n" "$@"\n')
        curl.toFile().setExecutable(true)
    }

    @Override
    protected void tearDown() {
        home?.toFile()?.deleteDir()
    }

    void testTheDefaultAddressIsTheHttpsListenerOfTheImage() {
        List<String> arguments = odipost([:])

        assertTrue(arguments.contains('https://127.0.0.1:8443/odisee/document/generate'))
        assertEquals(home.resolve('var/tls/cert.pem').toString(), arguments[arguments.indexOf('--cacert') + 1])
    }

    void testThePortOfTheContainerIsTheDefaultPort() {
        assertTrue(odipost([PORT: '9443']).contains('https://127.0.0.1:9443/odisee/document/generate'))
    }

    void testUnderOrgMeTheAddressAndTheCertificateAreThoseOfTheDataFolder() {
        Path data = home.resolve('orgme')
        Files.createDirectories(data.resolve('tls'))
        Files.writeString(data.resolve('tls/cert.pem'), 'certificate')

        List<String> arguments = odipost([PORT: '9443', ORGME_SUBSYSTEM_DIR: data.toString()])

        assertTrue(arguments.contains('https://127.0.0.1:8080/odisee/document/generate'))
        assertEquals(data.resolve('tls/cert.pem').toString(), arguments[arguments.indexOf('--cacert') + 1])
    }

    void testAnotherHostKeepsTheCertificatesOfTheSystem() {
        List<String> arguments = odipost([:], '-h', 'odisee.example', '-p', '443')

        assertTrue(arguments.contains('https://odisee.example:443/odisee/document/generate'))
        assertFalse(arguments.contains('--cacert'))
    }

    private List<String> odipost(Map<String, String> environment, String... options) {
        Path script = Paths.get('src/main/container/bin/odipost').toAbsolutePath()
        ProcessBuilder builder = new ProcessBuilder(['bash', script.toString()] + options.toList()
                + ['-f', home.resolve('request.xml').toString()])
        ['PORT', 'ORGME_SUBSYSTEM_DIR', 'ODISEE_TOKEN'].each { String name -> builder.environment().remove(name) }
        builder.environment().putAll(environment)
        builder.environment().put('ODISEE_HOME', home.toString())
        builder.environment().put('PATH', "${home.resolve('bin')}:${System.getenv('PATH')}".toString())
        builder.redirectErrorStream(true)
        Process process = builder.start()
        String out = process.inputStream.text
        assertTrue(process.waitFor(30, TimeUnit.SECONDS))
        assertEquals(out, 0, process.exitValue())
        out.readLines()
    }

}
