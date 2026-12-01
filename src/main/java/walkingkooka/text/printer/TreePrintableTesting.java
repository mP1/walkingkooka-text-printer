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

import org.opentest4j.AssertionFailedError;
import walkingkooka.Cast;
import walkingkooka.text.HasIndentationTesting;
import walkingkooka.text.HasLineEndingTesting;
import walkingkooka.text.LineEnding;
import walkingkooka.text.TextContext;
import walkingkooka.text.TextPrinting;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

public interface TreePrintableTesting extends HasIndentationTesting,
    HasLineEndingTesting {

    default void treePrintAndCheck(final Optional<? extends TreePrintable> printable,
                                   final String expected) {
        this.treePrintAndCheck(
            printable.orElse(null),
            expected
        );
    }

    default void treePrintAndCheck(final TreePrintable printable,
                                   final String expected) {
        this.treePrintAndCheck(
            printable,
            LINE_ENDING,
            expected
        );
    }

    default void treePrintAndCheck(final TreePrintable printable,
                                   final LineEnding lineEnding,
                                   final String expected) {
        this.treePrintAndCheck(
            printable,
            TextPrinting.with(
                INDENTATION,
                lineEnding
            ),
            expected
        );
    }

    default void treePrintAndCheck(final TreePrintable printable,
                                   final TextContext textContext,
                                   final String expected) {
        if (null == printable) {
            this.checkEquals(
                expected,
                null
            );
        } else {
            final StringBuilder b = new StringBuilder();
            try (final IndentingPrinterSharedBasic printer = (IndentingPrinterSharedBasic) Printers.stringBuilder(b, textContext.lineEnding()).indenting(textContext.indentation())) {
                printable.printTree(printer);
                printer.flush();

                this.checkEquals(
                    0,
                    printer.indentationDepth(),
                    "Printer.indentationDepth"
                );
            }

            this.checkEquals(
                expected,
                b.toString(),
                printable::toString
            );
        }
    }

    default void checkEquals(final TreePrintable expected,
                             final TreePrintable actual) {
        this.checkEquals(
            expected,
            actual,
            (String) null
        );
    }

    default void checkEquals(final TreePrintable expected,
                             final TreePrintable actual,
                             final String message) {
        this.checkEquals(
            expected,
            actual,
            () -> message
        );
    }

    default void checkEquals(final TreePrintable expected,
                             final TreePrintable actual,
                             final Supplier<String> message) {
        if (!Objects.equals(expected, actual)) {
            this.checkEquals(
                TreePrintableTestingHelper.treePrintWithClassName(expected),
                TreePrintableTestingHelper.treePrintWithClassName(actual),
                message
            );
        }
    }

    default void checkNotEquals(final TreePrintable expected,
                                final TreePrintable actual) {
        this.checkNotEquals(
            expected,
            actual,
            (String) null
        );
    }

    default void checkNotEquals(final TreePrintable expected,
                                final TreePrintable actual,
                                final String message) {
        this.checkNotEquals(
            expected,
            actual,
            () -> message
        );
    }

    default void checkNotEquals(final TreePrintable expected,
                                final TreePrintable actual,
                                final Supplier<String> message) {
        if (Objects.equals(expected, actual)) {
            final String expectedString = TreePrintableTestingHelper.treePrintWithClassName(expected);
            final String actualString = TreePrintableTestingHelper.treePrintWithClassName(actual);

            HasIndentationTesting.super.checkNotEquals(
                expectedString,
                actualString,
                message
            );

            throw new AssertionFailedError("Expected different but got <" + expectedString + "> and <" + actualString + ">");
        }
    }

    // Testing.........................................................................................................

    @Override
    default void checkEquals(final Object expected,
                             final Object actual,
                             final Supplier<String> message) {
        if (expected instanceof Optional && actual instanceof Optional) {
            final Optional<?> expectedOptional = Cast.to(expected);
            final Optional<?> actualOptional = Cast.to(actual);

            this.checkEquals(
                expectedOptional.orElse(null),
                actualOptional.orElse(null),
                message
            );
        } else {
            if (expected instanceof TreePrintable && actual instanceof TreePrintable) {
                this.checkEquals(
                    (TreePrintable) expected,
                    (TreePrintable) actual,
                    message
                );
            } else {
                if (TreePrintableTestingHelper.shouldTreePrint(actual) && TreePrintableTestingHelper.shouldTreePrint(expected)) {
                    // extra test here because some TreePrintables might be equal but print differently.
                    // SpreadsheetDelta.deletedCell Set<SpreadsheetCellReference> ignores SpreadsheetReferenceKind
                    if (false == Objects.equals(expected, actual)) {
                        HasIndentationTesting.super.checkEquals(
                            TreePrintableTestingHelper.treePrint((Collection<?>) expected),
                            TreePrintableTestingHelper.treePrint((Collection<?>) actual),
                            message
                        );
                    }
                } else {
                    HasIndentationTesting.super.checkEquals(
                        expected,
                        actual,
                        message
                    );
                }
            }
        }
    }

    @Override
    default void checkNotEquals(final Object expected,
                                final Object actual,
                                final Supplier<String> message) {
        if (expected instanceof Optional && actual instanceof Optional) {
            final Optional<?> expectedOptional = Cast.to(expected);
            final Optional<?> actualOptional = Cast.to(actual);

            this.checkNotEquals(
                expectedOptional.orElse(null),
                actualOptional.orElse(null),
                message
            );
        } else {
            if (expected instanceof TreePrintable && actual instanceof TreePrintable) {
                this.checkNotEquals(
                    (TreePrintable) expected,
                    (TreePrintable) actual,
                    message
                );
            } else {
                if (TreePrintableTestingHelper.shouldTreePrint(actual) && TreePrintableTestingHelper.shouldTreePrint(expected)) {
                    // extra test here because some TreePrintables might be equal but print differently.
                    // SpreadsheetDelta.deletedCell Set<SpreadsheetCellReference> ignores SpreadsheetReferenceKind
                    if (Objects.equals(expected, actual)) {
                        final String expectedString = TreePrintableTestingHelper.treePrint((Collection<?>) expected);
                        final String actualString = TreePrintableTestingHelper.treePrint((Collection<?>) actual);

                        HasIndentationTesting.super.checkNotEquals(
                            expectedString,
                            actualString,
                            message
                        );

                        throw new AssertionFailedError("Expected different but got <" + expectedString + "> and <" + actualString + ">");
                    }
                } else {
                    HasIndentationTesting.super.checkNotEquals(
                        expected,
                        actual,
                        message
                    );
                }
            }
        }
    }
}
