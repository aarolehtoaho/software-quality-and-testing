package com.sqt;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.sqt.ScoreSheet.Category;

public class TestGame {
    private final static int EXIT_GAME = 0;
    private final static int REROLL = 1;
    private final static int CHOOSE_SCORING = 3;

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
            assertEquals(0, game.getRound());
            game.startGame();
            assertEquals(1, game.getRound());
        }
    }

    @Test
    void testDiceReroll() {
        Game game = new Game(System.nanoTime(), new PlayerInput(null), new Player[]{new Player(1)});

        Method rollDiceMethod = null;
        try {
            rollDiceMethod = game.getClass().getDeclaredMethod("rollDice", Die[].class);
        } catch (NoSuchMethodException e) {
            assertTrue(false, "rollDice method not found");
        }
        if (rollDiceMethod == null) {
            throw new AssertionError("rollDice method should not be null");
        }
        rollDiceMethod.setAccessible(true);

        int[] changeCounts = new int[5];
        int testIterations = 1000;
        for (int i = 0; i < testIterations; i++) {
            Die[] originalDice = game.getDice();
            int[] originalValues = new int[originalDice.length];
            for (int j = 0; j < originalDice.length; j++) {
                originalValues[j] = originalDice[j].getValue();
            }

            try {
                rollDiceMethod.invoke(game, (Object) originalDice);
            } catch (IllegalAccessException | InvocationTargetException e) {
                assertTrue(false, "Failed to invoke rollDice method: " + e.getMessage());
            }

            Die[] newDice = game.getDice();
            for (int j = 0; j < newDice.length; j++) {
                if (newDice[j].getValue() != originalValues[j]) {
                    changeCounts[j]++;
                }
            }
        }

        float minChangeRate = 0.7f;
        for (int j = 0; j < changeCounts.length; j++) {
            float changeRate = (float) changeCounts[j] / testIterations;
            assertTrue(changeRate >= minChangeRate, "Die " + (j + 1) + " changed only " + changeRate * 100 + "% of rolls");
        }
    }

    @Test
    void testInvalidDiceSelections() {
        ArrayList<ArrayList<Integer>> invalidSelections = new ArrayList<>();
        invalidSelections.add(new ArrayList<>(Arrays.asList(0)));
        invalidSelections.add(new ArrayList<>(Arrays.asList(6)));
        invalidSelections.add(new ArrayList<>(Arrays.asList(-1)));
        invalidSelections.add(new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6)));
        invalidSelections.add(new ArrayList<>(Arrays.asList(1, 2, -1)));
        invalidSelections.add(new ArrayList<>(Arrays.asList(1, 2, 2)));
        
        StringBuilder testInputBuilder = new StringBuilder();
        for (ArrayList<Integer> selection : invalidSelections) {
            for (Integer number : selection) {
                testInputBuilder.append(number).append(" ");
            }
            testInputBuilder.append("\n");
        }
        testInputBuilder.append(" \n");  // Empty selection to cancel reroll

        Scanner testScanner = new Scanner(testInputBuilder.toString());
        AtomicReference<Game> gameReference = new AtomicReference<>();

        PlayerInput playerInput = new PlayerInput(testScanner) {
            Die[] lastDiceState = null;
            int selectionIndex = 1;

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
                if (selectionIndex < 2) {
                    selectionIndex++;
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

        assertEquals(0, game.getRound());
        game.startGame();
        assertEquals(0, players[0].getScoreSheet().getCurrentScore(), "Player should not have scored any points.");
        assertEquals(1, game.getRound(), "The turn should not have completed");
    }

    @Test
    void testInitialState() {
        Player[] players = { new Player(1) };
        PlayerInput playerInput = new PlayerInput(null);
        Game game = new Game(System.nanoTime(), playerInput, players);
        assertEquals(2, game.getAvailableRerolls());
        assertEquals(0, game.getRound());
        assertEquals(5, game.getDice().length);
    }

    @Test
    void testTurns() {
        /*
        Play a full game of 13 rounds with 4 players. All players will instantly choose
        the first non filled scoring category, untill all categories are used.
        The total count of rounds is compared to the count of player turns.
        After fourth player has used the last category, the game should end and not allow any more turns.
        */
        AtomicReference<Game> gameReference = new AtomicReference<>();
        AtomicInteger completedTurns = new AtomicInteger();
        Player[] players = new Player[4];
        for (int i = 0; i < players.length; i++) {
            players[i] = new Player(i + 1);
        }

        PlayerInput playerInput = new PlayerInput(null) {
            private int turnCount = 0;

            @Override
            public int getMenuChoice() {
                Game game = gameReference.get();
                assertEquals(turnCount / players.length + 1, game.getRound(),
                        "The round should match the number of completed turns.");
                assertTrue(game.getRound() >= 1 && game.getRound() <= 13);
                return CHOOSE_SCORING;
            }

            @Override
            public Category getScoringCategory() {
                assertTrue(turnCount < players.length * Category.values().length
                        , "No turn should occur after all categories are filled.");

                Player currentPlayer = players[turnCount % players.length];
                assertEquals((turnCount % players.length) + 1, currentPlayer.getNumber());

                ScoreSheet scoreSheet = currentPlayer.getScoreSheet();

                for (Category category : Category.values()) {
                    if (!scoreSheet.isCategoryUsed(category)) {
                        turnCount++;
                        completedTurns.incrementAndGet();
                        return category;
                    }
                }

                assertFalse(false, "No unused category found.");
                return null;
            }
        };

        Game game = new Game(System.nanoTime(), playerInput, players);
        gameReference.set(game);
        game.startGame();

        assertEquals(13, game.getRound());
        assertEquals(players.length * Category.values().length, completedTurns.get(),
                "52 turns should have been completed.");

        int turnCount = 0;
        for (Player player : players) {
            int usedCategories = 0;
            for (Category category : Category.values()) {
                if (player.getScoreSheet().isCategoryUsed(category)) {
                    usedCategories++;
                }
            }
            assertEquals(Category.values().length, usedCategories,
                    "All categories should have been used for each player.");
            turnCount += usedCategories;
        }

        assertEquals(game.getRound() * players.length, turnCount);
    }

    @Test
    void testInstantExit() {
        Player[] players = { new Player(1) };
        PlayerInput playerInput = new PlayerInput(null) {
            @Override
            public int getMenuChoice() {
                return EXIT_GAME;
            }
        };

        Game game = new Game(System.nanoTime(), playerInput, players);
       
        assertEquals(0, game.getRound());
        game.startGame();
        assertEquals(1, game.getRound());
        assertEquals(2, game.getAvailableRerolls());
    }

    @Test
    void testUnfinishedOneRoundGame() {
        Player[] players = { new Player(1) };
        PlayerInput playerInput = new PlayerInput(null) {
            private int turnCount = 0;

            @Override
            public int getMenuChoice() {
                if (turnCount == 0) {
                    turnCount++;
                    return CHOOSE_SCORING;
                }
                return EXIT_GAME;
            }

            @Override
            public Category getScoringCategory() {
                return Category.ONES;
            }
        };

        Game game = new Game(System.nanoTime(), playerInput, players);

        assertEquals(0, game.getRound());
        game.startGame();
        assertEquals(2, game.getRound());
        assertTrue(players[0].getScoreSheet().isCategoryUsed(Category.ONES));
    }

    @Test
    void testInvalidMenuChoices() {
        ArrayList<Integer> invalidChoices = new ArrayList<>();
        invalidChoices.add(-1);
        invalidChoices.add(4);
        invalidChoices.add(100);

        Player[] players = { new Player(1) };
        

        PlayerInput playerInput = new PlayerInput(null) {
            private int choiceIndex = 0;

            @Override
            public int getMenuChoice() {
                if (choiceIndex < invalidChoices.size()) {
                    return invalidChoices.get(choiceIndex++);
                }
                return EXIT_GAME;
            }
        };

        Game game = new Game(System.nanoTime(), playerInput, players);

        assertEquals(0, game.getRound());
        game.startGame();
        assertEquals(1, game.getRound());
    }

    @Test
    void testViewScoreMenuSelection() {
        Player[] players = { new Player(1) };
        String scannerInput = "\n"; // Enter to continue after viewing score
        Scanner testScanner = new Scanner(scannerInput);
        PlayerInput playerInput = new PlayerInput(testScanner) {
            private int choiceIndex = 0;

            @Override
            public int getMenuChoice() {
                if (choiceIndex == 0) {
                    choiceIndex++;
                    return 2; // View score option
                }
                return EXIT_GAME;
            }
        };

        Game game = new Game(System.nanoTime(), playerInput, players);
        assertEquals(0, game.getRound());
        game.startGame();
        assertEquals(1, game.getRound());
    }

    @Test
    void testDuplicateScoringCategory() {
        Player[] players = { new Player(1) };
        PlayerInput playerInput = new PlayerInput(null) {
            private int choiceIndex = 0;

            @Override
            public int getMenuChoice() {
                if (choiceIndex <= 2) {
                    choiceIndex++;
                    return CHOOSE_SCORING;
                }
                return EXIT_GAME;
            }

            @Override
            public Category getScoringCategory() {
                if (choiceIndex <= 3) {
                    choiceIndex++;
                    return Category.ONES;
                }
                return null;
            }
        };

        Game game = new Game(System.nanoTime(), playerInput, players);
        assertEquals(0, game.getRound());
        game.startGame();
        assertEquals(2, game.getRound());
        assertTrue(players[0].getScoreSheet().isCategoryUsed(Category.ONES));
    }
}
