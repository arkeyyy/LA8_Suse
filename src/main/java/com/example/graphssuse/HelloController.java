package com.example.graphssuse;

import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import java.io.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Consumer;

public class HelloController {
    public AnchorPane apPane;
    double offsetX, offsetY;
    boolean isDragging = false;

    public void onVertexClicked(MouseEvent mouseEvent) {
        if (isDragging){ isDragging = false; return; }


        TextInputDialog dialog = new TextInputDialog();
        dialog.showAndWait().ifPresent(new Consumer<String>() {
            @Override
            public void accept(String s) {
                StackPane sp = (StackPane) mouseEvent.getSource();
                Text t = (Text) sp.getChildren().get(1);
                t.setText(s);
            }
        });
    }

    public void initialize(){
        // TODO load all the vertices into apPane
        /*
        List<StackPane> list;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("vertex.txt"))) {
            list = (ArrayList<StackPane>) ois.readObject();

        } catch (IOException | ClassNotFoundException e) {
            System.err.println(e.getClass());
        }
        */
        apPane.getChildren().clear();
        ArrayList<Vertex> vertices = new ArrayList<>();

        try(ObjectInputStream objectInputStream = new ObjectInputStream(new FileInputStream("vertex.txt"))){
            vertices.addAll((Collection<? extends Vertex>) objectInputStream.readObject());
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }

        for(Vertex v : vertices){
            StackPane sp = new StackPane();
            sp.setOnMouseClicked(this::onVertexClicked);
            sp.setLayoutX(v.xPos);
            sp.setLayoutY(v.yPos);
            Circle c = new Circle();
            c.setRadius(42);
            c.setFill(Color.web("#ffaf3f"));
            sp.getChildren().add(c);
            Text text = new Text();
            text.setText(v.elem);
            text.setFont(Font.font(32));
            c.setStroke(Color.BLACK);
            c.setStrokeWidth(1);
            sp.getChildren().add(text);

            sp.setOnMousePressed(this::onDragStart);
            sp.setOnMouseDragged(this::onDragNodes);

            apPane.getChildren().add(sp);
        }
    }

    public void onSaveClicked(ActionEvent actionEvent) {
        // TODO save them stackpanes into serialized file
        ArrayList<Vertex> list = new ArrayList<>();

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("vertex.txt"))) {
            for (Node child : apPane.getChildren()){
                if (child instanceof StackPane){
                /*
                double xPos = child.getLayoutX();
                double yPos = child.getLayoutY();
                Text t = (Text) ((StackPane) child).getChildren().get(1);

                list.add((StackPane) child);
                */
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
        StackPane sp = new StackPane();
        sp.setOnMouseClicked(this::onVertexClicked);
        sp.setLayoutX((int)((Math.random() * 400)));
        sp.setLayoutY((int)((Math.random() * 450)));
        Circle circle = new Circle();
        circle.setRadius(42);
        circle.setStroke(Color.BLACK);
        circle.setStrokeWidth(1);
        circle.setFill(Color.web("#ffaf3f"));
        sp.getChildren().add(circle);
        Text text = new Text();
        text.setText("?");
        text.setFont(Font.font(32));
        sp.getChildren().add(text);
        sp.setOnMousePressed(this::onDragStart);
        sp.setOnMouseDragged(this::onDragNodes);
        apPane.getChildren().add(sp);
    }

    public void onDragStart(MouseEvent mouseEvent) {
        isDragging = false;
        StackPane sp = (StackPane) mouseEvent.getSource();
        offsetX = mouseEvent.getSceneX() - sp.getLayoutX();
        offsetY = mouseEvent.getSceneY() - sp.getLayoutY();
    }

    public void onDragNodes(MouseEvent mouseEvent) {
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