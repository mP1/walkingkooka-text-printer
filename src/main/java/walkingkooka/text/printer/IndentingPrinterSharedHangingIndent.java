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

/**
 * Adds support for writing text that requires some line formatting functionality such of indentation and starting a
 * new line, with hanging indent support when a multi-line {@link CharSequence} is printed.
 */
final class IndentingPrinterSharedHangingIndent extends IndentingPrinterShared {

    static IndentingPrinterSharedHangingIndent with(final Printer printer,
                                                    final HasIndentation indentation) {
        return new IndentingPrinterSharedHangingIndent(
            printer,
            indentation
        );
    }

    /**
     * Private constructor use static factory.
     */
    private IndentingPrinterSharedHangingIndent(final Printer printer,
                                                final HasIndentation indentation) {
        super(
            printer,
            indentation
        );
    }

    @Override
    void resetHangingIndent() {
        this.lineCounter = 0;
    }

    @Override
    void onNextLine() {
        this.lineCounter++; // will help control hanging indentation.
    }

    /**
     * Prints the {@link #lineEnding()} and resets some flags ending any current hanging indentation.
     */
    @Override
    public void println() {
        this.print(this.lineEnding());

        this.lineCounter = 0; // reset line ending
    }
}
