/*
 * Copyright 2022 Miroslav Pokorny (github.com/mP1)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package walkingkooka.text.printer;

import org.junit.jupiter.api.Test;
import walkingkooka.ToStringTesting;
import walkingkooka.reflect.TypeNameTesting;
import walkingkooka.text.HasIndentation;
import walkingkooka.text.Indentation;

import static org.junit.jupiter.api.Assertions.assertThrows;

public abstract class IndentingPrinterSharedTestCase<P extends IndentingPrinterShared> extends PrinterTestCase2<P>
    implements IndentingPrinterTesting2<P>,
    TypeNameTesting<P>,
    ToStringTesting {

    private final static Indentation INDENTATION = Indentation.with(">");

    @Test
    public final void testWithNullPrinterFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createPrinter(
                (Printer) null,
                INDENTATION
            )
        );
    }

    @Test
    public final void testWithNullHasIndentationFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createPrinter(
                Printers.fake(),
                null
            )
        );
    }

    @Test
    public final void testIndentation() {
        final Indentation indentation = Indentation.with("abc");

        final IndentingPrinter printer = this.createPrinter()
            .indenting(indentation);

        this.indentationAndCheck(
            printer,
            Indentation.EMPTY
        );

        printer.indent();
        this.indentationAndCheck(
            printer,
            indentation
        );

        printer.indent();
        printer.indent();
        this.indentationAndCheck(
            printer,
            indentation.repeat(3)
        );
    }

    @Test
    public final void testToString() {
        final Printer printer = Printers.fake();
        this.toStringAndCheck(
            IndentingPrinterSharedBasic.with(
                printer,
                INDENTATION
            ),
            printer.toString()
        );
    }

    private P createPrinter(final Printer printer) {
        return this.createPrinter(
            printer,
            INDENTATION
        );
    }

    @Override
    public final P createPrinter(final StringBuilder printed) {
        return this.createPrinter(
            Printers.stringBuilder(
                printed,
                LINE_ENDING
            )
        );
    }

    abstract P createPrinter(final Printer printer,
                             final HasIndentation hasIndentation);

    @Override
    public final String typeNamePrefix() {
        return IndentingPrinterShared.class.getSimpleName();
    }

    @Override
    public final String typeNameSuffix() {
        return "";
    }

    @Override
    public final void testTypeNaming() {
        throw new UnsupportedOperationException();
    }
}
