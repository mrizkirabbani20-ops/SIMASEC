package com.mycompany.simasec.Core;

import com.mycompany.simasec.Components.ConfirmDialog;
import com.mycompany.simasec.Components.TableCellHelper;
import com.mycompany.simasec.config.AppConfig;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.function.Consumer;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Pengelola navigasi terpusat SIMASEC.
 * Mengelola satu Stage utama, Scene stylesheet, serta transisi halaman di dalam AppShell.
 */
public final class NavigationManager {

    private static NavigationManager instance;

    private Stage primaryStage;
    private AppShellController shellController;

    private static final List<String> STYLESHEETS = List.of(
            "/com/mycompany/simasec/styles/theme.css",
            "/com/mycompany/simasec/styles/global.css",
            "/com/mycompany/simasec/styles/components.css",
            "/com/mycompany/simasec/styles/pages.css"
    );

    private NavigationManager() {
    }

    public static synchronized NavigationManager getInstance() {
        if (instance == null) {
            instance = new NavigationManager();
        }
        return instance;
    }

    public void init(Stage stage) {
        this.primaryStage = stage;
        this.primaryStage.setMinWidth(AppConfig.MIN_WIDTH);
        this.primaryStage.setMinHeight(AppConfig.MIN_HEIGHT);
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void showLogin() {
        SessionManager.getInstance().logout();
        this.shellController = null;
        try {
            FXMLLoader loader = createLoader("/com/mycompany/simasec/views/auth/Login.fxml");
            Parent root = loader.load();
            setSceneRoot(root, AppConfig.APP_NAME + " - Login");
        } catch (IOException e) {
            ConfirmDialog.error(primaryStage, "Gagal Memuat Login", "Tidak dapat memuat halaman login: " + e.getMessage());
        }
    }

    public void showMainShellAndDashboard() {
        try {
            FXMLLoader loader = createLoader("/com/mycompany/simasec/views/core/AppShell.fxml");
            Parent root = loader.load();
            this.shellController = loader.getController();
            setSceneRoot(root, AppConfig.APP_TITLE);
            navigate("dashboard", "/com/mycompany/simasec/views/dashboard/Dashboard.fxml", "Dashboard", "Ringkasan Operasional", null);
        } catch (IOException e) {
            ConfirmDialog.error(primaryStage, "Gagal Memuat Aplikasi", "Tidak dapat memuat layout utama: " + e.getMessage());
        }
    }

    public <T> void navigate(String navKey, String fxmlPath, String breadcrumbGroup, String breadcrumbPage, Consumer<T> controllerInit) {
        navigate(navKey, fxmlPath, breadcrumbGroup, null, breadcrumbPage, controllerInit);
    }

    public <T> void navigate(String navKey, String fxmlPath, String breadcrumbGroup, String breadcrumbModule, String breadcrumbPage, Consumer<T> controllerInit) {
        if (shellController == null) {
            showMainShellAndDashboard();
            return;
        }
        try {
            FXMLLoader loader = createLoader(fxmlPath);
            Node view = loader.load();
            T controller = loader.getController();
            if (controllerInit != null && controller != null) {
                controllerInit.accept(controller);
            }
            TableCellHelper.enhanceScrollSpeed(view);
            enforceResponsiveControls(view);
            shellController.setContent(view);
            shellController.setActiveNav(navKey);
            shellController.setBreadcrumb(breadcrumbGroup, breadcrumbModule, breadcrumbPage);
        } catch (Exception e) {
            e.printStackTrace();
            ConfirmDialog.error(primaryStage, "Gagal Membuka Halaman",
                    "Terjadi kesalahan saat memuat halaman:\n" + fxmlPath + "\n\n" + e.getMessage());
        }
    }

    private FXMLLoader createLoader(String path) throws IOException {
        URL url = NavigationManager.class.getResource(path);
        if (url == null) {
            throw new IOException("Resource FXML tidak ditemukan: " + path);
        }
        return new FXMLLoader(url);
    }

    private void setSceneRoot(Parent root, String title) {
        if (primaryStage.getScene() == null) {
            Scene scene = new Scene(root, AppConfig.DEFAULT_WIDTH, AppConfig.DEFAULT_HEIGHT);
            applyStylesheets(scene);
            primaryStage.setScene(scene);
        } else {
            primaryStage.getScene().setRoot(root);
            applyStylesheets(primaryStage.getScene());
        }
        primaryStage.setTitle(title);
        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }
    }

    private void enforceResponsiveControls(Node node) {
        if (node instanceof javafx.scene.control.Button) {
            javafx.scene.control.Button btn = (javafx.scene.control.Button) node;
            for (String cls : btn.getStyleClass()) {
                if ("btn-primary".equals(cls) || "btn-secondary".equals(cls)
                        || "btn-danger".equals(cls) || "btn-danger-outline".equals(cls)
                        || "btn-link".equals(cls)) {
                    btn.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
                    break;
                }
            }
        }
        if (node instanceof Parent) {
            for (Node child : ((Parent) node).getChildrenUnmodifiable()) {
                enforceResponsiveControls(child);
            }
        }
    }

    public void applyStylesheets(Scene scene) {
        scene.getStylesheets().clear();
        for (String css : STYLESHEETS) {
            URL url = NavigationManager.class.getResource(css);
            if (url != null) {
                scene.getStylesheets().add(url.toExternalForm());
            }
        }
    }
}
