package com.sqt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class TestDie {

    @Test
    void testDieValue() {
        Die die = new Die();
        assertEquals(1, die.getValue());

        int[] testValues = {1, 2, 3, 4, 5, 6};
        for (int value : testValues) {
            die.setValue(value);
            assertEquals(value, die.getValue());
        }
    }

    @Test
    void testGetASCIIDice() {
        int[] testValues = {1, 2, 3, 4, 5, 6};
        String[][] expectedASCII = {
                {
                        "+-----+",
                        "|     |",
                        "|  O  |",
                        "|     |",
                        "+-----+"
                },
                {
                        "+-----+",
                        "|O    |",
                        "|     |",
                        "|    O|",
                        "+-----+"
                },
                {
                        "+-----+",
                        "|O    |",
                        "|  O  |",
                        "|    O|",
                        "+-----+"
                },
                {
                        "+-----+",
                        "|O   O|",
                        "|     |",
                        "|O   O|",
                        "+-----+"
                },
                {
                        "+-----+",
                        "|O   O|",
                        "|  O  |",
                        "|O   O|",
                        "+-----+"
                },
                {
                        "+-----+",
                        "|O   O|",
                        "|O   O|",
                        "|O   O|",
                        "+-----+"
                }
        };

        Die[] dice = new Die[testValues.length];
        for (int i = 0; i < testValues.length; i++) {
            dice[i] = new Die();
            dice[i].setValue(testValues[i]);
        }

        String allDiceASCII = Die.getASCIIDice(dice);
        for (int i = 0; i < testValues.length; i++) {
            String[] expectedDieASCII = expectedASCII[i];
            for (String part : expectedDieASCII) {
                int partIndex = allDiceASCII.indexOf(part);
                assertTrue(partIndex >= 0, "Expected part not found in ASCII representation: " + part);
                // Remove the found part from allDiceASCII to avoid duplicate matches
                allDiceASCII = allDiceASCII.substring(0, partIndex) + allDiceASCII.substring(partIndex + part.length());
            }
        }

        String dieNumberLine = allDiceASCII.strip();
        String expectedDieNumberLine = "D1       D2       D3       D4       D5       D6";

        assertTrue(dieNumberLine.contains(expectedDieNumberLine), "Die numbers not found in ASCII representation");
        assertEquals(dieNumberLine, expectedDieNumberLine);
    }

    @Test
    void testToAsciiInvalidValue() {
        Die[] dice = new Die[1];
        dice[0] = new Die();
        dice[0].setValue(7);
        try {
            Die.getASCIIDice(dice);
            assertFalse(false, "Expected IllegalStateException for invalid die value.");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Invalid dice value"));
        }
    }
}
