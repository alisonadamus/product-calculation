package com.productcalculation;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class PlannedCalculationController {

    @FXML
    private TableView<ExpenseRow> calculationTable;

    private final ProductRepository repository = new ProductRepository();

    @FXML
    public void initialize() {
        TableColumn<ExpenseRow, String> itemColumn = new TableColumn<>("Статті витрат");
        itemColumn.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
        calculationTable.getColumns().add(itemColumn);

        ObservableList<ExpenseRow> rows = FXCollections.observableArrayList(
                new ExpenseRow("Сировина та основні матеріали"),
                new ExpenseRow("Допоміжні матеріали"),
                new ExpenseRow("Зворотні відходи (-)"),
                new ExpenseRow("Основна з/п виробничих робітників"),
                new ExpenseRow("Додаткова з/п виробничих робітників"),
                new ExpenseRow("Нараховано ЄСВ"),
                new ExpenseRow("Витрати на підготовку та освоєння виробництва"),
                new ExpenseRow("Загальновиробничі витрати"),
                new ExpenseRow("Адміністративні витрати"),
                new ExpenseRow("Виробнича собівартість")
        );

        calculationTable.setItems(rows);

        List<Product> products = repository.findAll();


        for (Product product : products) {
            TableColumn<ExpenseRow, Double> unitCol = new TableColumn<>(product.getName() + " (на одиницю)");
            TableColumn<ExpenseRow, Double> totalCol = new TableColumn<>(product.getName() + " (на випуск)");

            unitCol.setCellValueFactory(cellData -> {
                ExpenseRow row = cellData.getValue();
                double value;
                if ("Виробнича собівартість".equals(row.getName())) {
                    value = calculateTotalCostUnit(cellData.getValue(), product);
                } else {
                    value = calculateUnitCost(row, product);
                }
                return new SimpleDoubleProperty(value).asObject();
            });


            totalCol.setCellValueFactory(cellData -> {
                ExpenseRow row = cellData.getValue();
                double value;
                if ("Виробнича собівартість".equals(row.getName())) {
                    value = calculateTotalCostUnit(cellData.getValue(), product) * product.getQuantity();
                } else {
                    value = calculateUnitCost(row, product) * product.getQuantity();
                }
                return new SimpleDoubleProperty(value).asObject();
            });

            calculationTable.getColumns().addAll(unitCol, totalCol);
        }
    }

    private double calculateUnitCost(ExpenseRow row, Product product) {
        switch (row.getName()) {
            case "Сировина та основні матеріали":
                return product.getMaterials();
            case "Допоміжні матеріали":
                return product.getExtraMaterials();
            case "Зворотні відходи (-)":
                return product.getWaste();
            case "Основна з/п виробничих робітників":
                return product.getSalaryMain();
            case "Додаткова з/п виробничих робітників":
                return product.getSalaryExtra();
            case "Нараховано ЄСВ":
                return (product.getSalaryMain() + product.getSalaryExtra()) * 0.22;
            case "Витрати на підготовку та освоєння виробництва":
                return product.getSalaryMain() * 2.0;
            case "Загальновиробничі витрати":
                return product.getOverhead();
            case "Адміністративні витрати":
                return product.getSalaryMain() * 1.2;
            default:
                return 0;
        }
    }

    private double calculateTotalCostUnit(ExpenseRow row, Product product) {
        return product.getSalaryMain()
                + product.getSalaryExtra()
                + (product.getSalaryMain() + product.getSalaryExtra()) * 0.22
                + product.getSalaryMain() * 2.0
                + product.getOverhead()
                + product.getSalaryMain() * 1.2;
    }

    @FXML
    public void back() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(ProductCalculation.class.getResource("product-view.fxml"));
        Scene scene = calculationTable.getScene();
        scene.setRoot(fxmlLoader.load());
    }

    @FXML
    public void saveAtExcel() {
        exportTableToExcel(calculationTable);
    }

    public static class ExpenseRow {
        private final SimpleStringProperty name;

        public ExpenseRow(String name) {
            this.name = new SimpleStringProperty(name);
        }

        public String getName() {
            return name.get();
        }

        public SimpleStringProperty nameProperty() {
            return name;
        }
    }


    public void exportTableToExcel(TableView<ExpenseRow> table) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Планова калькуляція");

        Row headerRow = sheet.createRow(0);

        for (int colIndex = 0; colIndex < table.getColumns().size(); colIndex++) {
            TableColumn<?, ?> col = table.getColumns().get(colIndex);
            Cell cell = headerRow.createCell(colIndex);
            cell.setCellValue(col.getText());
        }

        for (int rowIndex = 0; rowIndex < table.getItems().size(); rowIndex++) {
            Row excelRow = sheet.createRow(rowIndex + 1);
            ExpenseRow rowData = table.getItems().get(rowIndex);

            for (int colIndex = 0; colIndex < table.getColumns().size(); colIndex++) {
                TableColumn<ExpenseRow, ?> col = (TableColumn<ExpenseRow, ?>) table.getColumns().get(colIndex);
                Object cellValue;

                if (colIndex == 0) {
                    cellValue = rowData.getName();
                } else {
                    cellValue = col.getCellData(rowData);
                }

                Cell cell = excelRow.createCell(colIndex);
                if (cellValue instanceof Number) {
                    cell.setCellValue(((Number) cellValue).doubleValue());
                } else if (cellValue != null) {
                    cell.setCellValue(cellValue.toString());
                }
            }
        }

        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Зберегти Excel файл");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel Files", "*.xlsx"));
            File file = fileChooser.showSaveDialog(table.getScene().getWindow());
            if (file != null) {
                FileOutputStream out = new FileOutputStream(file);
                workbook.write(out);
                out.close();
                workbook.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
