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
import walkingkooka.text.HasIndentation;
import walkingkooka.text.Indentation;

final public class IndentingPrinterSharedHangingIndentTest extends IndentingPrinterSharedTestCase<IndentingPrinterSharedHangingIndent> {

    @Test
    public void testIndentPrintWithMultiLineCharSequences() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.indent();
        printer.println("line1\nline2\nline3");

        this.toStringAndCheck(
            printed,
            ">line1\n" +
                ">>line2\n" +
                ">>line3\n"
        );
    }

    @Test
    public void testPrintWithIndent() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.indent();
        printer.print("line1");

        this.toStringAndCheck(
            printed,
            ">line1"
        );
    }

    @Test
    public void testIndentNotImmediate() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.print("before");
        printer.indent();
        printer.print("after\n");
        printer.print("next");

        this.toStringAndCheck(
            printed,
            "beforeafter\n" +
                ">>next"
        );
    }

    @Test
    public void testAutoIndentWhenCarriageReturnWritten() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.indent();
        printer.print("line1\r");
        printer.print("line2\r");

        this.toStringAndCheck(
            printed,
            ">line1\r" +
                ">>line2\r"
        );
    }

    @Test
    public void testAutoIndentWhenNewLineWritten() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.indent();
        printer.print("line1\n");
        printer.print("line2\n");

        this.toStringAndCheck(
            printed,
            ">line1\n" + "" +
                ">>line2\n"
        );
    }

    @Test
    public void testAutoIndentedWhenCarriageReturnNewLineWritten() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.indent();
        printer.print("line1\r\n");
        printer.print("line2\r\n");

        this.toStringAndCheck(
            printed,
            ">line1\r\n" +
                ">>line2\r\n"
        );
    }

    @Test
    public void testPrintWithManyLines() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.indent();
        printer.print("line1\n");
        printer.print("lin");
        printer.print("e2\n");
        printer.print("\n\n");

        this.toStringAndCheck(
            printed,
            ">line1\n" +
                ">>line2\n" +
                ">>\n" +
                ">>\n"
        );
    }

    @Test
    public void testIndentThenOutdentThenPrint() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.indent();
        printer.print("line1\n");
        printer.outdent();
        printer.print("line2");

        this.toStringAndCheck(
            printed,
            ">line1\n" +
                ">line2"
        );
    }

    @Test
    public void testIndentOutdentIndentOutdentThenPrint() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.indent();
        printer.print("line1\n");
        printer.outdent();
        printer.print("line2\n");
        printer.indent();
        printer.print("line3\n");
        printer.outdent();
        printer.print("line4");

        this.toStringAndCheck(
            printed,
            ">line1\n" +
                ">line2\n" +
                ">>line3\n" +
                ">line4"
        );
    }

    @Test
    public void testOutdentNotImmediate() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.indent();
        printer.print("before");
        printer.outdent();
        printer.print("after\n");
        printer.print("next");

        this.toStringAndCheck(
            printed,
            ">beforeafter\n" +
                ">next"
        );
    }

    @Test
    public void testNestedIndents() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.indent();
        printer.print("line1\n");
        printer.indent();
        printer.print("line2\n");
        printer.print("line3\r");
        printer.outdent();
        printer.print("line4\n");
        printer.outdent();
        printer.print("line5");

        this.toStringAndCheck(
            printed,
            ">line1\n" +
                ">>>line2\n" +
                ">>>line3\r" +
                ">>line4\n" +
                ">line5"
        );
    }

    @Test
    public void testPrintAndLineStartWithoutEol() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.print("line1");
        printer.lineStart();
        printer.print("line2");
        printer.lineStart();
        printer.print("line3");
        printer.lineStart();

        this.toStringAndCheck(
            printed,
            "line1\nline2\nline3\n"
        );
    }

    @Test
    public void testLineStartAfterIndent() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.print("line1");
        printer.indent();
        printer.lineStart();
        printer.print("line2");

        this.toStringAndCheck(
            printed,
            "line1" + LINE_ENDING + ">line2"
        );
    }

    @Test
    public void testMixedCharactersAndLineEnding() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.print("line1");
        printer.indent();
        printer.println();
        printer.print("line2");

        this.toStringAndCheck(
            printed,
            "line1\n" +
                ">line2"
        );
    }

    @Test
    public void testIndentingPrinterWrappingIndentingPrinter() {
        final StringBuilder printed = new StringBuilder();

        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.print("line1");
        printer.indent();
        printer.print(printer.lineEnding());

        final IndentingPrinter printer2 = printer.indenting(Indentation.with("##"));
        printer2.indent();
        printer2.print("line2");
        printer.lineStart();
        printer2.outdent();

        printer.print("line3");

        this.toStringAndCheck(
            printed,
            "line1\n" +
                ">>##line2\n" +
                ">line3"
        );
    }

    @Test
    public void testPrintIndentLineStartPrintOutdent() {
        final StringBuilder printed = new StringBuilder();

        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);

        final IndentingPrinter printer2 = printer.indenting(
            Indentation.with(">>")
        );
        printer2.lineStart();
        printer2.print("line1");

        printer2.indent();
        {
            printer2.lineStart();
            printer2.print("line2");
        }
        printer2.outdent();

        printer2.lineStart();
        printer2.print("line3");

        this.toStringAndCheck(
            printed,
            "line1\n" +
                ">>>line2\n" +
                ">line3"
        );
    }

    @Test
    public void testPrintIndentLineStartPrintOutdent2() {
        final StringBuilder printed = new StringBuilder();

        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);

        final IndentingPrinter printer2 = printer.indenting(
            Indentation.with(">>")
        );

        printer2.lineStart();
        printer2.print("line1");

        printer2.indent();
        {
            printer2.lineStart();
            printer2.print("line2");

            printer2.lineStart();
            printer2.print("line2b");
        }
        printer2.outdent();

        printer2.lineStart();
        printer2.print("line3");

        this.toStringAndCheck(
            printed,
            "line1\n" +
                ">>>line2\n" +
                ">>>line2b\n" +
                ">line3"
        );
    }

    @Test
    public void testIndentPrintOutdentOutdentPrintIndentPrint() {
        final StringBuilder printed = new StringBuilder();

        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);

        printer.indent();
        {
            printer.println("line1");
        }
        printer.outdent();

        printer.outdent();
        printer.outdent();

        printer.indent();
        {
            printer.println("line2");
        }
        printer.outdent();

        printer.flush();

        this.toStringAndCheck(
            printed,
            ">line1" + LINE_ENDING +
                ">line2" + LINE_ENDING
        );
    }

    @Test
    public void testPrint() {
        final StringBuilder builder = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(builder);
        printer.print("line1\n");
        printer.print("line2\n");

        this.toStringAndCheck(
            builder,
            "line1\n" +
                ">line2\n"
        );
    }

    @Test
    public void testLineStart() {
        final StringBuilder builder = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(builder);

        printer.print("before");
        printer.lineStart();
        printer.print("next");

        this.toStringAndCheck(
            "before" + LINE_ENDING + "next",
            builder.toString()
        );
    }

    @Test
    public void testLineStartWhenEmpty() {
        final StringBuilder builder = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(builder);
        printer.lineStart();
        printer.print("after");

        this.toStringAndCheck(
            builder,
            "after"
        );
    }

    @Test
    public void testLineStart2() {
        final StringBuilder builder = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(builder);
        printer.print("before");
        printer.lineStart();
        printer.print("after");

        this.toStringAndCheck(
            builder,
            "before" + LINE_ENDING + "after"
        );
    }

    @Test
    public void testLineStartWithoutFollowingPrint() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.print("before");
        printer.lineStart();

        this.toStringAndCheck(
            printed,
            "before" + LINE_ENDING
        );
    }

    @Test
    public void testLineStartFollowingCarriageReturn() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.print("before\r");
        printer.lineStart();
        printer.print("next");

        this.toStringAndCheck(
            printed,
            "before\r" +
                "next"
        );
    }

    @Test
    public void testLineStartFollowingNewline() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.print("before\n");
        printer.lineStart();
        printer.print("next");

        this.toStringAndCheck(
            printed,
            "before\nnext"
        );
    }

    @Test
    public void testLineStartFollowingCarriageReturnNewLine() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.print("before\r\n");
        printer.lineStart();
        printer.print("next");

        this.toStringAndCheck(
            printed,
            "before\r\nnext"
        );
    }

    @Test
    public void testManyConsecutiveLineStarts() {
        final StringBuilder printed = new StringBuilder();
        final IndentingPrinterSharedHangingIndent printer = this.createPrinter(printed);
        printer.print("before\n");
        printer.lineStart();
        printer.lineStart();
        printer.lineStart();
        printer.print("next");

        this.toStringAndCheck(
            printed,
            "before\nnext"
        );
    }

    @Override
    IndentingPrinterSharedHangingIndent createPrinter(final Printer printer,
                                                      final HasIndentation hasIndentation) {
        return IndentingPrinterSharedHangingIndent.with(
            printer,
            hasIndentation
        );
    }

    @Override
    public Class<IndentingPrinterSharedHangingIndent> type() {
        return IndentingPrinterSharedHangingIndent.class;
    }
}
