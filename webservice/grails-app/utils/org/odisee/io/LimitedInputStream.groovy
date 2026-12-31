/*
 * Odisee
 *
 * Copyright (C) 2011-2019 art of coding UG, http://www.art-of-coding.eu
 * Copyright (C) 2005-2010 Informationssysteme Ralf Bensmann, http://www.bensmann.com
 *
 * Nutzung unterliegt Lizenzbedingungen. Use is subject to license terms.
 */
package org.odisee.io

import groovy.transform.CompileStatic
import org.odisee.api.OdiseeException

/**
 * Passes at most {@code max} bytes on. One more byte is an {@link OdiseeException} with the message and the status.
 */
@CompileStatic
final class LimitedInputStream extends FilterInputStream {

    private final int max

    private final String tooLarge

    private final int httpStatus

    private long total

    LimitedInputStream(InputStream input, int max, String tooLarge, int httpStatus) {
        super(input)
        this.max = max
        this.tooLarge = tooLarge
        this.httpStatus = httpStatus
    }

    @Override
    int read() {
        int next = super.read()
        count(next < 0 ? 0 : 1)
        next
    }

    @Override
    int read(byte[] buffer, int offset, int length) {
        int read = super.read(buffer, offset, length)
        count(read)
        read
    }

    @Override
    boolean markSupported() {
        false
    }

    private void count(int read) {
        total += Math.max(read, 0)
        if (total > max) {
            throw new OdiseeException(tooLarge, httpStatus)
        }
    }

}
