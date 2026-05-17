package game.gui.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.control.Separator;

public class MonsterPanel extends VBox {

    
    private Label nameLabel;
    private Label typeLabel;
    private Label originalRoleLabel;
    private Label currentRoleLabel;
    private Label energyLabel;
    private Label positionLabel;

    
    private Label shieldLabel;
    private Label confusionLabel;
    private Label freezeLabel;
    private Label momentumLabel;
    private Label focusLabel;
    private boolean isScarer;
    public MonsterPanel(String title, boolean isScarer) {

        
        String accentColor = isScarer ? "#5B4FCF" : "#4CAF50";  // purple vs green
        String glowColor   = isScarer ? "#7B6FEF" : "#69FF47";
        this.isScarer = isScarer;
        this.setSpacing(8);
        this.setPadding(new Insets(14));
        this.setPrefWidth(230);
        this.setStyle(
            "-fx-background-color: #0d0d1a;" +
            "-fx-border-color: " + accentColor + ";" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 10;" +
            "-fx-background-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, " + glowColor + ", 10, 0.3, 0, 0);"
        );

        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Bangers", FontWeight.BOLD, 22));
        titleLabel.setTextFill(Color.web(glowColor));

       
        
        nameLabel       = makeLabel("Name: -");
        typeLabel       = makeLabel("Type: -");
        originalRoleLabel = makeLabel("Original Role: -");
        currentRoleLabel  = makeLabel("Current Role: -");
        energyLabel     = makeLabel("Energy: -");
        positionLabel   = makeLabel("Position: 0");

        
        Label statusTitle = new Label("— Status Effects —");
        statusTitle.setTextFill(Color.LIGHTGRAY);
        statusTitle.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        shieldLabel    = makeStatusLabel("Shield: Inactive");
        confusionLabel = makeStatusLabel("Confusion: 0 turns");
        freezeLabel    = makeStatusLabel("Freeze: Inactive");
        momentumLabel  = makeStatusLabel("Momentum Rush: 0 turns");
        focusLabel     = makeStatusLabel("Focus Mode: 0 turns");
        this.getChildren().addAll(
        	    titleLabel,
        	    new Separator(),
        	    nameLabel, typeLabel, originalRoleLabel, currentRoleLabel,
        	    energyLabel, positionLabel,
        	    new Separator(),
        	    statusTitle,
        	    shieldLabel, confusionLabel, freezeLabel, momentumLabel, focusLabel
        	);
    }

    private Label makeLabel(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.web("#c0c0d0"));
        l.setFont(Font.font("Share Tech Mono", 12));
        return l;
    }

   
    private Label makeStatusLabel(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.GRAY);
        l.setFont(Font.font("Arial", 12));
        return l;
    }

   
    public void setName(String name) {
        nameLabel.setText("Name: " + name);
    }

    public void setType(String type) {
        typeLabel.setText("Type: " + type);
    }

    public void setOriginalRole(String role) {
        originalRoleLabel.setText("Original Role: " + role);
    }

    /** Pass confused=true to highlight the role change visually */
    public void setCurrentRole(String role, boolean confused) {
        currentRoleLabel.setText("Current Role: " + role + (confused ? " ⚠ CONFUSED" : ""));
        currentRoleLabel.setTextFill(confused ? Color.ORANGE : Color.LIGHTGREEN);
    }

    public void setEnergy(int energy) {
        energyLabel.setText("⚡ SCREAM ENERGY: " + energy);
        if (energy > 60) energyLabel.setTextFill(Color.web("#69FF47"));
        else if (energy > 30) energyLabel.setTextFill(Color.YELLOW);
        else energyLabel.setTextFill(Color.web("#FF4444"));
    }

    public void setPosition(int position) {
        positionLabel.setText("Position: " + position);
    }

    public void setShield(boolean active) {
    	shieldLabel.setText("Shield: " + (active ? "ACTIVE" : "Inactive"));
        shieldLabel.setTextFill(active ? Color.CYAN : Color.GRAY);
    }

    public void setConfusion(int turnsRemaining) {
    	confusionLabel.setText("Confusion: " + (turnsRemaining > 0 ? turnsRemaining + " turns" : "None"));
    	confusionLabel.setTextFill(turnsRemaining > 0 ? Color.ORANGE : Color.GRAY);
    }

    public void setFreeze(boolean active) {
    	freezeLabel.setText("Freeze: " + (active ? "FROZEN" : "Inactive"));
        freezeLabel.setTextFill(active ? Color.LIGHTBLUE : Color.GRAY);
    }

    public void setMomentumRush(int turnsRemaining) {
    	momentumLabel.setText("Momentum Rush: " + (turnsRemaining > 0 ? turnsRemaining + " turns" : "None"));
        momentumLabel.setTextFill(turnsRemaining > 0 ? Color.YELLOW : Color.GRAY);
    }

    public void setFocusMode(int turnsRemaining) {
    	focusLabel.setText("Focus Mode: " + (turnsRemaining > 0 ? turnsRemaining + " turns" : "None"));
        focusLabel.setTextFill(turnsRemaining > 0 ? Color.LIGHTGREEN : Color.GRAY);
    }
    public void setConfused(boolean confused) {
        if (confused) {
            // Full panel border changes to opposite color = visually jarring and obvious
            this.setStyle(
                "-fx-background-color: #0d0d1a;" +
                "-fx-border-color: " + (isScarer ? "#4CAF50" : "#5B4FCF") + ";" +
                "-fx-border-width: 3;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-effect: dropshadow(gaussian, " + (isScarer ? "#69FF47" : "#7B6FEF") + ", 15, 0.5, 0, 0);"
            );
            // Big warning label
            currentRoleLabel.setStyle(
                "-fx-background-color: " + (isScarer ? "#4CAF50" : "#5B4FCF") + ";" +
                "-fx-background-radius: 4;" +
                "-fx-padding: 2 6 2 6;"
            );
        } else {
            // Restore original styling
            String accentColor = isScarer ? "#5B4FCF" : "#4CAF50";
            String glowColor   = isScarer ? "#7B6FEF" : "#69FF47";
            this.setStyle(
                "-fx-background-color: #0d0d1a;" +
                "-fx-border-color: " + accentColor + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-effect: dropshadow(gaussian, " + glowColor + ", 10, 0.3, 0, 0);"
            );
            currentRoleLabel.setStyle("");
        }
    }

   
   
    /**
     * Convenience method — update every field in one call.
     * Called by GameBoardView.updatePlayer1() / updatePlayer2() after every turn.
     */
    public void updateAll(
            String name, String type, String origRole, String currRole,
            int energy, int position,
            boolean shieldActive, int confusionTurns, boolean freezeActive,
            int momentumTurns, int focusTurns) {

        setName(name);
        setType(type);
        setOriginalRole(origRole);
        setCurrentRole(currRole, confusionTurns > 0);
        setEnergy(energy);
        setPosition(position);
        setShield(shieldActive);
        setConfusion(confusionTurns);
        setFreeze(freezeActive);
        setMomentumRush(momentumTurns);
        setFocusMode(focusTurns);
        setConfused(confusionTurns > 0);
    }
}

   
   
