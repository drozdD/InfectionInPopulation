package org.example.states;

import org.example.Individual;

public class HealthyState implements HealthState {
    @Override
    public void handleContact(Individual context, Individual other) {
        HealthState otherState = other.getState();
        if (otherState instanceof InfectedSymptomaticState) {
            context.setState(new InfectedSymptomaticState()); // Or random? Instructions say 100% from symptomatic
        } else if (otherState instanceof InfectedAsymptomaticState) {
            if (Math.random() < 0.5) {
                infect(context);
            }
        }
    }

    private void infect(Individual context) {
         if (Math.random() < 0.5) {
            context.setState(new InfectedSymptomaticState());
        } else {
            context.setState(new InfectedAsymptomaticState());
        }
    }

    @Override
    public void update(Individual context, double dt) {
        // Healthy people don't change state over time unless infected
    }

    @Override
    public String getName() {
        return "Healthy";
    }
}
