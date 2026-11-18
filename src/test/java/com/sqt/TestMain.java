package com.sqt;

import java.util.Scanner;

import org.junit.jupiter.api.Test;

public class TestMain {
    
    @Test
    void testInvalidPlayerCounts() {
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
}
