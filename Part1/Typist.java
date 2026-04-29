package Part1;

/**
 * A typist who participates in a typing race.
 * A typist has characteristics, represented by attributes.
 * New typists can be defined with just a name, symbol and accuracy.
 * Accuracy can only be between 0.0 and 1.0.
 * 
 * Main method only for testing purposes. Not involved in the normal operations of Typist and TypingRace.
 * Do not run 'java Typist' if want to simulate a typing race. This is just a feeder class.
 *
 *
 * @author Kartik Jain
 * @version 24/04/2026
 */
public class Typist
{
    // Fields of class Typist
    // One of them tracks how far along the passage the typist has reached.
    // Another tracks whether the typist is currently burnt out.
    // A third tracks HOW MANY turns of burnout remain (not just whether they are burnt out).
    // The last one holds whether the typist just mistyped.

    private String name;
    private char symbol;
    private int progress;
    private boolean burntOut;
    private int burnoutTurns;
    private double accuracy;
    private boolean mistyped;


    // Constructor of class Typist
    /**
     * Constructor for objects of class Typist.
     * Creates a new typist with a given symbol, name, and accuracy rating.
     *
     * @param typistSymbol  a single Unicode character representing this typist (e.g. '①', '②', '③')
     * @param typistName    the name of the typist (e.g. "TURBOFINGERS")
     * @param typistAccuracy the typist's accuracy rating, between 0.0 and 1.0
     */
    public Typist(char typistSymbol, String typistName, double typistAccuracy)
    {
        if (typistAccuracy < 0.0 || typistAccuracy > 1.0) {
            System.out.println("Accuracy of typist must be between 0.0 and 1.0");
            throw new IllegalArgumentException("Accuracy of typist must be between 0.0 and 1.0");
        } else {
            name = typistName;
            symbol = typistSymbol;
            progress = 0;
            burntOut = false;
            burnoutTurns = 0;
            accuracy = typistAccuracy;
            mistyped = false;
        }
    }


    // Methods of class Typist

    /**
     * Main method for testing purposes. Commented out as not good practice to leave test code active.
     * 
     * Includes 5 test cases, respectively testing for:
     * - progress cannot go below zero after calling slideBack()
     * - burnout correctly counts down turn by turn and clears at zero
     * - resetToStart() clears both progress and burnout state
     * - accuracy cannot be set outside the 0.0–1.0 range
     * - Normal forward movement via typeCharacter()
     */
    // public static void main(String[] args) {
    //     Typist typist = new Typist('\u2460', "TURBOFINGERS", 0.6);
    //     for (int i = 0; i < 9; i++) {
    //         typist.typeCharacter();
    //     }

    //     // Test Case 1
    //     System.out.println("Typist's progress is " + typist.getProgress());
    //     for (int i = 0; i < 7; i++) {
    //         typist.slideBack(2);
    //         System.out.println("Typist's current progress is " + typist.getProgress());
    //     }

    //     // Test Case 2
    //     typist.burnOut(3);
    //     for (int i = 0; i < 3; i++)
    //     {
    //         System.out.println("Burnt out: " + typist.isBurntOut());
    //         typist.recoverFromBurnout();
    //     }
    //     System.out.println("Burnt out: " + typist.isBurntOut());

    //     // Test Case 3
    //     typist.burnOut(5);
    //     System.out.println("Typist's progress is " + typist.getProgress());
    //     System.out.println("Burnt out: " + typist.isBurntOut());
    //     System.out.println("Burnout turns left: " + typist.getBurnoutTurnsRemaining());
    //     typist.resetToStart();
    //     System.out.println("\nNew Race initiated.");
    //     System.out.println("Typist's progress is " + typist.getProgress());
    //     System.out.println("Burnt out: " + typist.isBurntOut());
    //     System.out.println("Burnout turns left: " + typist.getBurnoutTurnsRemaining());

    //     // Test Case 4
    //     typist.setAccuracy(-3.5);
    //     System.out.println("Typist's accuracy is " + typist.getAccuracy());
    //     typist.setAccuracy(2.5);
    //     System.out.println("Typist's accuracy is " + typist.getAccuracy());
    //     @SuppressWarnings("unused")
    //     Typist t2 = new Typist('\u2461', "MR_TYPO", 5.0);

    //     // Test Case 5
    //     System.out.println("Typist's progress is " + typist.getProgress());
    //     for (int i = 0; i < 3; i++) {
    //         typist.typeCharacter();
    //         System.out.println("Another character typed correctly.");
    //         System.out.println("Typist's current progress is " + typist.getProgress());
    //     }
    //     typist.burnOut(1);
    //     typist.typeCharacter(); // fail
    //     System.out.println("Typist's current progress is " + typist.getProgress());
    //     typist.recoverFromBurnout();
    //     typist.typeCharacter(); // success
    //     System.out.println("Typist's current progress is " + typist.getProgress());

    //     return;
    // }


    /**
     * Sets this typist into a burnout state for a given number of turns.
     * A burnt-out typist cannot type until their burnout has worn off.
     *
     * @param turns the number of turns the burnout will last
     */
    public void burnOut(int turns)
    {
        if (turns <= 0) {
            System.out.println("Burnout turns must be greater than zero.");
        } else {
            burntOut = true;
            burnoutTurns = turns;
        }
        return;
    }

    /**
     * Reduces the remaining burnout counter by one turn.
     * When the counter reaches zero, the typist recovers automatically.
     * Has no effect if the typist is not currently burnt out.
     */
    public void recoverFromBurnout()
    {
        if (burntOut == true) {
            burnoutTurns--;
            if (burnoutTurns == 0) {
                burntOut = false;
            }
        }
        return;
    }

    /**
     * Returns the typist's accuracy rating.
     *
     * @return accuracy as a double between 0.0 and 1.0
     */
    public double getAccuracy()
    {
        return accuracy;
    }

    /**
     * Returns the typist's current progress through the passage.
     * Progress is measured in characters typed correctly so far.
     * Note: this value can decrease if the typist mistypes.
     *
     * @return progress as a non-negative integer
     */
    public int getProgress()
    {
        return progress;
    }

    /**
     * Returns the name of the typist.
     *
     * @return the typist's name as a String
     */
    public String getName()
    {
        return name;
    }

    /**
     * Returns the character symbol used to represent this typist.
     *
     * @return the typist's symbol as a char
     */
    public char getSymbol()
    {
        return symbol;
    }

    /**
     * Returns the number of turns of burnout remaining.
     * Returns 0 if the typist is not currently burnt out.
     *
     * @return burnout turns remaining as a non-negative integer
     */
    public int getBurnoutTurnsRemaining()
    {
        return burnoutTurns;
    }

    /**
     * Resets the typist to their initial state, ready for a new race.
     * Progress returns to zero, burnout is cleared entirely.
     */
    public void resetToStart()
    {
        progress = 0;
        burntOut = false;
        burnoutTurns = 0;
        mistyped = false;
        return;
    }

    /**
     * Returns true if this typist is currently burnt out, false otherwise.
     *
     * @return true if burnt out
     */
    public boolean isBurntOut()
    {
        return burntOut;
    }

    /**
     * Advances the typist forward by one character along the passage.
     * Should only be called when the typist is not burnt out.
     */
    public void typeCharacter()
    {
        if (!burntOut) {
            progress++;
        } else {
            System.out.println("Typist is currently burntout. Cannot type.");
        }
        return;
    }

    /**
     * Moves the typist backwards by a given number of characters (a mistype).
     * Progress cannot go below zero — the typist cannot slide off the start.
     *
     * @param amount the number of characters to slide back (must be positive)
     */
    public void slideBack(int amount)
    {
        if (amount > 0) {
            progress = progress - amount;
            if (progress < 0)
            {
                progress = 0;
            }
        } else {
            System.out.println("Slide back amount must be positive. (i.e. mistype should have been 1 or more characters.)");
        }
        return;
    }

    /**
     * Sets the accuracy rating of the typist.
     * Values below 0.0 should be set to 0.0; values above 1.0 should be set to 1.0.
     *
     * @param newAccuracy the new accuracy rating
     */
    public void setAccuracy(double newAccuracy)
    {
        if (newAccuracy < 0.0) {
            accuracy = 0.0;
            System.out.println("Accuracy has set to the lower bound of 0.0");
        } else if (newAccuracy > 1.0) {
            accuracy = 1.0;
            System.out.println("Accuracy has set to the upper bound of 1.0");
        } else {
            accuracy = newAccuracy;
        }
        return;
    }

    /**
     * Sets the symbol used to represent this typist.
     *
     * @param newSymbol the new symbol character
     */
    public void setSymbol(char newSymbol)
    {
        symbol = newSymbol;
        return;
    }

    /**
     * Sets this typist's mistyped flag to whichever boolean value provided as an argument.
     * 
     * @param value the truth value representing if typist just mistyped
     */
    public void setMistyped(boolean value)
    {
        mistyped = value;
        return;
    }

    /**
     * Returns true if this typist just mistyped, false otherwise.
     *
     * @return true if just mistyped
     */
    public boolean justMistyped()
    {
        return mistyped;
    }

}
