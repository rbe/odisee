package org.odisee

// id: ADR-0007

import groovy.test.GroovyTestCase

/**
 * make build stages the JAR of the current version for the image.
 */
class PackagingTest extends GroovyTestCase {

    void testMakeBuildLeavesTheChoiceOfTheJarToGradle() {
        // webservice/build/libs keeps the JARs of earlier versions, so a search there finds more than one.
        List<String> recipes = new File('../Makefile').readLines('UTF-8').findAll { !it.startsWith('#') }
        assertTrue(recipes.any { it.contains('$(GRADLE) :webservice:distJar') })
        assertEquals([], recipes.findAll { it.contains('build/libs') })
    }

}
