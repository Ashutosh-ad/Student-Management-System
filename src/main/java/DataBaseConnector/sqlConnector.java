package DataBaseConnector;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.TimeZone;

public class sqlConnector implements Connector {

    private static final String DB_URL =
        "jdbc:mysql://localhost:3306/studentmanagmentsystemuniversity?serverTimezone="
        + TimeZone.getDefault().getID();

    private static final String USER = "sms_app";

    @Override
    public Connection connection() {

        String password = System.getenv("SMS_DB_PASSWORD");

        if (password == null || password.isEmpty()) {
            throw new IllegalStateException(
                "SMS_DB_PASSWORD environment variable is missing."
            );
        }

        try {
            return DriverManager.getConnection(
                DB_URL, USER, password
            );
        } catch (SQLException e) {
            throw new IllegalStateException(
                "Unable to connect to the database.", e
            );
        }
    }
}
