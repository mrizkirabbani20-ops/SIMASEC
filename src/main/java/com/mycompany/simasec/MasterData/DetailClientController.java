package com.mycompany.simasec.MasterData;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.IconHelper;
import com.mycompany.simasec.Components.StatusBadge;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.Core.NavigationManager;
import com.mycompany.simasec.Model.Permission;
import com.mycompany.simasec.Service.AuthorizationService;
import com.mycompany.simasec.Model.ClientModel;
import com.mycompany.simasec.Repository.MasterDataRepository;
import com.mycompany.simasec.Utils.AsyncUtil;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.StackPane;

public class DetailClientController {

    @FXML private Button btnKembali, btnEdit;
    @FXML private StackPane icoClientBox, badgeHost, icoKpiLokasi, icoKpiSecurity, icoKpiKontrak;
    @FXML private Label lblNama, lblKode, lblPicHeader, lblJmlLokasi, lblJmlSecurity, lblJmlKontrak;
    @FXML private Label lblNamaPerusahaan, lblPic, lblTelepon, lblEmail, lblAlamat;
    @FXML private TableView<String[]> tblTerkait;
    @FXML private TableColumn<String[], String> colLok, colKontrak, colPersonel;

    private final MasterDataRepository repo = new MasterDataRepository();
    private ClientModel current;

    @FXML
    private void initialize() {
        btnKembali.setGraphic(IconHelper.icon(IconHelper.ARROW_BACK, 15, "#325F9E"));
        btnEdit.setGraphic(IconHelper.icon(IconHelper.EDIT, 15, "#FFFFFF"));
        boolean canEdit = AuthorizationService.hasPermission(Permission.CLIENT_UPDATE);
        btnEdit.setVisible(canEdit);
        btnEdit.setManaged(canEdit);
        icoClientBox.getChildren().setAll(IconHelper.icon(IconHelper.APARTMENT, 26, "#FFFFFF"));
        icoKpiLokasi.getChildren().setAll(IconHelper.icon(IconHelper.LOCATION, 18, "#410000"));
        icoKpiSecurity.getChildren().setAll(IconHelper.icon(IconHelper.GROUP, 18, "#00210F"));
        icoKpiKontrak.getChildren().setAll(IconHelper.icon(IconHelper.DESCRIPTION, 18, "#001B3D"));

        colLok.setCellValueFactory(c -> new SimpleStringProperty(c.getValue()[0]));
        colKontrak.setCellValueFactory(c -> new SimpleStringProperty(c.getValue()[1]));
        colKontrak.setCellFactory(TableCellHelper.monoCell());
        colPersonel.setCellValueFactory(c -> new SimpleStringProperty(c.getValue()[2]));
        colPersonel.setCellFactory(TableCellHelper.monoCell());
        tblTerkait.setPlaceholder(new Label("Belum ada lokasi atau kontrak terkait."));
        TableCellHelper.forwardScrollToParent(tblTerkait);
    }

    public void isiDetail(ClientModel m) {
        this.current = m;
        lblNama.setText(m.getNamaClient());
        lblKode.setText("Kode Client: " + m.getKodeClient());
        badgeHost.getChildren().setAll(StatusBadge.create(m.getStatus()));
        lblPicHeader.setText(m.getNamaPic() != null ? m.getNamaPic() : "-");

        lblJmlLokasi.setText(String.valueOf(m.getJumlahLokasi()));
        lblJmlSecurity.setText(String.valueOf(m.getJumlahSecurity()));

        lblNamaPerusahaan.setText(m.getNamaClient());
        lblPic.setText(m.getNamaPic() != null ? m.getNamaPic() : "-");
        lblTelepon.setText(m.getNoTelepon() != null ? m.getNoTelepon() : "-");
        lblEmail.setText(m.getEmail() != null && !m.getEmail().isBlank() ? m.getEmail() : "-");
        lblAlamat.setText(m.getAlamat() != null && !m.getAlamat().isBlank() ? m.getAlamat() : "-");

        AsyncUtil.runAsync(() -> repo.findClientDetailExtras(m.getKodeClient()), res -> {
            int kontrakAktif = (Integer) res[0];
            @SuppressWarnings("unchecked")
            List<String[]> rows = (List<String[]>) res[1];
            lblJmlKontrak.setText(String.valueOf(kontrakAktif));
            tblTerkait.setItems(FXCollections.observableArrayList(rows));
        }, err -> {
        });
    }

    @FXML
    private void handleKembali() {
        NavigationManager.getInstance().navigate("client",
                "/com/mycompany/simasec/views/masterdata/DataClient.fxml",
                "Master Data", "Data Client", null);
    }

    @FXML
    private void handleEdit() {
        if (current == null) return;
        NavigationManager.getInstance().<TambahClientController>navigate("client",
                "/com/mycompany/simasec/views/masterdata/TambahClient.fxml",
                "Master Data", "Data Client", "Edit Client", c -> c.isiUntukEdit(current));
    }

    @FXML
    private void handleHapus() {
        if (current == null) return;
        if (!ConfirmDialog.confirm(lblNama.getScene().getWindow(), "Hapus Client",
                "Yakin ingin menghapus client " + current.getNamaClient() + "?")) return;
        AsyncUtil.runBg(() -> {
            try { repo.deleteClient(current.getKodeClient()); } catch (Exception e) { throw new RuntimeException(e); }
        }, this::handleKembali, err -> ConfirmDialog.error(lblNama.getScene().getWindow(),
                "Gagal Menghapus", "Client tidak dapat dihapus karena masih digunakan."));
    }
}
