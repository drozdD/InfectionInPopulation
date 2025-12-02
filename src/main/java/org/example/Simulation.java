package org.example;

import org.example.states.HealthState;
import org.example.states.HealthyState;
import org.example.states.ImmuneState;
import org.example.states.InfectedSymptomaticState;
import org.example.states.InfectedAsymptomaticState;
import org.example.memento.Caretaker;
import org.example.memento.SimulationMemento;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

public class Simulation {
    private List<Individual> population;
    private final double width;
    private final double height;
    private final Random random = new Random();
    private final Caretaker caretaker = new Caretaker();

    // Simulation parameters
    private static final int INITIAL_POPULATION = 50;
    private static final double SPAWN_RATE = 0.5;
    private double timeSinceLastSpawn = 0;

    public Simulation(double width, double height) {
        this.width = width;
        this.height = height;
        this.population = new CopyOnWriteArrayList<>();

        // Initialize population
        for (int i = 0; i < INITIAL_POPULATION; i++) {
            population.add(new Individual(random.nextDouble() * width, random.nextDouble() * height));
        }
    }

    public void step(double dt) {
        // Spawn new individuals
        timeSinceLastSpawn += dt;
        if (timeSinceLastSpawn > 0.7) {
            if (random.nextDouble() < SPAWN_RATE) {
                spawnIndividual();
                timeSinceLastSpawn = 0;
            }
        }

        // Update individuals
        for (Individual ind : population) {
            ind.update(dt, width, height);

            // Remove if out of bounds
            if (ind.isOutOfBounds(width, height)) {
                population.remove(ind);
                continue;
            }

            // Check contacts
            for (Individual other : population) {
                if (ind != other) {
                    ind.checkContact(other, dt);
                }
            }
        }
    }

    private void spawnIndividual() {
        // Spawn on boundary
        double x, y;
        if (random.nextBoolean()) {
            // Top or Bottom
            x = random.nextDouble() * width;
            y = random.nextBoolean() ? 0 : height;
        } else {
            // Left or Right
            x = random.nextBoolean() ? 0 : width;
            y = random.nextDouble() * height;
        }

        Individual newInd = new Individual(x, y);

        // 10% chance to be infected upon entry
        if (random.nextDouble() < 0.10) {
            if (random.nextBoolean()) {
                newInd.setState(new InfectedSymptomaticState());
            } else {
                newInd.setState(new InfectedAsymptomaticState());
            }
        }

        // Also maybe some are immune? Instructions say:
        // "Rozważyć dwa przypadki: początkowa populacja... nie posiadają odporności OR
        // część... posiada odporność"
        // We can make this configurable or random. Let's add a small chance for
        // immunity for variety.
        // Or maybe strictly follow "initial population... no immunity" for now.

        population.add(newInd);
    }

    public List<Individual> getPopulation() {
        return population;
    }

    public void save() {
        caretaker.save(this);
    }

    public void load() {
        caretaker.load(this);
    }

    public void setPopulation(List<Individual> population) {
        this.population = new CopyOnWriteArrayList<>(population);
    }
}
