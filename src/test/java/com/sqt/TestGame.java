package com.sqt;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class TestGame {
    private final static int EXIT_GAME = 0;
    private final static int REROLL = 1;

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

    @Test
    void testInvalidDiceSelections() {
        ArrayList<Set<Integer>> invalidSelections = new ArrayList<>();
        invalidSelections.add(Set.of(0));
        invalidSelections.add(Set.of(6));
        invalidSelections.add(Set.of(-1));
        invalidSelections.add(Set.of(1, 2, 3, 4, 5, 6));
        invalidSelections.add(Set.of(1, 2, -1));

        AtomicReference<Game> gameReference = new AtomicReference<>();

        PlayerInput playerInput = new PlayerInput(null) {
            Die[] lastDiceState = null;

            @Override
            public Set<Integer> getDiceToReroll() {
                Set<Integer> selection = invalidSelections.remove(0);
                System.out.println("Testing invalid selection: " + selection);
                return selection;
            }

            @Override
            public int getMenuChoice() {
                Game game = gameReference.get();
                if (lastDiceState == null) {
                    lastDiceState = game.getDice();
                } else {
                    Die[] currentDiceState = game.getDice();
                    for (int i = 0; i < lastDiceState.length; i++) {
                        assertEquals(lastDiceState[i].getValue(), currentDiceState[i].getValue(),
                                "Dice value changed after invalid selection: " + lastDiceState[i].getValue() + " != " + currentDiceState[i].getValue());
                    }
                }
                if (!invalidSelections.isEmpty()) {
                    return REROLL;
                }
                return EXIT_GAME;
            }
        };

        Player[] players = { new Player(1) };
        Game game = new Game(System.nanoTime(), playerInput, players);
        gameReference.set(game);

        assertEquals(2, game.getAvailableRerolls());
        game.startGame();
        assertEquals(2, game.getAvailableRerolls());
    }

    @Test
    void testInvalidScoringCategory() {
        ArrayList<String> invalidCategories = new ArrayList<>();
        invalidCategories.add("0");
        invalidCategories.add("14");
        invalidCategories.add("text");
        invalidCategories.add("");

        String chooseScoring = "3\n";
        String cancelScoring = "\n";
        String exitGame = "0\n";

        Scanner testScanner = new Scanner(chooseScoring + String.join("\n", invalidCategories) + cancelScoring + exitGame);
        PlayerInput playerInput = new PlayerInput(testScanner);

        Player[] players = { new Player(1) };
        Game game = new Game(System.nanoTime(), playerInput, players);

        game.startGame();
        assertEquals(0, players[0].getScoreSheet().getCurrentScore(), "Player should not have scored any points.");
    }

    @Test
    void testInitialState() {
        // TODO: Verify game state values after Game constructor
        assert false : "Not implemented yet";
    }

    @Test
    void testTurns() {
        assert false : "Not implemented yet";
    }

    @Test
    void testFull13RoundGame() {
        assert false : "Not implemented yet";
    }

    @Test
    void testInstantExit() {
        assert false : "Not implemented yet";
    }

    @Test
    void testUnfinishedOneRoundGame() {
        assert false : "Not implemented yet";
    }

    @Test
    void testInvalidMenuChoices() {
        assert false : "Not implemented yet";
    }

    @Test
    void testRerollSelectionCounts() {
        // TODO: Test selections containing 0 through 5 dice and the resulting reroll counts.
        assert false : "Not implemented yet";
    }

    @Test
    void testTurnAndRoundConsistency() {
        // TODO: Verify no player exceeds the round count and filled categories correspond to turns.
        assert false : "Not implemented yet";
    }

    @Test
    void testInputStressAndReliability() {
        assert false : "Not implemented yet";
    }

    
}
