package com.mycompany.asteroids.entity;

import com.mycompany.asteroids.Game;
import com.mycompany.asteroids.WorldPanel;
import com.mycompany.asteroids.util.Vector2;

import java.awt.Graphics2D;
import java.util.Random;

public class Orbitron extends Asteroid {

    private Vector2 orbitCenter;   // Punto alrededor del que gira
    private double angle;          // Ángulo actual
    private double orbitRadius;    // Distancia del centro
    private double angleSpeed;     // Velocidad angular
    private Vector2 centerVelocity; // Movimiento lento del centro

    private int vitality = 3;      // Vitalidad (3 disparos antes de morir)
    private int positionChangeTimer = 300; // Cambia cada 5 segundos (300 frames)

    public Orbitron(Random r) {
        super(r);  // Pedir al constructor de Asteroid que inicialice base

        // --- REASIGNAMOS valores porque este NO debe funcionar como asteroide ---
        this.radius = 10;  // Pequeño círculo
        this.rotationSpeed = 0; // No rotará el sprite
        this.size = AsteroidSize.Small; // Solo para cumplir estructura

        // --- Centro inicial RANDOM ---
        orbitCenter = new Vector2(
            r.nextInt(WorldPanel.WORLD_SIZE),
            r.nextInt(WorldPanel.WORLD_SIZE)
        );

        // --- Movimiento MUY lento del centro ---
        centerVelocity = new Vector2(r.nextDouble() * Math.PI * 2)
                .scale(0.2); // Muy despacio

        // --- Radio de órbita ---
        orbitRadius = 40 + r.nextInt(40); // Entre 40 y 80 px

        // --- Ángulo inicial ---
        angle = r.nextDouble() * Math.PI * 2;

        // --- Velocidad angular ---
        angleSpeed = 0.05 + r.nextDouble() * 0.05; // Entre 0.05 y 0.1

        // --- Inicializamos la posición real (sobre la órbita) ---
        this.position = calcularPosicion();
    }

    private Vector2 calcularPosicion() {
        return new Vector2(
            orbitCenter.x + Math.cos(angle) * orbitRadius,
            orbitCenter.y + Math.sin(angle) * orbitRadius
        );
    }

    @Override
    public void update(Game game) {
        // Mover el centro lentamente
        orbitCenter.add(centerVelocity);

        // Avanzar el ángulo
        angle += angleSpeed;

        // Cambiar de posición cada 5 segundos (300 frames)
        positionChangeTimer--;
        if (positionChangeTimer <= 0) {
            // Recalcular posición y resetear el temporizador
            orbitCenter = new Vector2(
                game.getRandom().nextInt(WorldPanel.WORLD_SIZE),
                game.getRandom().nextInt(WorldPanel.WORLD_SIZE)
            );
            positionChangeTimer = 300; // Reset al tiempo de 5 segundos
        }

        // Calcular nueva posición del dron
        this.position = calcularPosicion();

        // Wrap de pantalla (como los otros)
        if(position.x < 0) position.x += WorldPanel.WORLD_SIZE;
        if(position.y < 0) position.y += WorldPanel.WORLD_SIZE;
        position.x %= WorldPanel.WORLD_SIZE;
        position.y %= WorldPanel.WORLD_SIZE;
    }

    @Override
    public void draw(Graphics2D g, Game game) {
        // Círculo exterior
        g.drawOval(-10, -10, 20, 20);

        // Núcleo interior (punto)
        g.drawOval(-3, -3, 6, 6);
    }

        @Override
    public void handleCollision(Game game, Entity other) {

        // **Ignorar completamente las colisiones con asteroides**
        if (other instanceof Asteroid) {
            return;
        }

        // Daño al jugador (debe destruir al jugador al colisionar)
        if (other instanceof Player) {
            game.killPlayer();
            this.flagForRemoval();
            return;
        }

        // Recibe daño por balas del jugador
        if (other instanceof Bullet) {
            vitality--;
            if (vitality <= 0) {
                this.flagForRemoval();
                game.addScore(getKillScore());
            }
            return;
        }

        // Ignora colisiones con su propio tipo de enemigo (Orbitron)
        if (other instanceof Orbitron) {
            return;
        }
    }
}
