package org.example.gui;

import org.example.Simulation;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainWindow extends JFrame {
   private final Simulation simulation;
   private final SimulationPanel simulationPanel;
   private final Timer timer;
   private boolean isRunning = false;

   public MainWindow() {
      super("Infection Simulation");
      this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      this.setSize(420, 500);
      this.setLayout(new BorderLayout());

      // Simulation setup
      // Width and height should match panel size roughly, but panel size might
      // change.
      // For simplicity, we fix simulation area to 800x500 (leaving space for buttons)
      this.simulation = new Simulation(400, 400);
      this.simulationPanel = new SimulationPanel(simulation);
      this.add(simulationPanel, BorderLayout.CENTER);

      // Controls
      JPanel controlPanel = new JPanel();
      JButton startStopButton = new JButton("Start");
      JButton saveButton = new JButton("Save");
      JButton loadButton = new JButton("Load");

      startStopButton.addActionListener(e -> {
         if (isRunning) {
            stopSimulation();
            startStopButton.setText("Start");
         } else {
            startSimulation();
            startStopButton.setText("Stop");
         }
      });

      saveButton.addActionListener(e -> {
         simulation.save();
         simulationPanel.repaint(); // Just in case
         // Maybe show dialog?
      });

      loadButton.addActionListener(e -> {
         simulation.load();
         simulationPanel.repaint();
      });

      controlPanel.add(startStopButton);
      controlPanel.add(saveButton);
      controlPanel.add(loadButton);
      this.add(controlPanel, BorderLayout.SOUTH);

      // Timer for 25 steps per second -> 40ms per step
      // Instructions: "Każda sekunda symulacji winna składać się z 25 kroków."
      // So dt = 1.0 / 25.0 = 0.04 seconds.
      this.timer = new Timer(40, new ActionListener() {
         @Override
         public void actionPerformed(ActionEvent e) {
            simulation.step(0.04); // dt in seconds
            simulationPanel.repaint();
         }
      });
   }

   private void startSimulation() {
      isRunning = true;
      timer.start();
   }

   private void stopSimulation() {
      isRunning = false;
      timer.stop();
   }

   public static void main(String[] args) {
      SwingUtilities.invokeLater(() -> {
         MainWindow window = new MainWindow();
         window.setVisible(true);
      });
   }
}
