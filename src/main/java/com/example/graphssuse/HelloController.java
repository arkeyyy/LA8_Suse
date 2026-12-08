package com.example.graphssuse;

import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputDialog;
import javafx.scene.effect.BlendMode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeType;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;

public class HelloController {
    private static final Path SAVE_FILE = Path.of("vertex.txt");
    private static final String THEME = HelloController.class.getResource("blueprint.css").toExternalForm();
    private static final int BALL_SIZE = 84;
    private static final int GRID_STEP = 24;
    private static final Color MINOR_LINE = Color.web("#14283B");
    private static final Color MAJOR_LINE = Color.web("#1D384D");
    private static final RadialGradient CURSOR_LIGHT = new RadialGradient(
            0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#A0DFFF", 0.32)),
            new Stop(0.45, Color.web("#68B9E8", 0.19)),
            new Stop(1, Color.web("#68B9E8", 0)));

    @FXML private Pane workspace;
    @FXML private AnchorPane apPane;
    @FXML private ScrollPane boardScroll;
    @FXML private StackPane boardSurface;
    @FXML private Canvas grid;
    @FXML private Label emptyMessage;
    @FXML private Label ballCount;
    @FXML private Button undoDeleteButton;

    private static final class Ball extends StackPane {
        final Label label;

        Ball(Vertex vertex) {
            Circle disc = new Circle(BALL_SIZE / 2.0);
            disc.setStrokeType(StrokeType.INSIDE);
            disc.getStyleClass().add("ball-disc");
            label = new Label(vertex.elem);
            label.setMinWidth(0);
            label.setMaxWidth(BALL_SIZE - 16);
            label.setAlignment(Pos.CENTER);
            label.getStyleClass().add("ball-label");
            getChildren().addAll(disc, label);
            getStyleClass().add("blueprint-ball");
            setMinSize(BALL_SIZE, BALL_SIZE);
            setPrefSize(BALL_SIZE, BALL_SIZE);
            setMaxSize(BALL_SIZE, BALL_SIZE);
            setPickOnBounds(false);
            relocate(vertex.xPos, vertex.yPos);
        }
    }

    private record DeletedBall(Ball ball, int index) {}

    private final Deque<DeletedBall> deletedBalls = new ArrayDeque<>();
    private double offsetX, offsetY;
    private boolean isDragging;

    public void onVertexClicked(MouseEvent mouseEvent) {
        if (mouseEvent.getButton() != MouseButton.PRIMARY || isDragging) {
            return;
        }
        Ball ball = (Ball) mouseEvent.getSource();
        TextInputDialog dialog = new TextInputDialog(ball.label.getText());
        dialog.initOwner(ball.getScene().getWindow());
        dialog.setTitle("Rename ball");
        dialog.setHeaderText(null);
        dialog.setGraphic(null);
        dialog.setContentText("Ball label");
        dialog.getDialogPane().getStyleClass().add("rename-dialog");
        dialog.getDialogPane().getStylesheets().add(THEME);
        installCursorGlow(dialog.getDialogPane());
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.OK)).setText("Rename");
        dialog.setOnShown(event -> {
            dialog.getEditor().requestFocus();
            dialog.getEditor().selectAll();
        });
        dialog.showAndWait().ifPresent(ball.label::setText);
    }

    public void initialize() {
        installCursorGlow(workspace);
        grid.widthProperty().bind(boardSurface.widthProperty());
        grid.heightProperty().bind(boardSurface.heightProperty());
        grid.widthProperty().addListener(observable -> drawGrid());
        grid.heightProperty().addListener(observable -> drawGrid());
        emptyMessage.visibleProperty().bind(Bindings.isEmpty(apPane.getChildren()));
        ballCount.textProperty().bind(Bindings.createStringBinding(() -> {
            int count = apPane.getChildren().size();
            return count + (count == 1 ? " ball" : " balls");
        }, apPane.getChildren()));
        undoDeleteButton.setDisable(true);

        try (ObjectInputStream objectInputStream = new ObjectInputStream(Files.newInputStream(SAVE_FILE))) {
            for (Object item : (Collection<?>) objectInputStream.readObject()) {
                addBall((Vertex) item);
            }
        } catch (NoSuchFileException e) {
            // The first save creates the file.
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private static void installCursorGlow(Pane surface) {
        Circle glow = new Circle(105, CURSOR_LIGHT);
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(surface.widthProperty());
        clip.heightProperty().bind(surface.heightProperty());

        Group overlay = new Group(glow);
        overlay.setClip(clip);
        overlay.setManaged(false);
        overlay.setMouseTransparent(true);
        overlay.setVisible(false);
        overlay.setBlendMode(BlendMode.SCREEN);
        surface.getChildren().add(overlay);

        EventHandler<MouseEvent> follow = event -> {
            Point2D point = surface.sceneToLocal(event.getSceneX(), event.getSceneY());
            glow.setTranslateX(point.getX());
            glow.setTranslateY(point.getY());
            overlay.setVisible(clip.contains(point));
        };
        surface.addEventHandler(MouseEvent.MOUSE_ENTERED, follow);
        surface.addEventFilter(MouseEvent.MOUSE_MOVED, follow);
        surface.addEventFilter(MouseEvent.MOUSE_DRAGGED, follow);
        surface.addEventHandler(MouseEvent.MOUSE_EXITED, event -> overlay.setVisible(false));
    }

    private void drawGrid() {
        GraphicsContext pen = grid.getGraphicsContext2D();
        double width = grid.getWidth();
        double height = grid.getHeight();
        pen.clearRect(0, 0, width, height);
        for (int x = 0; x < width; x += GRID_STEP) {
            pen.setStroke(x % (5 * GRID_STEP) == 0 ? MAJOR_LINE : MINOR_LINE);
            pen.strokeLine(x + 0.5, 0, x + 0.5, height);
        }
        for (int y = 0; y < height; y += GRID_STEP) {
            pen.setStroke(y % (5 * GRID_STEP) == 0 ? MAJOR_LINE : MINOR_LINE);
            pen.strokeLine(0, y + 0.5, width, y + 0.5);
        }
    }

    public void onSaveClicked(ActionEvent actionEvent) {
        ArrayList<Vertex> list = new ArrayList<>();

        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(SAVE_FILE))) {
            for (Node child : apPane.getChildren()) {
                Ball ball = (Ball) child;
                list.add(new Vertex(ball.getLayoutX(), ball.getLayoutY(), ball.label.getText()));
            }
            oos.writeObject(list);
        } catch (IOException e) {
            System.err.println(e.getClass());
        }
    }

    public void onAddClicked(ActionEvent actionEvent) {
        Bounds viewport = boardScroll.getViewportBounds();
        double left = boardScroll.getHvalue() * Math.max(0, apPane.getWidth() - viewport.getWidth());
        double top = boardScroll.getVvalue() * Math.max(0, apPane.getHeight() - viewport.getHeight());
        double x = left + Math.random() * Math.max(0, viewport.getWidth() - BALL_SIZE);
        double y = top + Math.random() * Math.max(0, viewport.getHeight() - BALL_SIZE);
        addBall(new Vertex(Math.floor(x), Math.floor(y), "?"));
    }

    private void addBall(Vertex vertex) {
        Ball ball = new Ball(vertex);
        ball.setOnMouseClicked(this::onVertexClicked);
        ball.setOnMousePressed(this::onDragStart);
        ball.setOnMouseDragged(this::onDragNodes);

        MenuItem delete = new MenuItem("Delete");
        delete.setOnAction(event -> deleteBall(ball));
        ContextMenu menu = new ContextMenu(delete);
        menu.getStyleClass().add("ball-menu");
        menu.getScene().getStylesheets().add(THEME);
        if (menu.getScene().getRoot() instanceof Pane popup) {
            installCursorGlow(popup);
        }
        ball.setOnContextMenuRequested(event -> {
            menu.show(ball, event.getScreenX(), event.getScreenY());
            event.consume();
        });
        apPane.getChildren().add(ball);
    }

    private void deleteBall(Ball ball) {
        int index = apPane.getChildren().indexOf(ball);
        apPane.getChildren().remove(index);
        deletedBalls.push(new DeletedBall(ball, index));
        undoDeleteButton.setDisable(false);
    }

    @FXML
    private void onUndoDeleteClicked() {
        DeletedBall deleted = deletedBalls.pop();
        apPane.getChildren().add(deleted.index(), deleted.ball());
        undoDeleteButton.setDisable(deletedBalls.isEmpty());
    }

    public void onDragStart(MouseEvent mouseEvent) {
        if (mouseEvent.getButton() != MouseButton.PRIMARY) {
            return;
        }
        isDragging = false;
        StackPane sp = (StackPane) mouseEvent.getSource();
        Point2D position = apPane.sceneToLocal(mouseEvent.getSceneX(), mouseEvent.getSceneY());
        offsetX = position.getX() - sp.getLayoutX();
        offsetY = position.getY() - sp.getLayoutY();
    }

    public void onDragNodes(MouseEvent mouseEvent) {
        if (!mouseEvent.isPrimaryButtonDown()) {
            return;
        }
        isDragging = true;
        StackPane sp = (StackPane) mouseEvent.getSource();
        Point2D position = apPane.sceneToLocal(mouseEvent.getSceneX(), mouseEvent.getSceneY());
        double newX = position.getX() - offsetX;
        double newY = position.getY() - offsetY;

        if (newX >= 0 && newX <= apPane.getWidth() - sp.getWidth()) {
            sp.setLayoutX(newX);
        }
        if (newY >= 0 && newY <= apPane.getHeight() - sp.getHeight()) {
            sp.setLayoutY(newY);
        }
    }
}
