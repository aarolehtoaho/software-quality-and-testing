package com.sqt;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.sqt.ScoreSheet.Category;

public class TestScoreSheet {
    private static Die[][] allCombinations = new Die[7776][5];

    static Die[][] getAllCombinations() {
        if (allCombinations[0][0] == null) {
            int index = 0;
            for (int i = 1; i <= 6; i++) {
                for (int j = 1; j <= 6; j++) {
                    for (int k = 1; k <= 6; k++) {
                        for (int l = 1; l <= 6; l++) {
                            for (int m = 1; m <= 6; m++) {
                                Die[] dice = new Die[5];
                                dice[0] = new Die();
                                dice[0].setValue(i);
                                dice[1] = new Die();
                                dice[1].setValue(j);
                                dice[2] = new Die();
                                dice[2].setValue(k);
                                dice[3] = new Die();
                                dice[3].setValue(l);
                                dice[4] = new Die();
                                dice[4].setValue(m);

                                allCombinations[index++] = dice.clone();
                            }
                        }
                    }
                }
            }
        }
        return allCombinations;
    }

    @Test
    void testScoreSumOf() {
        /*
        Test 11111 to 66666, 1111X to 6666X, and 1XXXX to 6XXXX,
        where X is always a value different from the value under test.
        */
        ArrayList<ArrayList<Die[]>> testCases = new ArrayList<>();

        for (int i = 1; i <= 6; i++) {
            testCases.add(new ArrayList<>());
            int differentValue = i == 1 ? 2 : 1;

            Die[] fiveOfAKind = new Die[5];
            for (int j = 0; j < 5; j++) {
                fiveOfAKind[j] = new Die();
                fiveOfAKind[j].setValue(i);
            }
            testCases.get(i - 1).add(fiveOfAKind);

            Die[] fourOfAKind = new Die[5];
            for (int j = 0; j < 4; j++) {
                fourOfAKind[j] = new Die();
                fourOfAKind[j].setValue(i);
            }
            fourOfAKind[4] = new Die();
            fourOfAKind[4].setValue(differentValue);
            testCases.get(i - 1).add(fourOfAKind);

            Die[] oneOfAKind = new Die[5];
            for (int j = 0; j < 4; j++) {
                oneOfAKind[j] = new Die();
                oneOfAKind[j].setValue(differentValue);
            }
            oneOfAKind[4] = new Die();
            oneOfAKind[4].setValue(i);
            testCases.get(i - 1).add(oneOfAKind);
        }

        for (int i = 1; i <= 6; i++) {
            for (Die[] combination : testCases.get(i - 1)) {
                int expectedSum = 0;
                for (Die die : combination) {
                    if (die.getValue() == i) {
                        expectedSum += i;
                    }
                }
                int actualSum = new ScoreSheet().score(ScoreSheet.Category.values()[i - 1], combination);
                assertEquals(expectedSum, actualSum, "Expected sum: " + expectedSum + ", but got: " + actualSum);
            }
        }
    }

    @Test
    void testScoreOfAKind() {
        /*
        Valid combinations returning in points from 4 of a kind are passed to 3 of a kind,
        which must return equal points. All valid combinations returning in points from
        3 of a kind are passed to 4 of a kind, which must return 0 points.
        Exact 2 of a kind combinations are passed to both 3 and 4 of a kind, which must return 0 points.
        All XXXXX combinations are tested for both, which must return the sum of all dice.
        */
        ArrayList<Die[]> exact4OfAKind = new ArrayList<>();
        ArrayList<Die[]> exact3OfAKind = new ArrayList<>();
        ArrayList<Die[]> exact2OfAKind = new ArrayList<>();
        ArrayList<Die[]> allSameValue = new ArrayList<>();

        for (int i = 1; i <= 6; i++) {
            Die[] fourOfAKind = new Die[5];
            Die[] threeOfAKind = new Die[5];
            Die[] twoOfAKind = new Die[5];
            Die[] sameValue = new Die[5];
            for (int j = 0; j < 5; j++) {
                fourOfAKind[j] = new Die();
                fourOfAKind[j].setValue(getRandomValue(1, 6, new int[]{i}));
                threeOfAKind[j] = new Die();
                threeOfAKind[j].setValue(getRandomValue(1, 6, new int[]{i}));
                twoOfAKind[j] = new Die();
                twoOfAKind[j].setValue(getRandomValue(1, 6, new int[]{i}));
                sameValue[j] = new Die();
                sameValue[j].setValue(i);
            }
            allSameValue.add(sameValue);

            for (int j = 0; j < 4; j++) {
                fourOfAKind[j].setValue(i);
            }
            exact4OfAKind.add(fourOfAKind);
            for (int j = 0; j < 3; j++) {
                threeOfAKind[j].setValue(i);
            }
            exact3OfAKind.add(threeOfAKind);
            for (int j = 0; j < 2; j++) {
                twoOfAKind[j].setValue(i);
            }
            int differentValue = 1;
            for (int j = 2; j < 5; j++) {
                if (differentValue == i) {
                    differentValue++;
                }
                twoOfAKind[j].setValue(differentValue++);
            }
            exact2OfAKind.add(twoOfAKind);
        }

        // Test 4 of a kind combinations for both 3 and 4 of a kind
        for (Die[] combination : exact4OfAKind) {
            int expectedSum = 0;
            for (Die die : combination) {
                expectedSum += die.getValue();
            }
            int actualSumFor3 = new ScoreSheet().score(ScoreSheet.Category.THREE_OF_A_KIND, combination);
            int actualSumFor4 = new ScoreSheet().score(ScoreSheet.Category.FOUR_OF_A_KIND, combination);
            assertEquals(expectedSum, actualSumFor3, "Expected sum: " + expectedSum + ", but got: " + actualSumFor3);
            assertEquals(expectedSum, actualSumFor4, "Expected sum: " + expectedSum + ", but got: " + actualSumFor4);
        }

        // Test 3 of a kind combinations for both 3 and 4 of a kind
        for (Die[] combination : exact3OfAKind) {
            int expectedSum3OfAKind = 0;
            for (Die die : combination) {
                expectedSum3OfAKind += die.getValue();
            }
            int expectedSum4OfAKind = 0;
            int actualSumFor3 = new ScoreSheet().score(ScoreSheet.Category.THREE_OF_A_KIND, combination);
            int actualSumFor4 = new ScoreSheet().score(ScoreSheet.Category.FOUR_OF_A_KIND, combination);
            assertEquals(expectedSum3OfAKind, actualSumFor3, "Expected sum: " + expectedSum3OfAKind + ", but got: " + actualSumFor3);
            assertEquals(expectedSum4OfAKind, actualSumFor4, "Expected sum: " + expectedSum4OfAKind + ", but got: " + actualSumFor4);
        }

        // Test 2 of a kind combinations for both 3 and 4 of a kind
        for (Die[] combination : exact2OfAKind) {
            int expectedSum3OfAKind = 0;
            int expectedSum4OfAKind = 0;
            int actualSumFor3 = new ScoreSheet().score(ScoreSheet.Category.THREE_OF_A_KIND, combination);
            int actualSumFor4 = new ScoreSheet().score(ScoreSheet.Category.FOUR_OF_A_KIND, combination);
            assertEquals(expectedSum3OfAKind, actualSumFor3, "Expected sum: " + expectedSum3OfAKind + ", but got: " + actualSumFor3);
            assertEquals(expectedSum4OfAKind, actualSumFor4, "Expected sum: " + expectedSum4OfAKind + ", but got: " + actualSumFor4);
        }

        // Test all same value combinations for both 3 and 4 of a kind
        for (Die[] combination : allSameValue) {
            int expectedSum = 0;
            for (Die die : combination) {
                expectedSum += die.getValue();
            }
            int actualSumFor3 = new ScoreSheet().score(ScoreSheet.Category.THREE_OF_A_KIND, combination);
            int actualSumFor4 = new ScoreSheet().score(ScoreSheet.Category.FOUR_OF_A_KIND, combination);
            assertEquals(expectedSum, actualSumFor3, "Expected sum: " + expectedSum + ", but got: " + actualSumFor3);
            assertEquals(expectedSum, actualSumFor4, "Expected sum: " + expectedSum + ", but got: " + actualSumFor4);
        }
    }

    @Test
    void testScoreFullHouse() {
        ArrayList<Die[]> validFullHouses = new ArrayList<>();
        ArrayList<Die[]> invalidFullHouses = new ArrayList<>();

        for (int i = 1; i <= 6; i++) {
            for (int j = 1; j <= 6; j++) {
                if (i != j) {
                    Die[] validFullHouse = new Die[5];
                    for (int k = 0; k < 3; k++) {
                        validFullHouse[k] = new Die();
                        validFullHouse[k].setValue(i);
                    }
                    for (int k = 3; k < 5; k++) {
                        validFullHouse[k] = new Die();
                        validFullHouse[k].setValue(j);
                    }
                    validFullHouses.add(validFullHouse);

                    // Create invalid full house by changing one die
                    Die[] invalidFullHouse = validFullHouse.clone();
                    int randomIndex = getRandomValue(0, 4, new int[]{});
                    invalidFullHouse[randomIndex] = new Die();
                    int[] exclude = {i, j};
                    invalidFullHouse[randomIndex].setValue(getRandomValue(1, 6, exclude));
                    invalidFullHouses.add(invalidFullHouse);
                }
            }
        }

        // Test valid full houses
        for (Die[] combination : validFullHouses) {
            int actualScore = new ScoreSheet().score(ScoreSheet.Category.FULL_HOUSE, combination);
            assertEquals(25, actualScore, "Expected score: 25, but got: " + actualScore);
        }

        // Test invalid full houses
        for (Die[] combination : invalidFullHouses) {
            int actualScore = new ScoreSheet().score(ScoreSheet.Category.FULL_HOUSE, combination);
            assertEquals(0, actualScore, "Expected score: 0, but got: " + actualScore);
        }
    }

    @Test
    void testScoreSmallStraight() {
        /*
        Test all valid sequences 1234X, 2345X, 3456X,
        and boundary invalid sequences.
        Shuffle the order of the dice in valid sequences.
        */
        ArrayList<Die[]> validSmallStraights = new ArrayList<>();
        // Create all valid small straights
        for (int i = 1; i <= 3; i++) {
            for (int j = 1; j <= 6; j++) {
                int[] values = {i, i + 1, i + 2, i + 3, j};
                Die[] smallStraight = new Die[5];
                for (int k = 0; k < 5; k++) {
                    smallStraight[k] = new Die();
                    smallStraight[k].setValue(values[k]);
                }
                validSmallStraights.add(smallStraight);
            }
        }
        
        ArrayList<Die[]> invalidSmallStraights = new ArrayList<>();
        for (Die[] validCombination : validSmallStraights) {
            ArrayList<Die[]> possibleMutations = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                int currentValue = validCombination[i].getValue();
                int lastDieValue = validCombination[4].getValue();
                if (currentValue == lastDieValue) {
                    continue;
                }

                for (int newValue = 1; newValue <= 6; newValue++) {
                    if (newValue == currentValue) {
                        continue;
                    }

                    Die[] mutatedCombination = validCombination.clone();
                    mutatedCombination[i] = new Die();
                    mutatedCombination[i].setValue(newValue);
                    if (!hasSmallStraight(mutatedCombination)) {
                        possibleMutations.add(mutatedCombination);
                    }
                }
            }
            invalidSmallStraights.addAll(possibleMutations);
        }

        // Shuffle the valid small straights
        for (Die[] combination : validSmallStraights) {
            for (int i = 0; i < combination.length; i++) {
                int randomIndexToSwap = getRandomValue(0, 4, new int[]{i});
                Die temp = combination[randomIndexToSwap];
                combination[randomIndexToSwap] = combination[i];
                combination[i] = temp;
            }
        }

        // Test valid small straights
        for (Die[] combination : validSmallStraights) {
            int actualScore = new ScoreSheet().score(ScoreSheet.Category.SMALL_STRAIGHT, combination);
            assertEquals(30, actualScore, "Expected score: 30, but got: " + actualScore);
        }

        // Test invalid small straights
        for (Die[] combination : invalidSmallStraights) {
            int actualScore = new ScoreSheet().score(ScoreSheet.Category.SMALL_STRAIGHT, combination);
            assertEquals(0, actualScore, "Expected score: 0, but got: " + actualScore);
        }
    }

    private boolean hasSmallStraight(Die[] dice) {
        boolean[] faces = new boolean[7];
        for (Die die : dice) {
            faces[die.getValue()] = true;
        }

        for (int start = 1; start <= 3; start++) {
            if (faces[start] && faces[start + 1] && faces[start + 2] && faces[start + 3]) {
                return true;
            }
        }
        return false;
    }

    @Test
    void testScoreLargeStraight() {
        // Test the two valid sequences and boundary invalid sequences.
        ArrayList<Die[]> validLargeStraights = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
            Die[] largeStraight = new Die[5];
            for (int j = 0; j < 5; j++) {
                largeStraight[j] = new Die();
                largeStraight[j].setValue(i + j);
            }
            validLargeStraights.add(largeStraight);
        }

        ArrayList<Die[]> invalidLargeStraights = new ArrayList<>();
        for (Die[] validCombination : validLargeStraights) {
            for (int i = 0; i < 5; i++) {
                int currentValue = validCombination[i].getValue();
                for (int newValue = 1; newValue <= 6; newValue++) {
                    if (newValue == currentValue) {
                        continue;
                    }

                    Die[] mutatedCombination = validCombination.clone();
                    mutatedCombination[i] = new Die();
                    mutatedCombination[i].setValue(newValue);
                    if (!hasLargeStraight(mutatedCombination)) {
                        invalidLargeStraights.add(mutatedCombination);
                    }
                }
            }
        }

        // Shuffle the valid large straights
        for (Die[] combination : validLargeStraights) {
            for (int i = 0; i < combination.length; i++) {
                int randomIndexToSwap = getRandomValue(0, 4, new int[]{i});
                Die temp = combination[randomIndexToSwap];
                combination[randomIndexToSwap] = combination[i];
                combination[i] = temp;
            }
        }

        // Test valid large straights
        for (Die[] combination : validLargeStraights) {
            int actualScore = new ScoreSheet().score(ScoreSheet.Category.LARGE_STRAIGHT, combination);
            assertEquals(40, actualScore, "Expected score: 40, but got: " + actualScore);
        }

        for (Die[] combination : invalidLargeStraights) {
            int actualScore = new ScoreSheet().score(ScoreSheet.Category.LARGE_STRAIGHT, combination);
            assertEquals(0, actualScore, "Expected score: 0, but got: " + actualScore);
        }
    }

    private boolean hasLargeStraight(Die[] dice) {
        boolean[] faces = new boolean[7];
        for (Die die : dice) {
            faces[die.getValue()] = true;
        }

        return (faces[1] && faces[2] && faces[3] && faces[4] && faces[5]) ||
               (faces[2] && faces[3] && faces[4] && faces[5] && faces[6]);
    }

    @Test
    void testScoreYahtzee() {
        // Test all six valid faces, resulting in 50 points, and invalid off by one combinations resulting in 0 points.
        ArrayList<Die[]> validYahtzees = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            Die[] yahtzee = new Die[5];
            for (int j = 0; j < 5; j++) {
                yahtzee[j] = new Die();
                yahtzee[j].setValue(i);
            }
            validYahtzees.add(yahtzee);
        }

        ArrayList<Die[]> invalidYahtzees = new ArrayList<>();
        for (Die[] validCombination : validYahtzees) {
            int randomIndex = getRandomValue(0, 4, new int[]{});
            int currentValue = validCombination[randomIndex].getValue();
            int newValue = getRandomValue(1, 6, new int[]{currentValue});
            Die[] mutatedCombination = validCombination.clone();
            mutatedCombination[randomIndex] = new Die();
            mutatedCombination[randomIndex].setValue(newValue);
            invalidYahtzees.add(mutatedCombination);
        }

        // Test valid Yahtzees
        for (Die[] combination : validYahtzees) {
            int actualScore = new ScoreSheet().score(ScoreSheet.Category.YAHTZEE, combination);
            assertEquals(50, actualScore, "Expected score: 50, but got: " + actualScore);
        }

        // Test invalid Yahtzees
        for (Die[] combination : invalidYahtzees) {
            int actualScore = new ScoreSheet().score(ScoreSheet.Category.YAHTZEE, combination);
            assertEquals(0, actualScore, "Expected score: 0, but got: " + actualScore);
        }
    }

    @Test
    void testScoreChance() {
        // Test all 7776 dice combinations.
        for (Die[] combination : getAllCombinations()) {
            int expectedSum = 0;
            for (Die die : combination) {
                expectedSum += die.getValue();
            }
            int actualSum = new ScoreSheet().score(ScoreSheet.Category.CHANCE, combination);
            assertEquals(expectedSum, actualSum, "Expected sum: " + expectedSum + ", but got: " + actualSum);
        }
    }

    @Test
    void testDuplicateScoringCategory() {
        ScoreSheet scoreSheet = new ScoreSheet();

        Die[] dice = new Die[5];
        for (int i = 0; i < dice.length; i++) {
            dice[i] = new Die();
            dice[i].setValue(1);
        }

        int firstScore = scoreSheet.score(ScoreSheet.Category.ONES, dice);
        assertEquals(5, firstScore);
        assertTrue(scoreSheet.isCategoryUsed(ScoreSheet.Category.ONES));

        int scoreBeforeDuplicateAttempt = scoreSheet.getCurrentScore();
        int duplicateResult = scoreSheet.score(ScoreSheet.Category.ONES, dice);

        assertEquals(-1, duplicateResult);
        assertEquals(scoreBeforeDuplicateAttempt, scoreSheet.getCurrentScore(),
                "A duplicate category must not change the total score.");
    }

    @Test
    void testScoreAllCategories() {
        // For 13 random dice combinations, score all 13 categories and gather the total score, which must equal the sum of all category scores.
        ArrayList<Die[]> randomDiceCombinations = new ArrayList<>();
        for (int i = 0; i < 13; i++) {
            Die[] dice = new Die[5];
            for (int j = 0; j < dice.length; j++) {
                dice[j] = new Die();
                dice[j].setValue(getRandomValue(1, 6, new int[]{}));
            }
            randomDiceCombinations.add(dice);
        }

        ScoreSheet scoreSheet = new ScoreSheet();
        int expectedTotalScore = 0;
        for (int i = 0; i < 13; i++) {
            int categoryScore = scoreSheet.score(ScoreSheet.Category.values()[i], randomDiceCombinations.get(i));
            expectedTotalScore += categoryScore;
        }

        assertEquals(expectedTotalScore, scoreSheet.getCurrentScore(),
                "The total score must equal the sum of all category scores.");
    }

    @Test
    void testScoreNullCategory() {
        ScoreSheet scoreSheet = new ScoreSheet();
        Die[] dice = new Die[5];
        for (int i = 0; i < dice.length; i++) {
            dice[i] = new Die();
            dice[i].setValue(1);
        }
        
        int result = -1;
        try {
            Category nullCategory = null;
            result = scoreSheet.score(nullCategory, dice);
        } catch (NullPointerException e) {
            assertTrue(true);
        } catch (Exception e) {
            assertFalse(false, "Expected NullPointerException, but got: " + e.getClass().getSimpleName());
        }
        assertEquals(-1, result);
    }

    @Test
    void testInitialScoreSheetStatus() {
        // Check the categories of an initially unused sheet, and the score total.
        ScoreSheet scoreSheet = new ScoreSheet();
        for (ScoreSheet.Category category : ScoreSheet.Category.values()) {
            assertTrue(!scoreSheet.isCategoryUsed(category), "Category " + category + " should be unused initially.");
        }
        assertEquals(0, scoreSheet.getCurrentScore(), "Initial score should be 0.");
    }

    @Test
    void testToString() {
        // Empty ScoringCategory string should contain 'Unused' for each category, and the total score of 0.
        // String with all categories filled should not contain "Unused" and should have the correct total score.
        ScoreSheet scoreSheet = new ScoreSheet();
        String initialString = scoreSheet.toString();
        String[] lines = initialString.split(System.lineSeparator());
        int unusedCount = 0;
        for (String line : lines) {
            if (line.contains("Unused")) {
                unusedCount++;
            }
        }
        assertEquals(13, unusedCount, "Initial string should indicate 13 unused categories.");
        for (int categoryNumber = 1; categoryNumber <= 13; categoryNumber++) {
            assertTrue(initialString.contains(categoryNumber + ""), "Initial string should contain category number: " + categoryNumber);
        }
    
        ScoreSheet filledScoreSheet = new ScoreSheet();
        int expectedTotalScore = 0;
        for (ScoreSheet.Category category : ScoreSheet.Category.values()) {
            Die[] dice = new Die[5];
            for (int i = 0; i < dice.length; i++) {
                dice[i] = new Die();
                dice[i].setValue(getRandomValue(1, 6, new int[]{}));
            }
            int categoryScore = filledScoreSheet.score(category, dice);
            expectedTotalScore += categoryScore;
        }
        String filledString = filledScoreSheet.toString();
        String[] filledLines = filledString.split(System.lineSeparator());
        for (String line : filledLines) {
            assertTrue(!line.contains("Unused"), "Filled string should not contain 'Unused' for any category.");
        }
        assertTrue(filledString.contains("Total: " + expectedTotalScore), "Filled string should contain the correct total score.");
    }

    int getRandomValue(int min, int max, int[] exclude) {
        ArrayList<Integer> validValues = new ArrayList<>();
        for (int i = min; i <= max; i++) {
            boolean isExcluded = false;
            for (int ex : exclude) {
                if (i == ex) {
                    isExcluded = true;
                    break;
                }
            }
            if (!isExcluded) {
                validValues.add(i);
            }
        }
        return validValues.get((int) (Math.random() * validValues.size()));
    }

    @Test
    void testScoringPerformance() {
        Die[][] allCombinations = getAllCombinations();
        long[] totalTimePerCategory = new long[ScoreSheet.Category.values().length];

        Runtime runtime = Runtime.getRuntime();
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();

        PrintStream originalOut = System.out;   // Prevent output flooding with the massive number of combinations being tested
        try (PrintStream discardedOutput = new PrintStream(OutputStream.nullOutputStream())) {
            System.setOut(discardedOutput);
            for (Die[] combination : allCombinations) {
                for (int i = 0; i < ScoreSheet.Category.values().length; i++) {
                    ScoreSheet.Category category = ScoreSheet.Category.values()[i];
                    long startTime = System.nanoTime();
                    new ScoreSheet().score(category, combination);
                    long endTime = System.nanoTime();
                    totalTimePerCategory[i] += (endTime - startTime);
                }
            }
        } finally {
            System.setOut(originalOut);
        }

        long finalMemory = runtime.totalMemory() - runtime.freeMemory();
        long memoryUsed = finalMemory - initialMemory;
        System.out.println("Memory used during scoring: " + memoryUsed + " bytes");
        long maxThresholdBytes = 100 * 1024 * 1024; // 100 MB
        assertTrue(memoryUsed < maxThresholdBytes, "Memory used during scoring exceeded threshold: " + memoryUsed + " bytes");
        

        // Print the average times
        for (int i = 0; i < ScoreSheet.Category.values().length; i++) {
            ScoreSheet.Category category = ScoreSheet.Category.values()[i];
            long averageTime = totalTimePerCategory[i] / allCombinations.length;
            System.out.println("Average time for " + category + ": " + averageTime + " ns");
        }

        float thresholdMilliseconds = 0.1f;
        for (int i = 0; i < ScoreSheet.Category.values().length; i++) {
            long averageTime = totalTimePerCategory[i] / allCombinations.length;
            float averageTimeMilliseconds = averageTime / 1_000_000.0f;
            assertTrue(averageTimeMilliseconds < thresholdMilliseconds,
                    "Average time for " + ScoreSheet.Category.values()[i] + " exceeded threshold: " + averageTimeMilliseconds + " ms");
        }
    }
}
