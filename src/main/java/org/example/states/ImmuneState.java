package org.example.states;

import org.example.Individual;

public class ImmuneState implements HealthState {
    @Override
    public void handleContact(Individual context, Individual other) {
        // Immune, nothing happens
    }

    @Override
    public void update(Individual context, double dt) {
        // Remains immune
    }

    @Override
    public String getName() {
        return "Immune";
    }
}
