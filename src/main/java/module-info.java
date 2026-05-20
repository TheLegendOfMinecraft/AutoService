module com.autoservice {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.autoservice to javafx.fxml;
    opens com.autoservice.controller to javafx.fxml;
    opens com.autoservice.model to javafx.base;

    exports com.autoservice;
}
