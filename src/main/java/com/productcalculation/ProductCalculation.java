package com.productcalculation;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ProductCalculation extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        //DatabaseInitializer.getInstance().init();
        FXMLLoader fxmlLoader = new FXMLLoader(ProductCalculation.class.getResource("product-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 800);
        stage.setTitle("Product Calculation");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}