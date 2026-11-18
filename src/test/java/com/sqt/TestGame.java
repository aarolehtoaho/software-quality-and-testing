package com.sqt;
import java.util.ArrayList;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class TestGame {
    
    @Test
    void testRerollCount() {
        /*
        Create a PlayerInput that returns a sequence of dice to reroll, then exit the game
        The sequence of dice to reroll is 0, 1, and 1,2,3,4,5.
        The game should start with 2 rerolls available and end with 0 rerolls available.
        */
        AtomicReference<Game> gameReference = new AtomicReference<>();

        ArrayList<Set<Integer>> dicesToReroll = new ArrayList<>();
        dicesToReroll.add(Set.of());
        dicesToReroll.add(Set.of(1));
        dicesToReroll.add(Set.of(1, 2, 3, 4, 5));

        ArrayList<Integer> expectedRerollCounts = new ArrayList<>();
        expectedRerollCounts.add(2);
        expectedRerollCounts.add(2);
        expectedRerollCounts.add(1);
        expectedRerollCounts.add(0);

        PlayerInput playerInput = new PlayerInput(null) {
            private final static int EXIT_GAME = 0;
            private final static int REROLL = 1;

            @Override
            public Set<Integer> getDiceToReroll() {
                Set<Integer> selectedDice = dicesToReroll.remove(0);
                System.out.println("Rerolling dice: " + selectedDice);

                return selectedDice;
            }

            @Override
            public int getMenuChoice() {
                int expectedCount = expectedRerollCounts.remove(0);
                assertEquals(expectedCount, gameReference.get().getAvailableRerolls());

                if (dicesToReroll.isEmpty()) {
                    return EXIT_GAME;
                }
                return REROLL;
            }
        };

        Player[] player = new Player[1];
        player[0] = new Player(1);

        Game game = new Game(System.nanoTime(), playerInput, player);
        gameReference.set(game);
        assertEquals(2, game.getAvailableRerolls());

        System.out.println("Starting reroll count test...");
        game.startGame();

        assertEquals(0, game.getAvailableRerolls());
        assertEquals(0, expectedRerollCounts.size());
    }

    @Test
    void test3Rerolls() {
        /*
        After 2 rerolls are used, the game should not allow a third reroll.
        */

        // Create an atomic reference to hold the game instance so it can be accessed from the PlayerInput
        AtomicReference<Game> gameReference = new AtomicReference<>();
        AtomicInteger menuChoiceIndex = new AtomicInteger();
        int[][] diceBeforeThirdAttempt = new int[1][];

        ArrayList<Set<Integer>> diceSelections = new ArrayList<>();
        diceSelections.add(Set.of(1, 2, 3, 4, 5));
        diceSelections.add(Set.of(1, 2, 3, 4, 5));
        diceSelections.add(Set.of(1, 2, 3, 4, 5));

        PlayerInput playerInput = new PlayerInput(null) {
            private static final int REROLL = 1;
            private static final int EXIT_GAME = 0;

            @Override
            public int getMenuChoice() {
                int attempt = menuChoiceIndex.getAndIncrement();

                if (attempt == 0 || attempt == 1) {
                    System.out.println("Attempting reroll " + (attempt + 1));
                    return REROLL;
                }

                if (attempt == 2) {
                    System.out.println("Attempting reroll 3 (should not be allowed)");

                    // Save dice values before the third reroll attempt
                    Game game = gameReference.get();
                    Die[] dice = game.getDice();
                    diceBeforeThirdAttempt[0] = new int[dice.length];
                    for (int i = 0; i < dice.length; i++) {
                        diceBeforeThirdAttempt[0][i] = dice[i].getValue();
                    }

                    return REROLL;
                }

                assertEquals(0, gameReference.get().getAvailableRerolls());

                Die[] dice = gameReference.get().getDice();
                int[] diceAfterThirdAttempt = new int[dice.length];
                for (int i = 0; i < dice.length; i++) {
                    diceAfterThirdAttempt[i] = dice[i].getValue();
                }
                assertArrayEquals(diceBeforeThirdAttempt[0], diceAfterThirdAttempt);

                return EXIT_GAME;
            }

            @Override
            public Set<Integer> getDiceToReroll() {
                return diceSelections.remove(0);
            }
        };

        Player[] players = { new Player(1) };
        Game game = new Game(System.nanoTime(), playerInput, players);
        gameReference.set(game);

        assertEquals(2, game.getAvailableRerolls());
        game.startGame();

        assertEquals(0, game.getAvailableRerolls());
    }

    @Test 
    void testValidPlayerCounts() {
        // Creates and start a game for each valid player count (1-4) and instantly exit the game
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
