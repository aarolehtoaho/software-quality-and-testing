package com.sqt;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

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
        // TODO: Test all six faces and all number of kinds, starting from 6.
        // Valid combinations returning in points are passed to a one lower of a kind, which must return equal points, and a one higher of a kind, which must return 0 points.
        assert false : "Not implemented yet";
    }

    @Test
    void testScoreFullHouse() {
        // TODO: Test all 3+2 combinations, and all misses by one.
        assert false : "Not implemented yet";
    }

    @Test
    void testScoreSmallStraight() {
        // TODO: Test streak lengths 0-5 and all small-straight combinations.
        assert false : "Not implemented yet";
    }

    @Test
    void testScoreLargeStraight() {
        // TODO: Test the two valid sequences and boundary invalid sequences.
        assert false : "Not implemented yet";
    }

    @Test
    void testScoreYahtzee() {
        // TODO: Test all six valid faces, resulting in 50 points, and invalid off by one combinations resulting in 0 points.
        assert false : "Not implemented yet";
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
        // TODO: For 13 random dice combinations, score all 13 categories and gather the total score, which must equal the sum of all category scores.
        assert false : "Not implemented yet";
    }

    @Test
    void testInitialScoreSheetStatus() {
        // TODO: Test an initially unused sheet, used categories, and the running score total.
        assert false : "Not implemented yet";
    }

    @Test
    void testToString() {
        // TODO: Execute all category entries and compare the output to an empty ScoringCategory string.
        assert false : "Not implemented yet";
    }
}
