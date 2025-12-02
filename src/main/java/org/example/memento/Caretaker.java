package org.example.memento;

import org.example.Simulation;
import java.util.Stack;

public class Caretaker {
   private final Stack<SimulationMemento> history = new Stack<>();

   public void save(Simulation simulation) {
      history.push(new SimulationMemento(simulation.getPopulation()));
      System.out.println("Simulation state saved.");
   }

   public void load(Simulation simulation) {
      if (!history.isEmpty()) {
         SimulationMemento memento = history.pop();
         simulation.setPopulation(memento.getState());
         System.out.println("Simulation state loaded.");
      } else {
         System.out.println("No saved states.");
      }
   }
}
