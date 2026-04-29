/**
 * An Abstract Data Type (Record + Getter and Setter methods), 
 * that represents the possible difficulty modifiers that can be applied to all the typists simultaneously.
 * 
 * Autocorrect On/Off: When enabled, the slideBack amount is halved, simulating modern phone keyboards.
 * Caffeine Mode: All typists gain a temporary speed boost for the first 10 turns, followed by increased burnout risk.
 * Night Shift: Accuracy ratings are slightly reduced across the board: everyone is tired.
 *
 * @author Kartik Jain
 * @version 1.0
 */
public class DifficultyModifiers {
    private boolean autocorrect;
    private boolean caffeineMode;
    private boolean nightShift;


    public void setAutocorrect(boolean value) {
        autocorrect = value;
        return;
    }


    public void setCaffeineMode(boolean value) {
        caffeineMode = value;
        return;
    }


    public void setNightShift(boolean value) {
        nightShift = value;
        return;
    }

    public boolean getAutocorrect() {
        return autocorrect;
    }


    public boolean getCaffeineMode() {
        return caffeineMode;
    }

    
    public boolean getNightShift() {
        return nightShift;
    }
}
