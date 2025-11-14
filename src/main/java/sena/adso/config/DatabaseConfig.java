package sena.adso.config;

import java.util.ResourceBundle;

public class DatabaseConfig {

    private static final ResourceBundle bundle = ResourceBundle.getBundle("database");

    public static String getUrl() {
        return bundle.getString("db.url");
    }

    public static String getUser() {
        return bundle.getString("db.user");
    }

    public static String getPassword() {
        return bundle.getString("db.password");
    }

    public static String getDriver() {
        return bundle.getString("db.driver");
    }
}
