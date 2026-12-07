package com.example.graphssuse;

import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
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

    @FXML private AnchorPane apPane;
    @FXML private Label ballCount;
    @FXML private Button undoDeleteButton;

    private record DeletedBall(StackPane ball, int index) {}

    private final Deque<DeletedBall> deletedBalls = new ArrayDeque<>();
    private double offsetX, offsetY;
    private boolean isDragging;

    public void onVertexClicked(MouseEvent mouseEvent) {
        if (mouseEvent.getButton() != MouseButton.PRIMARY || isDragging) {
            return;
        }
        StackPane ball = (StackPane) mouseEvent.getSource();
        Text label = (Text) ball.getChildren().get(1);
        new TextInputDialog().showAndWait().ifPresent(label::setText);
    }

    public void initialize() {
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

    public void onSaveClicked(ActionEvent actionEvent) {
        ArrayList<Vertex> list = new ArrayList<>();

        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(SAVE_FILE))) {
            for (Node child : apPane.getChildren()){
                if (child instanceof StackPane){
                    Text t = (Text) ((StackPane) child).getChildren().get(1);
                    list.add(new Vertex(child.getLayoutX(), child.getLayoutY(), t.getText()));
                }
            }
            oos.writeObject(list);
        } catch (IOException e) {
            System.err.println(e.getClass());
        }
    }

    public void onAddClicked(ActionEvent actionEvent) {
        addBall(new Vertex((int) (Math.random() * 400), (int) (Math.random() * 450), "?"));
    }

    private void addBall(Vertex vertex) {
        Circle circle = new Circle(42, Color.web("#ffaf3f"));
        circle.setStroke(Color.BLACK);
        Text label = new Text(vertex.elem);
        label.setFont(Font.font(32));
        StackPane ball = new StackPane(circle, label);
        ball.setLayoutX(vertex.xPos);
        ball.setLayoutY(vertex.yPos);
        ball.setOnMouseClicked(this::onVertexClicked);
        ball.setOnMousePressed(this::onDragStart);
        ball.setOnMouseDragged(this::onDragNodes);

        MenuItem delete = new MenuItem("Delete");
        delete.setOnAction(event -> deleteBall(ball));
        ContextMenu menu = new ContextMenu(delete);
        ball.setOnContextMenuRequested(event -> {
            menu.show(ball, event.getScreenX(), event.getScreenY());
            event.consume();
        });
        apPane.getChildren().add(ball);
    }

    private void deleteBall(StackPane ball) {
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
        offsetX = mouseEvent.getSceneX() - sp.getLayoutX();
        offsetY = mouseEvent.getSceneY() - sp.getLayoutY();
    }

    public void onDragNodes(MouseEvent mouseEvent) {
        if (!mouseEvent.isPrimaryButtonDown()) {
            return;
        }
        isDragging = true;
        StackPane sp = (StackPane) mouseEvent.getSource();
        double newX = mouseEvent.getSceneX() - offsetX;
        double newY = mouseEvent.getSceneY() - offsetY;

        if (newX >= 0 && newX <= apPane.getWidth() - sp.getWidth()) {
            sp.setLayoutX(newX);
        }
        if (newY >= 0 && newY <= apPane.getHeight() - sp.getHeight()) {
            sp.setLayoutY(newY);
        }
    }
}
