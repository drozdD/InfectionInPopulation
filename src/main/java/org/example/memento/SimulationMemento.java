package org.example.memento;

import org.example.Individual;
import java.util.List;
import java.util.ArrayList;

public class SimulationMemento {
    private final List<Individual> populationSnapshot;

    public SimulationMemento(List<Individual> population) {
        this.populationSnapshot = new ArrayList<>();
        for (Individual ind : population) {
            this.populationSnapshot.add(ind.copy());
        }
    }

    public List<Individual> getState() {
        return populationSnapshot;
    }
}
