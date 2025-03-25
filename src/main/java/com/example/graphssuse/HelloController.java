package com.example.graphssuse;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.function.Consumer;

public class HelloController {
    public AnchorPane apPane;

    public void onVertexClicked(MouseEvent mouseEvent) {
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

        List<StackPane> list;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("vertex.txt"))) {
            list = (ArrayList<StackPane>) ois.readObject();

        } catch (IOException | ClassNotFoundException e) {
            System.err.println(e.getClass());
        }




    }

    public void onSaveClicked(ActionEvent actionEvent) {
        // TODO save them stackpanes into serialized file

        List<String> list = new ArrayList<>();

        for (Node child : apPane.getChildren()){
            if (child instanceof StackPane s){
                /*
                double xPos = child.getLayoutX();
                double yPos = child.getLayoutY();
                Text t = (Text) ((StackPane) child).getChildren().get(1);

                list.add((StackPane) child);
                */
                for (Node c : s.getChildren()){
                    if (c instanceof Text){
                        list.add(((Text) c).getText());
                    }
                }

            }
        }


        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("vertex.txt"))) {
            oos.writeObject(list);
        } catch (IOException e) {
            System.err.println(e.getClass());
        }


    }
}