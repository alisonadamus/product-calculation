module com.productcalculation {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;
    requires com.zaxxer.hikari;
    requires java.sql;
    requires org.apache.poi.ooxml;


    opens com.productcalculation to javafx.fxml;
    exports com.productcalculation;
}