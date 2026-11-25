package com.sqt;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;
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
        int[] boundaryCounts = {1, 4};

        for (int count : boundaryCounts) {
            String testSequence = count + "\n"; // Valid player count
            testSequence += "0\n"; // Exit game
            Scanner testScanner = new Scanner(testSequence);

            int selectedCount = Main.selectPlayerCount(testScanner);
            assert selectedCount == count : "Expected player count: " + count + ", but got: " + selectedCount;
        }
    }

    @Test
    void testPlayerCountNonNumeric() {
        String testSequence = "abc\n#\n %¤\"\n"; // Non-numeric inputs
        testSequence += "2\n"; // Valid player count
        testSequence += "0\n"; // Exit game
        Scanner testScanner = new Scanner(testSequence);

        int selectedCount = Main.selectPlayerCount(testScanner);
        assert selectedCount == 2 : "Expected player count: 2, but got: " + selectedCount;
    }

    private String runMainWithInput(String input) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            System.setOut(new PrintStream(output));
            Main.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        return output.toString();
    }

    @Test
    void testMainInvalidChoices() {
        String output = runMainWithInput("abc\n0\n");

        assertTrue(output.contains("Invalid input! Select option from below..."));
        assertTrue(output.contains("Exiting yahtzee!"));
    }

    @Test
    void testMainStartAndExit() {
        String output = runMainWithInput("1\n1\n0\n0\n");

        assertTrue(output.contains("WELCOME TO YAHTZEE"));
        assertTrue(output.contains("[DEBUG]: Started game"));
        assertTrue(output.contains("Game Over!"));
        assertTrue(output.contains("Exiting yahtzee!"));
    }

    @Test
    void testDuplicateDiceSelections() {
        System.out.println("Testing duplicate dice selections...");

        String output = runMainWithInput("1\n1\n1\n1 1 2\n0\n0\n");

        assertTrue(output.contains("Invalid input."));
    }

    @Test
    void testMainClass() {
        Main mainInstance = new Main();
        assertTrue(mainInstance instanceof Main);
    }
}
