package com.sqt;

import org.junit.jupiter.api.Test;

public class TestDie {

    @Test
    void testDieValue() {
        Die die = new Die();
        assert die.getValue() == 1;

        int[] testValues = {1, 2, 3, 4, 5, 6};
        for (int value : testValues) {
            die.setValue(value);
            assert die.getValue() == value;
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
                assert partIndex >= 0 : "Expected part not found in ASCII representation: " + part;
                // Remove the found part from allDiceASCII to avoid duplicate matches
                allDiceASCII = allDiceASCII.substring(0, partIndex) + allDiceASCII.substring(partIndex + part.length());
            }
        }

        String dieNumberLine = "   D1       D2       D3       D4       D5       D6";
        assert allDiceASCII.contains(dieNumberLine) : "Die numbers not found in ASCII representation";
    }

    @Test
    void testToAsciiInvalidValue() {
        Die[] dice = new Die[1];
        dice[0] = new Die();
        dice[0].setValue(7);
        try {
            Die.getASCIIDice(dice);
            assert false : "Expected IllegalStateException for invalid die value.";
        } catch (IllegalStateException e) {
            assert e.getMessage().contains("Invalid dice value");
        }
    }
}
