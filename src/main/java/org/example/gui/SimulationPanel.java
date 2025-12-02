package org.example.gui;

import org.example.Individual;
import org.example.Simulation;
import org.example.states.HealthyState;
import org.example.states.ImmuneState;
import org.example.states.InfectedSymptomaticState;
import org.example.states.InfectedAsymptomaticState;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

public class SimulationPanel extends JPanel {
   private final Simulation simulation;
   private static final int INDIVIDUAL_SIZE = 10; // Diameter

   public SimulationPanel(Simulation simulation) {
      this.simulation = simulation;
      this.setBackground(Color.WHITE);
   }

   @Override
   protected void paintComponent(Graphics g) {
      super.paintComponent(g);
      Graphics2D g2d = (Graphics2D) g;
      g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

      List<Individual> population = simulation.getPopulation();
      for (Individual ind : population) {
         drawIndividual(g2d, ind);
      }

      // Draw stats
      g2d.setColor(Color.BLACK);
      g2d.drawString("Population: " + population.size(), 10, 20);
   }

   private void drawIndividual(Graphics2D g, Individual ind) {
      double[] pos = ind.getPosition().getComponents();
      int x = (int) pos[0];
      int y = (int) pos[1];

      Color color = Color.GRAY;
      String stateName = ind.getState().getName();

      if (ind.getState() instanceof HealthyState) {
         color = Color.GREEN;
      } else if (ind.getState() instanceof InfectedSymptomaticState) {
         color = Color.RED;
      } else if (ind.getState() instanceof InfectedAsymptomaticState) {
         color = Color.ORANGE;
      } else if (ind.getState() instanceof ImmuneState) {
         color = Color.BLUE;
      }

      g.setColor(color);
      g.fillOval(x - INDIVIDUAL_SIZE / 2, y - INDIVIDUAL_SIZE / 2, INDIVIDUAL_SIZE, INDIVIDUAL_SIZE);

      // Optional: Draw direction?
      // g.setColor(Color.BLACK);
      // double[] vel = ind.getVelocity().getComponents();
      // g.drawLine(x, y, x + (int)(vel[0]*2), y + (int)(vel[1]*2));
   }
}
