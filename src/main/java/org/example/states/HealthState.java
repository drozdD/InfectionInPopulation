package org.example.states;

import org.example.Individual;

public interface HealthState {
    void handleContact(Individual context, Individual other);
    void update(Individual context, double dt);
    String getName();
}
