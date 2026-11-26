package com.sqt;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.sqt.ScoreSheet.Category;

public class TestPlayerInput {

    @Test
    void testValidParseRerollSelection() {
        ArrayList<String> validSelections = new ArrayList<>();
        ArrayList<Set<Integer>> expectedSelections = new ArrayList<>();
        
        // Add valid dice selection combinations and their expected results
        validSelections.add("");
        expectedSelections.add(Set.of());
        for (int i = 1; i <= 5; i++) {
            validSelections.add(String.valueOf(i));
            expectedSelections.add(Set.of(i));
        }
        for (int i = 2; i <= 5; i++) {
            StringBuilder sb = new StringBuilder();
            Set<Integer> expectedSet = new HashSet<>();
            for (int j = 1; j <= i; j++) {
                sb.append(j);
                if (j < i) {
                    sb.append(" ");
                }
                expectedSet.add(j);
            }
            validSelections.add(sb.toString());
            expectedSelections.add(expectedSet);
        }

        for (int i = 0; i < validSelections.size(); i++) {
            String input = validSelections.get(i);
            Set<Integer> expected = expectedSelections.get(i);
            Set<Integer> result = PlayerInput.parseRerollSelection(input);
            assert result != null : "Expected non-null result for input: " + input;
            assert result.equals(expected) : "Expected: " + expected + ", but got: " + result + " for input: " + input;
        }
    }

    @Test
    void testInvalidParseRerollSelection() {
        ArrayList<String> invalidSelections = new ArrayList<>();
        invalidSelections.add("0");
        invalidSelections.add("6");
        invalidSelections.add("1 1");
        invalidSelections.add("abc");
        invalidSelections.add("1 2 3 4 5 6");
        invalidSelections.add("-1");

        for (String input : invalidSelections) {
            Set<Integer> result = PlayerInput.parseRerollSelection(input);
            assert result == null : "Expected null for invalid input: " + input + ", but got: " + result;
        }
    }

    @Test
    void testGetDiceToReroll() {
        ArrayList<String> testInputs = new ArrayList<>();
        testInputs.add("");
        testInputs.add("1");
        testInputs.add("1 2 3 4 5");
        for (String input : testInputs) {
            Scanner testScanner = new Scanner(input + "\n");
            PlayerInput playerInput = new PlayerInput(testScanner);
            Set<Integer> result = playerInput.getDiceToReroll();
            Set<Integer> expected = PlayerInput.parseRerollSelection(input);
            assert result.equals(expected) : "Expected: " + expected + ", but got: " + result + " for input: " + input;
        }
    }

    @Test
    void testGetMenuChoice() {
        /*
        Feeds non-numeric input before valid choices 0-3.
        The getMenuChoice() method accepts out of range inputs, which is handled in Game.java
        */
        ArrayList<String> testInputs = new ArrayList<>();
        testInputs.add("text\n");
        testInputs.add("");
        testInputs.add("\n");
        testInputs.add("1\n");
        
        Scanner testScanner = new Scanner(String.join("", testInputs));
        PlayerInput playerInput = new PlayerInput(testScanner);
        int result = playerInput.getMenuChoice();
        assert result == 1 : "Expected: 1, but got: " + result;
    }

    @Test
    void testValidGetScoringCategory() {
        ArrayList<Integer> validSelections = new ArrayList<>();
        for (int i = 1; i <= 13; i++) {
            validSelections.add(i);
        }

        for (int selection : validSelections) {
            Scanner testScanner = new Scanner(String.valueOf(selection) + "\n");
            PlayerInput playerInput = new PlayerInput(testScanner);
            Category result = playerInput.getScoringCategory();
            assert result != null;
            assert result.ordinal() + 1 == selection;
        }
    }

    @Test
    void testInvalidGetScoringCategory() {
        ArrayList<String> invalidSelections = new ArrayList<>();
        invalidSelections.add("0");
        invalidSelections.add("14");
        invalidSelections.add("abc");
        invalidSelections.add("");

        Scanner testScanner = new Scanner(String.join("\n", invalidSelections) + "\n");
        PlayerInput playerInput = new PlayerInput(testScanner);
        Category result = playerInput.getScoringCategory();
        assert result == null;
    }

    @Test
    void testNullParseScoringCategory() {
        assert PlayerInput.parseScoringCategory(null) == null : "Expected null for null input";
        assert PlayerInput.parseScoringCategory("") == null : "Expected null for empty input";
    }

    @Test
    void testGetEnter() {
        Scanner testScanner = new Scanner("\n");
        PlayerInput playerInput = new PlayerInput(testScanner);
        
        try {
            playerInput.getEnter();
        } catch (NoSuchElementException e) {
            assert false : "getEnter() should not throw NoSuchElementException.";
        } catch (IllegalStateException e) {
            assert false : "Scanner is closed, getEnter() should not throw IllegalStateException.";
        }
    }
}
