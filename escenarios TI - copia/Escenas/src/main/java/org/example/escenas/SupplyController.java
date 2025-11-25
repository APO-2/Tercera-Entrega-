package org.example.escenas;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SupplyController {

    private final AnchorPane root;
    private final ImageView jugador;
    private final Random random = new Random();

    public static final List<ImageView> foodItems = new ArrayList<>();
    public static final List<ImageView> medItems = new ArrayList<>();

    private final double spawnMin = 200;
    private final double spawnMax = 350;

    public SupplyController(AnchorPane root, ImageView jugador) {
        this.root = root;
        this.jugador = jugador;
    }


    // MÉTODO PRINCIPAL PARA GENERAR SUPPLIES

    public void spawnSupplies() {
        // 2 FOOD
        for (int i = 0; i < 2; i++) {
            spawnItem("food");
        }

        // 2 MED
        for (int i = 0; i < 2; i++) {
            spawnItem("med");
        }
    }


    // GENERAR UN OBJETO FOOD o MED ALREDEDOR DEL JUGADOR

    private void spawnItem(String type) {

        double px = jugador.getLayoutX();
        double py = jugador.getLayoutY();

        double angle = random.nextDouble() * 2 * Math.PI;
        double radius = spawnMin + random.nextDouble() * (spawnMax - spawnMin);

        double x = px + Math.cos(angle) * radius;
        double y = py + Math.sin(angle) * radius;

        ImageView item = new ImageView();

        if (type.equals("food")) {
            item.setImage(new Image(getClass().getResource("/img/food.png").toExternalForm()));
            foodItems.add(item);
        } else {
            item.setImage(new Image(getClass().getResource("/img/med.png").toExternalForm()));
            medItems.add(item);
        }

        item.setFitWidth(40);
        item.setFitHeight(40);
        item.setLayoutX(x);
        item.setLayoutY(y);

        root.getChildren().add(item);
    }
}
