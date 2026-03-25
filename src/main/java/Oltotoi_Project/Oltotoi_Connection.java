package Oltotoi_Project;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Oltotoi_Connection {

    private static final String URL = "jdbc:postgresql://localhost:5050/Oltotoi_Booking_System";

    private static final String USER = "DB";
    private static final String PASSWORD = "DB";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

