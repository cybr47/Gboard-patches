package dev.jason.gboardpatches.extension.numberhints;

import org.junit.Test;

import static org.junit.Assert.*;

public class GboardHideNumberHintsRuntimeTest {
    @Test
    public void matchesOnlyTheTenTopRowPairs() {
        String letters = "qwertyuiop";
        String digits = "1234567890";
        for (char letter = 'a'; letter <= 'z'; letter++) {
            for (char digit = '0'; digit <= '9'; digit++) {
                int column = letters.indexOf(letter);
                boolean expected = column >= 0 && digits.charAt(column) == digit;
                assertEquals(expected, GboardHideNumberHintsRuntime.isNumberHint(letter, digit));
                assertEquals(expected, GboardHideNumberHintsRuntime.isNumberHint(
                        Character.toUpperCase(letter), digit));
            }
        }
        assertFalse(GboardHideNumberHintsRuntime.isNumberHint((char) 0, '1'));
        assertFalse(GboardHideNumberHintsRuntime.isNumberHint('\u0439', '1'));
    }
}
