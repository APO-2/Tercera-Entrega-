package org.example.escenas;

import javafx.scene.layout.AnchorPane;
import javafx.scene.image.ImageView;

import java.util.ArrayList;
import java.util.List;

public class GunController {

    public static int balas = 4;

    private static final List<ImageView> pendientesEliminar = new ArrayList<>();

    public static void disparar(double mouseX, double mouseY) {

        if (balas <= 0) {
            System.out.println("❌ Sin munición");
            return;
        }

        boolean doble = SceneController.modoDosBalas;

        if (doble && balas < 2) {
            System.out.println("❌ No tienes 2 balas");
            return;
        }

        if (doble) balas -= 2;
        else balas -= 1;

        for (ImageView enemigo : SceneController.enemigos) {
            if (clickSobreEnemigo(mouseX, mouseY, enemigo)) {
                pendientesEliminar.add(enemigo);
            }
        }

        for (ImageView enemigo : pendientesEliminar) {
            eliminarEnemigo(enemigo);
        }
        pendientesEliminar.clear();

        System.out.println("🔫 Balas restantes: " + balas);
    }

    public static void golpearEnemigo(ImageView enemigo) {

        if (balas <= 0) return;

        boolean doble = SceneController.modoDosBalas;

        if (doble && balas < 2) return;

        if (doble) balas -= 2;
        else balas--;

        eliminarEnemigo(enemigo);
    }

    private static boolean clickSobreEnemigo(double mouseX, double mouseY, ImageView enemigo) {
        return mouseX >= enemigo.getLayoutX() &&
                mouseX <= enemigo.getLayoutX() + enemigo.getFitWidth() &&
                mouseY >= enemigo.getLayoutY() &&
                mouseY <= enemigo.getLayoutY() + enemigo.getFitHeight();
    }

    private static void eliminarEnemigo(ImageView enemigo) {

        AnchorPane root = (AnchorPane) enemigo.getParent();

        root.getChildren().remove(enemigo);
        SceneController.enemigos.remove(enemigo);

        System.out.println("💀 Enemigo eliminado");
    }
}
