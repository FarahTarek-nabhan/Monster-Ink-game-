package game.gui.controllers;

import game.engine.monsters.Monster;
import game.gui.views.MonsterPanel;

public class MonsterPanelController {

    private MonsterPanel panel;
    private Monster monster;

    public MonsterPanelController(MonsterPanel panel, Monster monster) {
        this.panel = panel;
        this.monster = monster;
        refresh();
    }

    public void refresh() {
        panel.setName(monster.getName());
        panel.setType(monster.getClass().getSimpleName()); 
        panel.setOriginalRole(monster.getOriginalRole().toString());

        boolean confused = monster.isConfused();
        panel.setCurrentRole(monster.getRole().toString(), confused);
        panel.setConfused(confused);
        panel.setEnergy(monster.getEnergy());
        panel.setPosition(monster.getPosition());

        panel.setShield(monster.isShielded());
        panel.setConfusion(monster.getConfusionTurns());
        panel.setFreeze(monster.isFrozen());

        
        panel.setMomentumRush(0);
        panel.setFocusMode(0);
    }
}