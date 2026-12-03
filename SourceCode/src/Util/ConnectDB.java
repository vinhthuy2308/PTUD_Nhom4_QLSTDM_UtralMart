package Util;

import ConnectDB.Connect;
import java.sql.Connection;
import java.sql.SQLException;

/** Reuses the project's shared SQL Server connection configuration. */
public final class ConnectDB {
    private ConnectDB() { }
    public static Connection getConnection() throws SQLException {
        return Connect.getConnection();
    }
}
