
package mx.itson.limonada.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DbConnection implements ConnectionProvider {

    private DbConnection() {}

    private static class Holder {
        private static final DbConnection INSTANCE = new DbConnection();
    }

    public static DbConnection getInstance() {
        return Holder.INSTANCE;
    }

    @Override
    public Connection open() throws SQLException {

        String url = "jdbc:mysql://localhost:3306/limonada"
                + "?useSSL=false"
                + "&serverTimezone=UTC"
                + "&allowPublicKeyRetrieval=true";

        String user = "root";
        String password = "admin";

        return DriverManager.getConnection(url, user, password);
    }
}
