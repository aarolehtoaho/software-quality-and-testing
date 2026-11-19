package com.sqt;

import java.util.Scanner;

import org.junit.jupiter.api.Test;

public class TestMain {
    
    @Test
    void testInvalidPlayerCounts() {
        // Test invalid values, including values outside the boundaries of 1-4.
        int[] invalidCounts = {0, 5, -1, 100};

        String testSequence = "";
        for (int count : invalidCounts) {
            testSequence += count + "\n"; // Invalid player count
        }
        testSequence += "2\n"; // Valid player count
        testSequence += "0\n"; // Exit game
        Scanner testScanner = new Scanner(testSequence);

        Main.selectPlayerCount(testScanner);
    }

    @Test
    void testPlayerCountBoundaries() {
        // TODO: Test Scanner inputs for 1 and 4 and verify the returned count.
        assert false : "Not implemented yet";
    }

    @Test
    void testPlayerCountNonNumeric() {
        assert false : "Not implemented yet";
    }

    @Test
    void testMainInvalidChoices() {
        assert false : "Not implemented yet";
    }

    @Test
    void testMainStartAndExit() {
        assert false : "Not implemented yet";
    }
}
