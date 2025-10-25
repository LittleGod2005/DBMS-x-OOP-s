import java.sql.Connection;
import java.sql.DriverManager;

public class LMSConnection {
    public static Connection getConnection() throws Exception {
        // Load the Oracle driver
        Class.forName("oracle.jdbc.driver.OracleDriver");
        String url = "jdbc:oracle:thin:@localhost:1521:XE";
        String user = "DBMSxOOP";
        String pass = "8JUNE2005";
        return DriverManager.getConnection(url, user, pass);
    }
}
