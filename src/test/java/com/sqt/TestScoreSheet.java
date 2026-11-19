package com.sqt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class TestScoreSheet {

    @Test
    void testScoreSumOf() {
        // TODO: Test all 7776 dice combinations.
        assert false : "Not implemented yet";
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
        // TODO: Test minimum 1-1-1-1-1, maximum 6-6-6-6-6, and random mixed combinations, which must return the sum of all dice.
        assert false : "Not implemented yet";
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
