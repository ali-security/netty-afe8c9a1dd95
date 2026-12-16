/*
 * Copyright 2026 The Netty Project
 *
 * The Netty Project licenses this file to you under the Apache License,
 * version 2.0 (the "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at:
 *
 *   https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 */
package io.netty.handler.codec.http;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

public class HttpVersionParsingTest {

    @Test
    void testLeadingNulInValueOfIsRejected() {
        assertValueOfRejected((char) 0x00 + "HTTP/1.1");
    }

    @Test
    void testTrailingNulInValueOfIsRejected() {
        assertValueOfRejected("HTTP/1.1" + (char) 0x00);
    }

    @Test
    void testLeadingControlCharInValueOfIsRejected() {
        // CR, LF, VT and FF must all be rejected in the version token.
        for (int control : new int[] {0x0D, 0x0A, 0x0B, 0x0C}) {
            assertValueOfRejected((char) control + "HTTP/1.1");
        }
    }

    @Test
    void testLeadingSpaceInValueOfIsRejected() {
        // A leading space in the version token must be rejected.
        assertValueOfRejected(" HTTP/1.1");
    }

    @Test
    void testLeadingNulInCustomVersionIsRejected() {
        assertValueOfRejected((char) 0x00 + "ICAP/1.0");
    }

    @Test
    void testValidVersionsResolveCorrectly() {
        assertSame(HttpVersion.HTTP_1_1, HttpVersion.valueOf("HTTP/1.1"));
        assertSame(HttpVersion.HTTP_1_0, HttpVersion.valueOf("HTTP/1.0"));
        assertEquals("ICAP", HttpVersion.valueOf("icap/1.0").protocolName());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "H/9999999999.1",
            "H/1.9999999999",
            "H/2147483648.0",
            "H/0.2147483648",
            "H/4294967296.1",
            "H/21474836470.1",
    })
    void testVersionNumberOverflowIsRejected(final String text) {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                HttpVersion.valueOf(text);
            }
        });
    }

    @Test
    void testMaxVersionNumber() {
        HttpVersion version = HttpVersion.valueOf("H/2147483647.0002147483647");
        assertEquals(Integer.MAX_VALUE, version.majorVersion());
        assertEquals(Integer.MAX_VALUE, version.minorVersion());
        assertEquals("H/2147483647.2147483647", version.text());
    }

    private static void assertValueOfRejected(String text) {
        try {
            HttpVersion.valueOf(text);
            fail("Expected IllegalArgumentException for: " + text);
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
