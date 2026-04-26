package Part2;

import javax.swing.*;
import Part1.*;

public class TypingRaceGUI extends TypingRace {

    public TypingRaceGUI(int passageLength) {
        super(passageLength);
    }

    public static void main(String[] args) {
        JFrame window = new JFrame("The Typing Race");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setVisible(true);

        return;
    }

    public void startRaceGUI() {

    }

}