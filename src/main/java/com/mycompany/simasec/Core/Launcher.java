package com.mycompany.simasec.Core;

/**
 * Wrapper entry point non-Application agar JavaFX dapat dijalankan
 * dari shaded/fat JAR maupun launcher jpackage tanpa error module path.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        App.main(args);
    }
}
