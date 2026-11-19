package com.sqt;

import org.junit.jupiter.api.Test;

public class TestPlayer {

    @Test
    void testPlayerScoreSheet() {
        int playerCount = 4;

        Player[] players = new Player[playerCount];
        for (int i = 0; i < playerCount; i++) {
            players[i] = new Player(i + 1);
        }

        for (int i = 0; i < playerCount; i++) {
            for (int j = 0; j < playerCount; j++) {
                if (i != j) {
                    ScoreSheet scoreSheeti = players[i].getScoreSheet();
                    assert scoreSheeti != null;

                    ScoreSheet scoreSheetj = players[j].getScoreSheet();
                    assert scoreSheetj != null;

                    assert scoreSheeti != scoreSheetj;
                }
            }
        }
    }
}
