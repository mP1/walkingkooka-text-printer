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

import walkingkooka.text.HasIndentation;
import walkingkooka.text.Indentation;
import walkingkooka.text.LineEnding;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Adds support for writing text that requires some line formatting functionality such of
 * indentation and starting a new line.
 */
abstract class IndentingPrinterShared implements IndentingPrinter {

    private final static char NL = '\n';
    private final static char CR = '\r';
    private final static char START_OF_NEW_LINE = IndentingPrinterShared.NL;

    /**
     * The {@link Printer} that is written too.
     */
    private final Printer printer;
    /**
     * This {@link Indentation} is written to each and every new line.
     */
    private final HasIndentation indentation;

    /**
     * The indentation depth that increases with calls to {@link #indent} and decreases with calls to {@link #outdent()}.
     */
    private final AtomicInteger indentationDepth;

    // @VisibleForTesting
    int indentationDepth() {
        return Math.max(
            this.indentationDepth.get(),
            0
        ); // ensure never underflows
    }

    /**
     * Holds the last character to be added.
     */
    private char previous;
    
    IndentingPrinterShared(final Printer printer,
                           final HasIndentation indentation) {
        super();

        this.printer = Objects.requireNonNull(printer, "printer");
        this.indentation = Objects.requireNonNull(indentation, "indentation");
        this.previous = START_OF_NEW_LINE;
        this.indentationDepth = new AtomicInteger(0);
    }

    @Override
    public final void print(final CharSequence chars) {
        this.printNonNull(null == chars ? "null" : chars);
    }

    /**
     * Assumes that chars is not null.
     */
    private void printNonNull(final CharSequence chars) {
        final Printer printer = this.printer;
        final int end = chars.length();

        // vars
        char previous = this.previous;
        int start = 0;

        Indentation indentation = null;

        for (int i = 0; i < end; i++) {
            final char c = chars.charAt(i);

            if (IndentingPrinterShared.NL == previous || ((previous == CR) && (NL != c))) {
                if (start != i) {
                    printer.print(chars.subSequence(start, i));
                }

                if(null == indentation) {
                    indentation = this.indentation();
                }

                printer.print(indentation);
                start = i;
            }

            previous = c;
        }
        this.previous = previous;

        if (start != end) {
            printer.print(
                chars.subSequence(
                    start,
                    end
                )
            );
        }
    }

    @Override
    public final void indent() {
        this.indentationDepth.incrementAndGet(); // dont care if overflows...
    }

    /**
     * Decreases indentation.
     */
    @Override
    public final void outdent() {
        final AtomicInteger depth = this.indentationDepth;

        // try and decrement but never underflow below 0
        for (; ; ) {
            int value = depth.get();
            if (value <= 0) {
                break;
            }
            if (depth.compareAndSet(
                value,
                --value
            )) {
                break;
            }
        }
    }

    @Override
    public final LineEnding lineEnding() {
        return this.printer.lineEnding();
    }

    /**
     * Conditionally inserts a EOL guaranteeing the next print will start on a new line.
     */
    @Override
    public final void lineStart() {
        final char previous = this.previous;
        if ((IndentingPrinterShared.CR != previous) && (IndentingPrinterShared.NL != previous)) {
            final Printer printer = this.printer;
            printer.print(
                printer.lineEnding()
            );
            this.previous = IndentingPrinterShared.START_OF_NEW_LINE;
        }
    }

    @Override
    public final Indentation indentation() {
        return this.indentation.indentation()
            .repeat(
                this.indentationDepth()
            );
    }

    @Override
    public final void flush() {
        this.printer.flush();
    }

    @Override
    public final void close() {
        this.printer.close();
    }

    // Object...........................................................................................................

    /**
     * Dumps something meaningful about this {@link IndentingPrinter}.
     */
    @Override
    public final String toString() {
        return this.printer.toString();
    }
}
