package com.productcalculation;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.io.IOException;

public class ProductController {
    private final ProductRepository repository = new ProductRepository();
    private final ObservableList<Product> products = FXCollections.observableArrayList();

    @FXML
    private TableView<Product> productTable;

    @FXML
    private TableColumn<Product, Long> idColumn;
    @FXML
    private TableColumn<Product, String> nameColumn;
    @FXML
    private TableColumn<Product, Double> materialsColumn;
    @FXML
    private TableColumn<Product, Double> extraMaterialsColumn;
    @FXML
    private TableColumn<Product, Double> wasteColumn;
    @FXML
    private TableColumn<Product, Double> salaryMainColumn;
    @FXML
    private TableColumn<Product, Double> salaryExtraColumn;
    @FXML
    private TableColumn<Product, Double> preparingCostColumn;
    @FXML
    private TableColumn<Product, Double> overheadColumn;
    @FXML
    private TableColumn<Product, Integer> quantityColumn;

    @FXML
    private TextField nameField;
    @FXML
    private TextField materialsField;
    @FXML
    private TextField extraMaterialsField;
    @FXML
    private TextField wasteField;
    @FXML
    private TextField salaryMainField;
    @FXML
    private TextField salaryExtraField;
    @FXML
    private TextField preparingCostField;
    @FXML
    private TextField overheadField;
    @FXML
    private TextField quantityField;


    @FXML
    public void initialize() {
        productTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        idColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getId()));

        nameColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));

        materialsColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getMaterials()));

        extraMaterialsColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getExtraMaterials()));

        wasteColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getWaste()));

        salaryMainColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getSalaryMain()));

        salaryExtraColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getSalaryExtra()));

        preparingCostColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getPreparingCost()));

        overheadColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getOverhead()));

        quantityColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getQuantity()));

        productTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                nameField.setText(newSelection.getName());
                materialsField.setText(String.valueOf(newSelection.getMaterials()));
                extraMaterialsField.setText(String.valueOf(newSelection.getExtraMaterials()));
                wasteField.setText(String.valueOf(newSelection.getWaste()));
                salaryMainField.setText(String.valueOf(newSelection.getSalaryMain()));
                salaryExtraField.setText(String.valueOf(newSelection.getSalaryExtra()));
                preparingCostField.setText(String.valueOf(newSelection.getPreparingCost()));
                overheadField.setText(String.valueOf(newSelection.getOverhead()));
                quantityField.setText(String.valueOf(newSelection.getQuantity()));
            }
        });
        productTable.setItems(products);
        refreshTable();
    }

    private void refreshTable() {
        products.setAll(repository.findAll());
    }

    @FXML
    private void createProduct() {

        Product product = Product.builder()
                .name(nameField.getText())
                .materials(Double.parseDouble(materialsField.getText()))
                .extraMaterials(Double.parseDouble(extraMaterialsField.getText()))
                .waste(Double.parseDouble(wasteField.getText()))
                .salaryMain(Double.parseDouble(salaryMainField.getText()))
                .salaryExtra(Double.parseDouble(salaryExtraField.getText()))
                .preparingCost(Double.parseDouble(preparingCostField.getText()))
                .overhead(Double.parseDouble(overheadField.getText()))
                .quantity(Integer.parseInt(quantityField.getText()))
                .build();

        repository.save(product);
        refreshTable();
        clearFields();
    }

    @FXML
    private void updateProduct() {

        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        selected.setName(nameField.getText());
        selected.setMaterials(Double.parseDouble(materialsField.getText()));
        selected.setExtraMaterials(Double.parseDouble(extraMaterialsField.getText()));
        selected.setWaste(Double.parseDouble(wasteField.getText()));
        selected.setSalaryMain(Double.parseDouble(salaryMainField.getText()));
        selected.setSalaryExtra(Double.parseDouble(salaryExtraField.getText()));
        selected.setPreparingCost(Double.parseDouble(preparingCostField.getText()));
        selected.setOverhead(Double.parseDouble(overheadField.getText()));
        selected.setQuantity(Integer.parseInt(quantityField.getText()));

        repository.update(selected);
        refreshTable();
    }

    @FXML
    private void deleteProduct() {

        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        repository.delete(selected.getId());
        refreshTable();
    }

    @FXML
    private void clearFields() {
        nameField.clear();
        materialsField.clear();
        extraMaterialsField.clear();
        wasteField.clear();
        salaryMainField.clear();
        salaryExtraField.clear();
        preparingCostField.clear();
        overheadField.clear();
        quantityField.clear();
    }

    @FXML
    public void calculate() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(ProductCalculation.class.getResource("planed-calculation.fxml"));
        Scene scene = productTable.getScene();
        scene.setRoot(fxmlLoader.load());
    }
}