module com.mycompany.simasec {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.base;
    requires java.prefs;
    requires java.desktop;
    requires jasperreports;

    exports com.mycompany.simasec.Core;
    exports com.mycompany.simasec.Model;
    exports com.mycompany.simasec.Components;
    exports com.mycompany.simasec.config;
    exports com.mycompany.simasec.Koneksi;
    exports com.mycompany.simasec.Repository;
    exports com.mycompany.simasec.Service;
    exports com.mycompany.simasec.Utils;

    opens com.mycompany.simasec.Core to javafx.fxml, javafx.base;
    opens com.mycompany.simasec.Components to javafx.fxml, javafx.base;
    opens com.mycompany.simasec.Model to javafx.base;
    opens com.mycompany.simasec.MasterData to javafx.fxml, javafx.base;
    opens com.mycompany.simasec.Operasional to javafx.fxml, javafx.base;
    opens com.mycompany.simasec.Dokumen to javafx.fxml, javafx.base;
    opens com.mycompany.simasec.Laporan to javafx.fxml, javafx.base;
}
