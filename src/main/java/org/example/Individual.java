package org.example;

import org.example.states.HealthState;
import org.example.states.HealthyState;
import java.awt.Graphics;
import java.util.Random;
import java.util.Map;
import java.util.HashMap;

public class Individual {
    private Vector2D position;
    private Vector2D velocity;
    private HealthState state;
    private double timeInState;
    private static final Random random = new Random();

    private final Map<Individual, Double> contactTimes = new HashMap<>();
    private static final double CONTACT_DIST = 20.0;
    private static final double CONTACT_TIME = 3.0;

    public Individual(double x, double y) {
        this.position = new Vector2D(x, y);
        double angle = random.nextDouble() * 2 * Math.PI;
        double speed = random.nextDouble() * 2.5;
        this.velocity = new Vector2D(Math.cos(angle) * speed, Math.sin(angle) * speed);
        this.state = new HealthyState(); // Default state
        this.timeInState = 0;
    }

    public void update(double dt, double width, double height) {
        // Move
        double[] pos = position.getComponents();
        double[] vel = velocity.getComponents();
        double newX = pos[0] + vel[0] * dt;
        double newY = pos[1] + vel[1] * dt;

        // Boundary check
        boolean hitBoundary = false;
        if (newX < 0 || newX > width || newY < 0 || newY > height) {
            hitBoundary = true;
        }

        if (hitBoundary) {
            if (random.nextDouble() < 0.5) {
                // Turn back (bounce)
                if (newX < 0 || newX > width) {
                    this.velocity = new Vector2D(-vel[0], vel[1]);
                    newX = Math.max(0, Math.min(width, newX)); // Clamp
                }
                if (newY < 0 || newY > height) {
                    this.velocity = new Vector2D(vel[0], -vel[1]);
                    newY = Math.max(0, Math.min(height, newY)); // Clamp
                }
                this.position = new Vector2D(newX, newY);
            } else {
                // Leave area - handled by Simulation removing it?
                // Or we mark it as "removed"
                // For now let's just let it go out of bounds and Simulation will remove it
                this.position = new Vector2D(newX, newY);
            }
        } else {
            this.position = new Vector2D(newX, newY);
        }

        // Random velocity change (optional but realistic)
        if (random.nextDouble() < 0.05) { // 5% chance per update
            double angle = random.nextDouble() * 2 * Math.PI;
            double speed = random.nextDouble() * 25.0;
            this.velocity = new Vector2D(Math.cos(angle) * speed, Math.sin(angle) * speed);
        }

        this.timeInState += dt;
        this.state.update(this, dt);
    }

    public void checkContact(Individual other, double dt) {
        if (this == other)
            return;

        double dist = distance(this.position, other.position);
        if (dist <= CONTACT_DIST) {
            double time = contactTimes.getOrDefault(other, 0.0);
            time += dt;
            contactTimes.put(other, time);

            boolean relevant = isInfected(this) || isInfected(other);

            if (time >= CONTACT_TIME) {
                if (relevant) {
                    System.out.println(
                            "Contact duration met! " + time + "s. Dist: " + dist + ". Attempting infection...");
                }
                this.state.handleContact(this, other);
            } else if (time > 0.5 && time < 0.6) {
                if (relevant) {
                    System.out.println("Relevant contact accumulating: " + time + "s, Dist: " + dist);
                }
            }
        } else {
            if (contactTimes.containsKey(other)) {
                // System.out.println("Contact lost with " + other + ". Dist: " + dist);
            }
            contactTimes.remove(other);
        }
    }

    private boolean isInfected(Individual ind) {
        return ind.getState() instanceof org.example.states.InfectedSymptomaticState ||
                ind.getState() instanceof org.example.states.InfectedAsymptomaticState;
    }

    private double distance(Vector2D v1, Vector2D v2) {
        double[] c1 = v1.getComponents();
        double[] c2 = v2.getComponents();
        double dx = c1[0] - c2[0];
        double dy = c1[1] - c2[1];
        return Math.sqrt(dx * dx + dy * dy);
    }

    public void setState(HealthState state) {
        this.state = state;
        this.timeInState = 0;
    }

    public HealthState getState() {
        return state;
    }

    public Vector2D getPosition() {
        return position;
    }

    public void setVelocity(Vector2D velocity) {
        this.velocity = velocity;
    }

    public Vector2D getVelocity() {
        return velocity;
    }

    public double getTimeInState() {
        return timeInState;
    }

    public boolean isOutOfBounds(double width, double height) {
        double[] pos = position.getComponents();
        return pos[0] < 0 || pos[0] > width || pos[1] < 0 || pos[1] > height;
    }

    public Individual copy() {
        Individual copy = new Individual(this.position.getComponents()[0], this.position.getComponents()[1]);
        copy.setVelocity(new Vector2D(this.velocity.getComponents()[0], this.velocity.getComponents()[1]));

        // Copy state
        try {
            HealthState newState = this.state.getClass().getDeclaredConstructor().newInstance();
            copy.setState(newState);
            copy.timeInState = this.timeInState;
        } catch (Exception e) {
            e.printStackTrace();
            copy.setState(new HealthyState()); // Fallback
        }

        return copy;
    }
}
