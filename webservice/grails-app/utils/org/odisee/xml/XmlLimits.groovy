package org.odisee.xml

/**
 * The limits of the XML parsers for a request and a template. Java 24 lowered its defaults so far that a
 * text with 100,000 escaped characters fails. These are the defaults of Java 21. The byte limits of
 * {@code Compression} and {@code TemplateCatalog} bound the size of the input.
 */
final class XmlLimits {

    private static final Map<String, String> LIMITS = [
            'jdk.xml.maxGeneralEntitySizeLimit': '0',
            'jdk.xml.totalEntitySizeLimit'     : '50000000',
            'jdk.xml.elementAttributeLimit'    : '10000',
            'jdk.xml.maxElementDepth'          : '0',
    ].asImmutable()

    private XmlLimits() {
    }

    /**
     * Calls {@code setter} with the name and the value of each limit.
     */
    static void each(Closure setter) {
        LIMITS.each(setter)
    }

}
