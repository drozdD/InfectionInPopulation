package org.example.states;

import org.example.Individual;
import java.util.Random;

public class InfectedSymptomaticState implements HealthState {
    private final double recoveryTime;
    private static final Random random = new Random();

    public InfectedSymptomaticState() {
        // Recovery time between 20 and 30 seconds
        this.recoveryTime = 20 + random.nextDouble() * 10;
    }

    @Override
    public void handleContact(Individual context, Individual other) {
        // Already infected, does not get infected again
    }

    @Override
    public void update(Individual context, double dt) {
        if (context.getTimeInState() >= recoveryTime) {
            context.setState(new ImmuneState());
        }
    }

    @Override
    public String getName() {
        return "Infected (Symptomatic)";
    }
}
