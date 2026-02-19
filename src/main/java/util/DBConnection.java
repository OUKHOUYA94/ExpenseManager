
package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author Amine
 */
public class DBConnection {
      private static Connection con;
// Connect + create statement
public static void connect(){
    try{
        Class.forName("com.mysql.cj.jdbc.Driver");
        con = DriverManager.getConnection(
            "jdbc:mysql://localhost/expense_manager?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
            "root","");
        System.out.println("Connected to DB");
    }
    catch (ClassNotFoundException e) {
        System.out.println("MySQL Driver not found: " + e.getMessage());
    }
    catch (SQLException e) {
        System.out.println("DB Error: " + e.getMessage());
    }
}

public static Connection getConnection() {
    try {
        if (con == null || con.isClosed()) {
            connect();
        }
    } catch (SQLException e) {
        connect();
    }
    return con;
}

// Close resources
public static void close() {
    try {
        if (con != null) con.close();
            System.out.println("DB Closed");
        } catch (SQLException e) {
            System.out.println("Close Error: " + e.getMessage());
}
    }
 
}
