package org.example.escenas;

import javafx.scene.layout.AnchorPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class AmmoController {

    private AnchorPane root;
    private ImageView player;
    private int maxBalas = 4;

    private int balasActuales = 0;
    private double radioSpawn = 60;

    public AmmoController(AnchorPane root, ImageView player) {
        this.root = root;
        this.player = player;
    }

    public void spawnBalas() {

        if (balasActuales >= maxBalas) return;

        double px = player.getLayoutX();
        double py = player.getLayoutY();

        double[][] posiciones = {
                {px + radioSpawn, py},
                {px - radioSpawn, py},
                {px, py - radioSpawn},
                {px, py + radioSpawn}
        };

        for (int i = balasActuales; i < maxBalas; i++) {

            ImageView bala = new ImageView(new Image(
                    getClass().getResource("/img/bullet.png").toExternalForm()
            ));

            bala.setFitWidth(20);
            bala.setFitHeight(20);

            bala.setLayoutX(posiciones[i][0]);
            bala.setLayoutY(posiciones[i][1]);

            bala.setId("bullet_pickup");

            root.getChildren().add(bala);

            SceneController.balasEnSuelo.add(bala);
        }

        balasActuales = maxBalas;
    }
}
