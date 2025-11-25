package org.example.escenas;

import javafx.animation.AnimationTimer;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.ImageCursor;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.ResourceBundle;

public class SceneController implements Initializable {

    @FXML
    private AnchorPane root;

    @FXML
    private ImageView jugador;

    @FXML
    private ImageView background;

    // HUD Labels
    @FXML private Label lifeLabel;
    @FXML private Label foodLabel;
    @FXML private Label ammoLabel;
    @FXML private Label medkitLabel;
    @FXML private Label specialAttackLabel;

    // Sprites jugador
    private Image idleImg, upImg, downImg, leftImg, rightImg;

    // Lista de enemigos activos
    public static final List<ImageView> enemigos = new ArrayList<>();

    // Lista de balas en el piso
    public static final List<ImageView> balasEnSuelo = new ArrayList<>();

    // Doble disparo
    public static boolean modoDosBalas = false;

    // Spawns enemigos
    private final double spawnMin = 350;
    private final double spawnMax = 400;

    private final double step = 10;

    // Control de balas recolectables
    private AmmoController ammo;

    // Supply Controller
    private SupplyController supplyController;

    // VIDA DEL JUGADOR
    private int vidaJugador = 3;

    // INVULNERABILIDAD
    private boolean invulnerable = false;

    // Contador de comida recolectada
    private int cantidadComida = 0;

    // Contador de botiquines recolectados
    private int cantidadBotiquines = 0;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Fondo responsive
        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());

        // Cursor personalizado
        Image mira = new Image(getClass().getResource("/img/cursor.png").toExternalForm());
        root.setCursor(new ImageCursor(mira));

        // Sprites
        cargarSpritesJugador();
        jugador.setImage(idleImg);

        // Movimiento
        root.setFocusTraversable(true);
        root.setOnKeyPressed(this::moverJugador);
        root.setOnKeyReleased(e -> jugador.setImage(idleImg));

        animacionIdleJugador();

        // Control de munición
        ammo = new AmmoController(root, jugador);
        ammo.spawnBalas();

        // Supply controller
        supplyController = new SupplyController(root, jugador);
        supplyController.spawnSupplies(); // ← 2 food y 2 med

        // Inicializar HUD
        updateLife();
        updateFood(cantidadComida);
        updateAmmo();
        updateMedkits(cantidadBotiquines);
        updateSpecialAttack(true);

        // CLICK DISPARO
        root.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {
            if (GunController.balas > 0) {
                GunController.disparar(e.getX(), e.getY());
                updateAmmo(); // actualiza HUD al disparar
            } else {
                System.out.println(" No tienes balas!");
            }
        });

        // TECLA V (ataque doble)
        root.setOnKeyPressed(e -> {
            moverJugador(e);

            if (e.getCode() == javafx.scene.input.KeyCode.V) {
                if (GunController.balas >= 2) {
                    GunController.balas -= 2;
                    System.out.println(" ATAQUE ESPECIAL (2 balas gastadas)");
                    updateAmmo();
                    updateSpecialAttack(false);
                } else {
                    System.out.println(" No tienes 2 balas");
                }
            }

            verificarColisionBalas();
            verificarColisionSupplies();
        });

        // SPAWN DE ENEMIGOS
        for (int i = 0; i < 4; i++) {
            spawnEnemigoAlrededorJugador();
        }

        // TIMER COLISIÓN ENEMIGOS
        AnimationTimer colisionTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                verificarColisionEnemigos();
            }
        };
        colisionTimer.start();
    }

    // ======================================================
    // MÉTODOS HUD
    // ======================================================
    private void updateLife() {
        lifeLabel.setText("❤Vidas: " + vidaJugador);
    }

    private void updateFood(int cantidad) {
        foodLabel.setText("Comida: " + cantidad);
    }

    private void updateAmmo() {
        ammoLabel.setText("Balas: " + GunController.balas);
    }

    private void updateMedkits(int cantidad) {
        medkitLabel.setText("Botiquines: " + cantidad);
    }

    private void updateSpecialAttack(boolean listo) {
        specialAttackLabel.setText("Escopeta duckfood: " + (listo ? "cargada" : "no cargada"));
    }

    // ======================================================
    // COLISIÓN CON SUPPLIES (FOOD Y MED)
    // ======================================================
    private void verificarColisionSupplies() {

        List<ImageView> borrar = new ArrayList<>();

        for (ImageView item : SupplyController.foodItems) {
            if (jugador.getBoundsInParent().intersects(item.getBoundsInParent())) {
                System.out.println(" Comida recogida");
                cantidadComida++;
                updateFood(cantidadComida);
                borrar.add(item);
            }
        }

        for (ImageView item : SupplyController.medItems) {
            if (jugador.getBoundsInParent().intersects(item.getBoundsInParent())) {
                vidaJugador++;
                cantidadBotiquines++;
                updateLife();
                updateMedkits(cantidadBotiquines);
                System.out.println(" ❤️ Vida recuperada! Vida actual: " + vidaJugador);
                borrar.add(item);
            }
        }

        for (ImageView i : borrar) {
            root.getChildren().remove(i);
            SupplyController.foodItems.remove(i);
            SupplyController.medItems.remove(i);
        }
    }


    // COLISIÓN CON BALAS (RECOGER)

    private void verificarColisionBalas() {

        List<ImageView> borrar = new ArrayList<>();

        for (ImageView bala : balasEnSuelo) {

            if (jugador.getBoundsInParent().intersects(bala.getBoundsInParent())) {

                GunController.balas++;
                updateAmmo();
                System.out.println(" Bala recogida! Munición: " + GunController.balas);

                borrar.add(bala);
            }
        }

        for (ImageView b : borrar) {
            root.getChildren().remove(b);
            balasEnSuelo.remove(b);
        }
    }


    // COLISIÓN CON ENEMIGOS

    private void verificarColisionEnemigos() {
        if (invulnerable) return;

        for (ImageView enemigo : enemigos) {
            if (jugador.getBoundsInParent().intersects(enemigo.getBoundsInParent())) {
                perderVida();
                break;
            }
        }
    }

    private void perderVida() {
        vidaJugador--;
        updateLife();
        System.out.println(" Vida restante: " + vidaJugador);

        if (vidaJugador <= 0) {
            mostrarGameOver();
            reiniciarJuego();
        } else {
            hacerInvulnerable();
        }
    }


    // INVULNERABILIDAD TEMPORAL

    private void hacerInvulnerable() {
        invulnerable = true;
        jugador.setOpacity(0.5);

        new Thread(() -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException ignored) {}

            Platform.runLater(() -> {
                invulnerable = false;
                jugador.setOpacity(1);
            });
        }).start();
    }


    // GAME OVER

    private void mostrarGameOver() {
        Label gameOver = new Label("GAME OVER");
        gameOver.setTextFill(Color.RED);
        gameOver.setFont(new Font("Arial", 60));
        gameOver.setLayoutX(root.getWidth()/2 - 180);
        gameOver.setLayoutY(root.getHeight()/2 - 50);
        root.getChildren().add(gameOver);
    }

    private void reiniciarJuego() {

        new Thread(() -> {
            try {
                Thread.sleep(2000);
            } catch (InterruptedException ignored) {}

            Platform.runLater(() -> {
                vidaJugador = 3;
                cantidadComida = 0;
                cantidadBotiquines = 0;
                updateLife();
                updateFood(cantidadComida);
                updateMedkits(cantidadBotiquines);
                updateAmmo();
                updateSpecialAttack(true);

                root.getChildren().clear();
                root.getChildren().addAll(background, jugador);

                enemigos.clear();
                balasEnSuelo.clear();
                SupplyController.foodItems.clear();
                SupplyController.medItems.clear();

                ammo.spawnBalas();
                supplyController.spawnSupplies();

                for (int i = 0; i < 4; i++) {
                    spawnEnemigoAlrededorJugador();
                }
            });
        }).start();
    }


    // SPAWN ENEMIGOS

    private void spawnEnemigoAlrededorJugador() {

        Random random = new Random();
        double px = jugador.getLayoutX();
        double py = jugador.getLayoutY();

        double angle = random.nextDouble() * 2 * Math.PI;
        double radius = spawnMin + random.nextDouble() * (spawnMax - spawnMin);

        double ex = px + Math.cos(angle) * radius;
        double ey = py + Math.sin(angle) * radius;

        ImageView enemigo = new ImageView(
                new Image(getClass().getResource("/img/Enemy.png").toExternalForm())
        );
        enemigo.setFitWidth(52);
        enemigo.setFitHeight(80);
        enemigo.setLayoutX(ex);
        enemigo.setLayoutY(ey);

        enemigo.setPickOnBounds(true);
        enemigo.setOnMouseClicked(ev -> GunController.golpearEnemigo(enemigo));

        root.getChildren().add(enemigo);
        enemigos.add(enemigo);

        new EnemyController(enemigo, jugador);
    }


    // SPRITES Y MOVIMIENTO

    private void cargarSpritesJugador() {
        idleImg  = new Image(getClass().getResource("/img/idle.png").toExternalForm());
        upImg    = new Image(getClass().getResource("/img/walk_up.png").toExternalForm());
        downImg  = new Image(getClass().getResource("/img/walk_down.png").toExternalForm());
        leftImg  = new Image(getClass().getResource("/img/walk_left.png").toExternalForm());
        rightImg = new Image(getClass().getResource("/img/walk_right.png").toExternalForm());
    }

    private void animarDireccion(String d) {
        switch (d) {
            case "UP" -> jugador.setImage(upImg);
            case "DOWN" -> jugador.setImage(downImg);
            case "LEFT" -> jugador.setImage(leftImg);
            case "RIGHT" -> jugador.setImage(rightImg);
        }
    }

    private void moverJugador(KeyEvent e) {

        double x = jugador.getLayoutX();
        double y = jugador.getLayoutY();

        double anchoJugador = jugador.getFitWidth();
        double altoJugador  = jugador.getFitHeight();

        double anchoRoot = root.getWidth();
        double altoRoot  = root.getHeight();

        switch (e.getCode()) {

            case UP -> {
                if (y - step >= 40) {
                    jugador.setLayoutY(y - step);
                    animarDireccion("UP");
                }
            }

            case DOWN -> {
                if (y + step + altoJugador <= altoRoot) {
                    jugador.setLayoutY(y + step);
                    animarDireccion("DOWN");
                }
            }

            case LEFT -> {
                if (x - step >= 0) {
                    jugador.setLayoutX(x - step);
                    animarDireccion("LEFT");
                }
            }

            case RIGHT -> {
                if (x + step + anchoJugador <= anchoRoot) {
                    jugador.setLayoutX(x + step);
                    animarDireccion("RIGHT");
                }
            }
        }
    }

    private void animacionIdleJugador() {
        TranslateTransition t = new TranslateTransition(Duration.millis(500), jugador);
        t.setByY(4);
        t.setAutoReverse(true);
        t.setCycleCount(TranslateTransition.INDEFINITE);
        t.play();
    }
}
