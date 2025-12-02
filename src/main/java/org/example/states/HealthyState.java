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
                // 50% chance to get infected from asymptomatic
                // When infected, does it become symptomatic or asymptomatic? 
                // Instructions don't specify clearly, but usually it's probabilistic or fixed.
                // "Jeżeli osobnik jest wrażliwy na zakażenie, to jest: zdrowy albo zakażony"
                // "Jeżeli osobnik jest zakażony, to: posiada objawy albo nie posiada objawów"
                // Let's assume 50/50 chance to be symptomatic or asymptomatic upon infection for now, or maybe just one type?
                // Actually, let's look at the instructions again.
                // "Prawdopodobieństwo zakażenia się od osobnika bezobjawowego wynosi 50%, a od osobnika z objawowym przejściem choroby — 100%."
                // It doesn't say what they become. I'll assume 50/50 split for new infections.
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
