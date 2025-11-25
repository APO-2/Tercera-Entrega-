package org.example.escenas;

import javafx.animation.AnimationTimer;
import javafx.scene.image.ImageView;

public class EnemyController {

    private final ImageView enemigo;
    private final ImageView jugador;

    // RANGO DE DETECCIÓN
    private static final double DETECCION = 100;

    public EnemyController(ImageView enemigo, ImageView jugador) {
        this.enemigo = enemigo;
        this.jugador = jugador;

        iniciarIA();
    }

    private void iniciarIA() {

        new AnimationTimer() {
            @Override
            public void handle(long now) {

                // centros del enemigo y jugador
                double ex = enemigo.getLayoutX() + enemigo.getFitWidth() / 2;
                double ey = enemigo.getLayoutY() + enemigo.getFitHeight() / 2;

                double px = jugador.getLayoutX() + jugador.getFitWidth() / 2;
                double py = jugador.getLayoutY() + jugador.getFitHeight() / 2;

                // distancia jugador-enemigo
                double dist = Math.sqrt(Math.pow(px - ex, 2) + Math.pow(py - ey, 2));

                // 👉 Si NO está dentro del rango → no persigue
                if (dist > DETECCION) return;

                // 👉 Si está cerca → perseguir
                double dx = px - ex;
                double dy = py - ey;

                double mag = Math.sqrt(dx * dx + dy * dy);
                dx /= mag;
                dy /= mag;

                enemigo.setLayoutX(enemigo.getLayoutX() + dx * 1.2);
                enemigo.setLayoutY(enemigo.getLayoutY() + dy * 1.2);
            }
        }.start();
    }
}
