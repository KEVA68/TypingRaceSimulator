import javax.swing.*;
import java.awt.*;
import java.lang.Math;
import java.util.concurrent.TimeUnit;
import java.io.*;

/**
 * A typing race GUI simulation. Three typists race to complete a passage of text,
 * advancing character by character — or sliding backwards when they mistype.
 *
 * Originally written by Ty Posaurus, who left this project to "focus on his
 * two-finger technique". He assured us the code was "basically done".
 * We have found evidence to the contrary.
 *
 * @author Kartik Jain
 * @version 1.0
 */
public class TypingRaceFrame extends JFrame
{
    private int passageLength;   // Total characters in the passage to type
    private Typist[] seats;     // Contains all the typists participating in the race
    private String passageSize;
    private String passage;    // The passage of text that the typist is progressing through
    private DifficultyModifiers modifiers;  // Record storing the states of optional modifiers
    private int turns;  // Number of times advanceTypist() has executed for each typist since the start of the race.

    // UI
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);
    private JPanel typistSelectionPanel = new JPanel();
    private JPanel typistCustomisePanel = new JPanel();
    private JPanel passageSizeSelectionPanel = new JPanel();
    private JPanel passageSelectPanel = new JPanel();
    private JPanel customPassagePanel = new JPanel();
    private JPanel racePanel = new JPanel();
    // Stores a copy of the text pane used to show the passage being highlighted for each typist. Array will have same length as seats.
    private JTextPane[] textPanes;
    private JLabel[] typistNameLabels;

    // Accuracy thresholds for mistype and burnout events
    // (Ty tuned these values "by feel". They may need adjustment.)
    private static final double MISTYPE_BASE_CHANCE = 0.3;
    private static final int    SLIDE_BACK_AMOUNT   = 2;
    private static final int    BURNOUT_DURATION    = 3;
    private static final double WINNER_ACCURACY_INCREASE = 0.02;
    private static final double BURNOUT_ACCURACY_DECREASE = 0.005;
    
    /**
     * Main method.
     * Creates a window with multiple cards, 
     * where the first card shown on execution is determined by the order of cards created in the constructor.
     */
    public static void main(String[] args) {
        new TypingRaceFrame();
    }

    /**
     * Constructor. Creates a new window with 6 cards. 
     * Note that upon window first rendering, user choses number of typists, overruling the initialisations of the 3 arrays in this method.
     * Initially there are no typists seated.
     * 
     * Contains code to initialise a new window with multiple cards on top of each other.
     */
    public TypingRaceFrame()
    {
        seats = new Typist[3];
        textPanes = new JTextPane[3];
        typistNameLabels = new JLabel[3];
        passageSize = "unknown";
        modifiers = new DifficultyModifiers();
        turns = 0;

        // Populate some of the cards/panels in the program.
        typistSelectionPanel = populateTypistSelectionPanel(typistSelectionPanel);
        passageSizeSelectionPanel = populateSizeSelectionPanel(passageSizeSelectionPanel);
        customPassagePanel = populateCustomPassagePanel(customPassagePanel);

        // Add all cards we have to the mainPanel here.
        mainPanel.add(typistSelectionPanel, "Typist Selection");
        mainPanel.add(typistCustomisePanel, "Typist Customisation");
        mainPanel.add(passageSizeSelectionPanel, "Passage Size Selection");
        mainPanel.add(passageSelectPanel, "Passage Selection");
        mainPanel.add(customPassagePanel, "Custom Passage Editor");
        mainPanel.add(racePanel, "Race Simulation");

        add(mainPanel);
        setTitle("Typing Race Simulator");
        setSize(1250, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }


    /**
     * Seat Count and Difficulty Modifiers.
     * Populates the typist selection panel to include a slider and 3 checkboxes that each represent a configuration preference.
     * 
     * @param panel the Typist Selection panel, which is empty as a prerequisite.
     * @return the same panel that was given as an argument, but now populated with a heading message, slider, 3 checkboxes and a submit button. 
     */
    private JPanel populateTypistSelectionPanel(JPanel panel) {
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.DARK_GRAY); // Grey background box
        
        JLabel racePreferencesMsg = new JLabel("Please select your configuration preferences below.");
        racePreferencesMsg.setForeground(Color.WHITE); // White text
        racePreferencesMsg.setFont(new Font("Helvetica", 0, 20));
        racePreferencesMsg.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(racePreferencesMsg, BorderLayout.NORTH);

        JPanel racePreferencesEntry = new JPanel();

        JPanel typistQuantityPanel = new JPanel();
        JLabel typistQuantityMsg = new JLabel("Please select the number of typists wanted (2-6).");
        JSlider typistQuantitySlider = new JSlider(2, 6, 3);
        typistQuantitySlider.setPaintTrack(true);
        typistQuantitySlider.setMajorTickSpacing(1);
        typistQuantitySlider.setPaintLabels(true);
        typistQuantityPanel.add(typistQuantityMsg);
        typistQuantityPanel.add(typistQuantitySlider);


        JCheckBox autocorrect = new JCheckBox("Autocorrect");
        JCheckBox caffeine = new JCheckBox("Caffeine Mode");
        JCheckBox nightShift = new JCheckBox("Night Shift");
        JButton confirmEntry = new JButton("Confirm Preferences");
        confirmEntry.setPreferredSize(new Dimension(200, 40));
        confirmEntry.setBackground(Color.DARK_GRAY);
        confirmEntry.setOpaque(true);

        racePreferencesEntry.add(typistQuantityPanel);
        racePreferencesEntry.add(autocorrect);
        racePreferencesEntry.add(caffeine);
        racePreferencesEntry.add(nightShift);
        racePreferencesEntry.add(confirmEntry);

        confirmEntry.addActionListener(e -> {
            int userEntry = typistQuantitySlider.getValue();
            seats = new Typist[userEntry];
            textPanes = new JTextPane[userEntry];
            typistNameLabels = new JLabel[userEntry];

            modifiers.setAutocorrect(autocorrect.isSelected());
            modifiers.setCaffeineMode(caffeine.isSelected());
            modifiers.setNightShift(nightShift.isSelected());

            typistCustomisePanel = populateTypistCustomisePanel(typistCustomisePanel);
            cardLayout.show(mainPanel, "Typist Customisation");
        });
        
        panel.add(racePreferencesEntry, BorderLayout.CENTER);

        return panel;
    }


    /**
     * Populates the typist customise panel to include multiple boxes that each represent a new typist needing a name, symbol and accuracy.
     * 
     * @param panel typist customisation panel, which is empty as a prerequisite.
     * @return the same panel that was given as an argument, but now populated with multiple boxes, each asking for a name, symbol and accuracy.
     */
    @SuppressWarnings("unchecked")
    private JPanel populateTypistCustomisePanel (JPanel panel) {
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.DARK_GRAY); // Grey background box
        
        JLabel racePreferencesMsg = new JLabel("Please create your typists below:");
        racePreferencesMsg.setForeground(Color.WHITE); // White text
        racePreferencesMsg.setFont(new Font("Helvetica", 0, 20));
        racePreferencesMsg.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(racePreferencesMsg, BorderLayout.NORTH);

        JPanel customiseEntry = new JPanel(new GridLayout(1, seats.length));
        JTextField[] names = new JTextField[seats.length];
        JComboBox<Character>[] symbols = new JComboBox[seats.length];
        JSlider[] accuracies = new JSlider[seats.length];

        for (int i = 0; i < seats.length; i++) {
            JPanel newTypistPanel = new JPanel(new GridLayout(4, 1));
            newTypistPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            JLabel Identifier = new JLabel("Typist " + (i+1));
            newTypistPanel.add(Identifier);

            JPanel newTypistName = new JPanel();
            JLabel EnterNameLabel = new JLabel("Enter new Typist name?");
            JTextField EnterNameField = new JTextField(10);
            newTypistName.add(EnterNameLabel);
            newTypistName.add(EnterNameField);
            newTypistPanel.add(newTypistName);
            names[i] = EnterNameField;

            JPanel newTypistSymbol = new JPanel();
            JLabel ChooseSymbolLabel = new JLabel("Choose Typist Symbol?");
            Character[] SymbolArray = {'\u2460', '\u2461', '\u2462', '\u2463', '\u2464', '\u2465'};
            JComboBox<Character> ChooseSymbolField = new JComboBox<>(SymbolArray);
            newTypistSymbol.add(ChooseSymbolLabel);
            newTypistSymbol.add(ChooseSymbolField);
            newTypistPanel.add(newTypistSymbol);
            symbols[i] = ChooseSymbolField;

            JPanel newTypistAccuracy = new JPanel();
            JLabel EnterAccuracy = new JLabel("Accuracy calculated?");
            JSlider AccuracySlider = new JSlider(0, 100);
            AccuracySlider.setPaintTrack(true);
            AccuracySlider.setPaintLabels(true);
            newTypistName.add(EnterAccuracy);
            newTypistName.add(AccuracySlider);
            newTypistPanel.add(newTypistAccuracy);
            accuracies[i] = AccuracySlider;

            customiseEntry.add(newTypistPanel);
        }

        JButton confirmEntry = new JButton("Confirm Typists");
        confirmEntry.setPreferredSize(new Dimension(200, 40));
        confirmEntry.setBackground(Color.ORANGE);
        confirmEntry.setOpaque(true);
        panel.add(confirmEntry, BorderLayout.SOUTH);

        confirmEntry.addActionListener(e -> {
            for (int i = 0; i < seats.length; i++)
            {
                char c =((char)symbols[i].getSelectedItem());
                double accuracy = (double) accuracies[i].getValue();
                addTypist(new Typist(c , names[i].getText(), accuracy / 100.0), (i+1));
            }

            cardLayout.show(mainPanel, "Passage Size Selection");
        });
        
        panel.add(customiseEntry, BorderLayout.CENTER);

        return panel;
}



    /**
     * Populates the passage size selection panel to include 4 buttons that each represent a passage size (short, medium, long and custom).
     * 
     * @param panel the passage size selction panel, which is empty as a prerequisite.
     * @return the same panel that was given as an argument, but now populated with a heading message and 4 buttons: 
     * short, medium, long and custom.
     */
    private JPanel populateSizeSelectionPanel(JPanel panel) {  
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.DARK_GRAY); // Grey background box
        
        JLabel chooseSizeMsg = new JLabel("Please choose a passage size.");
        chooseSizeMsg.setForeground(Color.WHITE); // White text
        chooseSizeMsg.setFont(new Font("Helvetica", 0, 20));
        chooseSizeMsg.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(chooseSizeMsg, BorderLayout.NORTH);

        JPanel sizeList = new JPanel(new GridLayout(4, 1, 0, 10));
        JButton shortPassage = new JButton("Short Passage");
        JButton mediumPassage = new JButton("Medium Passage");
        JButton longPassage = new JButton("Long Passage");
        JButton customPassage = new JButton("Custom Passage - Use your own");
        
        sizeList.add(shortPassage);
        sizeList.add(mediumPassage);
        sizeList.add(longPassage);
        sizeList.add(customPassage);

        panel.add(sizeList, BorderLayout.CENTER);

        shortPassage.addActionListener(e -> {
            cardLayout.show(mainPanel, "Passage Selection");
            passageSize = "short";
            try {
                passageSelectPanel = populatePassageSelectPanel(passageSelectPanel);
            } catch (Exception e1) {
                JOptionPane.showMessageDialog(this, "An Error has occured in reading from file. Try again later.");
            }
        });
        mediumPassage.addActionListener(e -> {
            cardLayout.show(mainPanel, "Passage Selection");
            passageSize = "medium";
            try {
                passageSelectPanel = populatePassageSelectPanel(passageSelectPanel);
            } catch (Exception e1) {
                JOptionPane.showMessageDialog(this, "An Error has occured in reading from file. Try again later.");
            }
        });
        longPassage.addActionListener(e -> {
            cardLayout.show(mainPanel, "Passage Selection");
            passageSize = "long";
            try {
                passageSelectPanel = populatePassageSelectPanel(passageSelectPanel);
            } catch (Exception e1) {
                JOptionPane.showMessageDialog(this, "An Error has occured in reading from file. Try again later.");
            }
        });
        customPassage.addActionListener(e -> {
            cardLayout.show(mainPanel, "Custom Passage Editor");
            passageSize = "custom";
        });
        
        return panel;
    }


    /**
     * Populates the passage selection panel to include radio buttons that each represent a passage.
     * Uses the passage size chosen by user in previous card/panel to selective import the correct set of passages from text files.
     * 
     * @param panel the passage selction panel, which is empty as a prerequisite.
     * @return the same panel that was given as an argument, but now populated with a heading message and radio buttons,
     * each representing a passage.
     */
    private JPanel populatePassageSelectPanel(JPanel panel) throws IOException {
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.DARK_GRAY); // Grey background box
        
        JLabel choosePassageMsg = new JLabel("Please choose a passage from the list.");
        choosePassageMsg.setForeground(Color.WHITE); // White text
        choosePassageMsg.setFont(new Font("Helvetica", 0, 20));
        choosePassageMsg.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(choosePassageMsg, BorderLayout.NORTH);

        String[] passageList;

        if (passageSize.equals("short")) {
            // get short.txt file
            passageList = getFileAsArray("short.txt");
        } else if (passageSize.equals("medium")) {
            // get medium.txt file
            passageList = getFileAsArray("medium.txt");
        } else {
            // get long.txt file
            passageList = getFileAsArray("long.txt");
        }

        JPanel passageOptions = new JPanel(new FlowLayout());

        ButtonGroup passagesGroup = new ButtonGroup();

        for (int i = 0; i < passageList.length; i++) {
            JRadioButton passage = new JRadioButton("<html>" + passageList[i] + "</html>");
            passageOptions.add(passage);
            passagesGroup.add(passage);
            int passagePosition = i;
            passage.addActionListener(e -> {
                raceSetup(passageList, passagePosition);
            });
        }
        
        panel.add(passageOptions, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Populates the custom passage editor panel to include a text area to write a new passage.
     * 
     * @param panel the custom passage editor panel, which is empty as a prerequisite.
     * @return the same panel that was given as an argument, but now populated with a heading message, an editable text area
     * and a confirm button.
     */
    private JPanel populateCustomPassagePanel(JPanel panel) {
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.DARK_GRAY); // Grey background box
        
        JLabel choosePassageMsg = new JLabel("Please enter a custom passage.");
        choosePassageMsg.setForeground(Color.WHITE); // White text
        choosePassageMsg.setFont(new Font("Helvetica", 0, 20));
        choosePassageMsg.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(choosePassageMsg, BorderLayout.NORTH);

        String[] passageList = new String[1];

        JPanel passageEntryAndConfirm = new JPanel();

        JTextArea passageEntry = new JTextArea(30, 40);
        passageEntry.setLineWrap(true);
        JButton confirmEntry = new JButton("Confirm Entry");
        confirmEntry.setPreferredSize(new Dimension(120, 40));
        confirmEntry.setBackground(Color.DARK_GRAY);
        confirmEntry.setOpaque(true);

        passageEntryAndConfirm.add(passageEntry);
        passageEntryAndConfirm.add(confirmEntry);
        confirmEntry.addActionListener(e -> {
            String userEntry = passageEntry.getText();
            if (userEntry.equals("")) {
                JOptionPane.showMessageDialog(this, "Custom passage must not be empty. Please enter some text in the text field.");
            } else {
                passageList[0] = userEntry;
                raceSetup(passageList, 0);
            }
        });
        
        panel.add(passageEntryAndConfirm, BorderLayout.CENTER);

        return panel;
    }


    /**
     * Sets the passage and passage length instance variables of the race.
     * Adds the typists to the race, switches the panel shown to the Race simulation panel and starts the race.
     * 
     * @param passages the array (String[]) of passages from which the passage was chosen by the user.
     * @param passagePosition the index position of the passage selected by user in the array of passages.
     */
    private void raceSetup(String[] passages, int passagePosition) {
        passage = passages[passagePosition];
        passageLength = passage.length();

        if (modifiers.getNightShift())
        {
            for (Typist seat: seats)
            {
                seat.setAccuracy(seat.getAccuracy() - 0.01);
            }
        }

        cardLayout.show(mainPanel, "Race Simulation");
        startRaceGUI();
        return;
    }


    /**
     * Sets the initial content of the race panel, which then gets updated by printRace() repeatedly.
     * 
     * @param panel the race panel, which is empty as a prerequisite.
     * @return the same panel that was given as an argument, but now populated with a heading, labels and text panes.
     */
    private JPanel populateRacePanel(JPanel panel) {  
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.DARK_GRAY); // Grey background box
        
        JLabel heading = new JLabel("TYPING RACE — passage length: " + passageLength + " chars\n");
        heading.setForeground(Color.WHITE); // White text
        heading.setFont(new Font("Helvetica", 0, 20));
        heading.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(heading, BorderLayout.NORTH);

        JPanel race = new JPanel(new GridLayout(seats.length, 2, 0, 10));

        for (int seatNumber = 0; seatNumber < seats.length; seatNumber++)
        {
            JLabel typistName = new JLabel(seats[seatNumber].getSymbol() + " " + seats[seatNumber].getName());
            typistNameLabels[seatNumber] = typistName;
            JTextPane passageTextPane = new JTextPane();
            passageTextPane.setEditable(false);
            passageTextPane.setFont(new Font("Monospaced", Font.BOLD, 16));
            passageTextPane.setText(passage);
            textPanes[seatNumber] = passageTextPane;

            race.add(typistName);
            race.add(passageTextPane);
        }

        panel.add(race, BorderLayout.CENTER);
        panel.revalidate();
        panel.repaint();
        return panel;
    }


    /**
     * Seats a typist at the given seat number, if the seat exists in seats array.
     * And is not occupied.
     *
     * @param theTypist  the typist to seat
     * @param seatNumber the seat to place them in (1–3)
     */
    public void addTypist(Typist theTypist, int seatNumber)
    {
        for (int seat = 1; seat <= seats.length; seat++) {
            if (seat == seatNumber) {
                if (seats[seat-1] == null) {
                    seats[seat-1] = theTypist;
                } else {
                    System.out.println("Seat " + seatNumber + " is already occupied.");
                    JOptionPane.showMessageDialog(this, "Seat " + seatNumber + " is already occupied.");
                }
                return;
            }
        }
        
        System.out.println("Cannot seat typist at seat " + seatNumber + " — there is no such seat.");
        JOptionPane.showMessageDialog(this, "Cannot seat typist at seat " + seatNumber + " — there is no such seat.");
        return;
    }

    /**
     * Starts the typing race, only if all seats are occupied.
     * All typists are reset to the beginning, then the simulation runs
     * turn by turn until one typist completes the full passage.
     *
     */
    public void startRaceGUI()
    {
        Timer raceTimer = new Timer(100, null);

        // Reset all typists to the start of the passage. If any seat is empty, inform user and exit program.
        for (Typist seat : seats) {
            if (seat == null) {
                JOptionPane.showMessageDialog(this, "Not all " + seats.length + " seats have been occupied. Please fill all seats and then try again.");
                dispose();
                return;
            }
            seat.resetToStart();
        }

        racePanel = populateRacePanel(racePanel);

        raceTimer.addActionListener(e -> {
            boolean finished = false;
            Typist winner = null;

            // Advance each typist by one turn
            for (Typist seat : seats) {
                advanceTypist(seat);
            }
            turns++;

            // Update screen to show current state of the race
            printRace();

            // Check if any typist has finished the passage
            for (Typist seat : seats) {
                if (raceFinishedBy(seat)) {
                    finished = true;
                    winner = seat;
                }
            }

            if (finished) {
                ((Timer)e.getSource()).stop();
                printWinnerAndSetNewAccuracy(winner);
            }            
        });

        raceTimer.start();
        return;
    }

    /**
     * Simulates one turn for a typist.
     *
     * If the typist is burnt out, they recover one turn's worth and skip typing.
     * Otherwise:
     *   - They may type a character (advancing progress) based on their accuracy.
     *   - They may burn out — more likely for very high-accuracy typists
     *     who are pushing themselves too hard.
     *   - They may mistype (sliding back) — the chance of a mistype should decrease
     *     for more accurate typists.
     * 
     * Mistype and burnout are mutually exclusive. If typist burns out, they cannot mistype.
     *
     * @param theTypist the typist to advance
     */
    private void advanceTypist(Typist theTypist)
    {
        double burnoutModifier = 0.05;
        if (modifiers.getCaffeineMode() && (turns < 10))
        {
            try { // Speed Boost
                TimeUnit.MILLISECONDS.sleep(0);
            } catch (Exception e) {}
        } else if (modifiers.getCaffeineMode())
        {
            burnoutModifier = burnoutModifier + burnoutModifier; // double burnout risk
            try {
                TimeUnit.MILLISECONDS.sleep(100);
            } catch (Exception e) {}
        } else
        {
            try {
                TimeUnit.MILLISECONDS.sleep(100);
            } catch (Exception e) {}
        }


        if (theTypist.isBurntOut())
        {
            // Recovering from burnout — skip this turn
            theTypist.recoverFromBurnout();
            return;
        }

        // Attempt to type a character
        if (Math.random() < theTypist.getAccuracy())
        {
            theTypist.typeCharacter();
        }

        // Burnout check — pushing too hard increases burnout risk
        // (probability scales with accuracy squared, capped at ~0.05)
        if (Math.random() < burnoutModifier * theTypist.getAccuracy() * theTypist.getAccuracy())
        {
            theTypist.burnOut(BURNOUT_DURATION);
            double reducedAccuracy = theTypist.getAccuracy() - BURNOUT_ACCURACY_DECREASE;
            theTypist.setAccuracy(reducedAccuracy);
            return; // Mistype cannot happen if burnout occurs.
        }

        // Mistype check — the probability should reflect the typist's accuracy
        // If autocorrect is on (true), then slideBack amount is halved.
        if (Math.random() < (MISTYPE_BASE_CHANCE * (1.0 - theTypist.getAccuracy())))
        {
            if (modifiers.getAutocorrect())
            {
                theTypist.slideBack(SLIDE_BACK_AMOUNT / 2);
            } else
            {
                theTypist.slideBack(SLIDE_BACK_AMOUNT);
            }
            theTypist.setMistyped(true);
        }

        return;
    }

    /**
     * Returns true if the given typist has completed the full passage.
     *
     * @param theTypist the typist to check
     * @return true if their progress has reached or passed the passage length
     */
    private boolean raceFinishedBy(Typist theTypist)
    {
        return (theTypist.getProgress() >= passageLength);
    }

    /**
     * Updates the current state of the race in the GUI window.
     * Shows how much of the passage has been covered by the Typist, burnout state,
     * and a WPM estimate based on current progress.
     */
    private void printRace()
    {
        for (int seatNumber = 0; seatNumber < seats.length; seatNumber++)
        {
            JLabel label = typistNameLabels[seatNumber];
            printSeat(seats[seatNumber], label);

            JTextPane pane = textPanes[seatNumber];
            javax.swing.text.StyledDocument Document = pane.getStyledDocument();
            int length = Document.getLength();
            int progress = seats[seatNumber].getProgress();
            if (progress > length) {
                progress = length;
            }

            // New style defined for text that has already been typed.
            javax.swing.text.Style typedStyle = pane.addStyle("Typed", null);
            javax.swing.text.StyleConstants.setForeground(typedStyle, Color.GREEN);
            javax.swing.text.StyleConstants.setBold(typedStyle, true);

            // New style defined for text that is yet to be typed.
            javax.swing.text.Style yetToTypeStyle = pane.addStyle("YetToType", null);
            javax.swing.text.StyleConstants.setForeground(yetToTypeStyle, Color.GRAY);
            javax.swing.text.StyleConstants.setBold(yetToTypeStyle, false);

            Document.setCharacterAttributes(0, progress, typedStyle, true);
            Document.setCharacterAttributes(progress, length - progress, yetToTypeStyle, true);
        }

        return;
    }

    /**
     * Updates a single typist's label in the racePanel to show their real-time accuracy,
     * and if burnout or just mistyped.
     *
     * Examples:
     *   TURBOFINGERS (Accuracy: 0.85)
     *   HUNT_N_PECK  (Accuracy: 0.40) BURNT OUT (2 turns)
     *
     * @param theTypist the typist whose lane to print
     * @param label the label which is to be updated
     */
    private void printSeat(Typist theTypist, JLabel label)
    {
        if (theTypist.isBurntOut())
        {
            label.setText(theTypist.getSymbol() + " " + theTypist.getName()
                + " (Accuracy: " + theTypist.getAccuracy() + ")"
                + " BURNT OUT (" + theTypist.getBurnoutTurnsRemaining() + " turns)");
        }
        else if (theTypist.justMistyped())
        {
            label.setText(theTypist.getSymbol() + " " + theTypist.getName()
                + " (Accuracy: " + theTypist.getAccuracy() + ")"
                + " ← just mistyped");
            theTypist.setMistyped(false);
        }
        else
        {
            label.setText(theTypist.getSymbol() + " " + theTypist.getName()
                + " (Accuracy: " + theTypist.getAccuracy() + ")");
        }
    }

    /**
     * Print the winner's name here and their old and improved accuracy, in a dialog message.
     * Also prints in the terminal to provide reassurance that the method works when making changes, 
     * as this is the last method that executes in the program.
     * Also set the improved accuracy of the winner Typist, replacing old accuracy.
     * 
     * @param winner the Typist who won the race
     */
    private void printWinnerAndSetNewAccuracy(Typist winner) {
        String winnerMessagePt1 = "And the winner is... " + winner.getName() + "! ";
        System.out.println("\n" + winnerMessagePt1);
        double improvedAccuracy = winner.getAccuracy() + WINNER_ACCURACY_INCREASE;
        String winnerMessagePt2 = "Final accuracy: " + improvedAccuracy + " (improved from " + winner.getAccuracy() + ")";
        System.out.println(winnerMessagePt2);
        JOptionPane.showMessageDialog(this, winnerMessagePt1 + winnerMessagePt2);
        winner.setAccuracy(improvedAccuracy);
        return;
    }

    /**
     * Reads each line from a file with a given file name, and stores each line as a separate element in array.
     * 
     * @param filename the file that is to be opened
     * @return an array of type string where each element is a line from the file
     * @throws IOException
     */
    private static String[] getFileAsArray(String filename) throws IOException {
        int numOfLines = 0;
        BufferedReader filereader = new BufferedReader(new FileReader(filename));
        String line = filereader.readLine();
        while (line != null) {
            numOfLines++;
            line = filereader.readLine();
        }
        filereader.close();

        String[] lines = new String[numOfLines];
        BufferedReader filereader2 = new BufferedReader(new FileReader(filename));
        for (int i = 0; i < numOfLines; i++) {
            lines[i] = filereader2.readLine();
        }
        filereader2.close();
        return lines;
    }
}
