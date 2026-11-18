package com.sqt;
import java.util.ArrayList;
import java.util.Set;

import org.junit.jupiter.api.Test;

public class TestGame {
    
    @Test
    void testRerollCount() {
        ArrayList<Set<Integer>> dicesToReroll = new ArrayList<>();
        dicesToReroll.add(Set.of());
        dicesToReroll.add(Set.of(1));
        dicesToReroll.add(Set.of(1, 2, 3, 4, 5));

        PlayerInput playerInput = new PlayerInput(null) {
            private final static int EXIT_GAME = 0;
            private final static int REROLL = 1;

            @Override
            public Set<Integer> getDiceToReroll() {
                System.out.println("Getting dice to reroll: " + dicesToReroll.get(0));
                return dicesToReroll.remove(0);
            }

            @Override
            public int getMenuChoice() {
                if (dicesToReroll.isEmpty()) {
                    return EXIT_GAME;
                }
                return REROLL;
            }
        };

        Player[] player = new Player[1];
        player[0] = new Player(1);

        Game game = new Game(System.nanoTime(), playerInput, player);
        assert game.getAvailableRerolls() == 2;

        System.out.println("Starting reroll count test...");
        game.startGame();

        assert game.getAvailableRerolls() == 0;        
    }

    @Test 
    void testValidPlayerCounts() {
        // Create and start a game for each valid player count (1-4) and instantly exit the game
        int[] validCounts = {1, 2, 3, 4};
        for (int count : validCounts) {
            PlayerInput playerInput = new PlayerInput(null) {
                private final static int EXIT_GAME = 0;

                @Override
                public int getMenuChoice() {
                    return EXIT_GAME;
                }
            };

            Player[] players = new Player[count];
            for (int i = 0; i < count; i++) {
                players[i] = new Player(i + 1);
            }

            Game game = new Game(System.nanoTime(), playerInput, players);
            System.out.println("Starting game with " + count + " players...");
            game.startGame();
        }
    }
}
