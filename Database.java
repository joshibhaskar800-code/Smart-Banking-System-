import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Database {

    private static final String URL =
            "jdbc:mysql://localhost:3306/smartbank"
            + "?useSSL=false"
            + "&serverTimezone=UTC"
            + "&allowPublicKeyRetrieval=true";

    private static final String USER = "root";
    private static final String PASSWORD = "root";


    // =====================================================
    // GET CONNECTION
    // =====================================================

    public static Connection getConnection()
            throws SQLException {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

        } catch (ClassNotFoundException e) {

            throw new SQLException(
                    "MySQL JDBC Driver not found.",
                    e
            );
        }

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }


    // =====================================================
    // TEST CONNECTION
    // =====================================================

    public static boolean testConnection() {

        try (Connection connection = getConnection()) {

            System.out.println(
                    "Database connected successfully!"
            );

            System.out.println(
                    "Database: "
                    + connection.getCatalog()
            );

            return true;

        } catch (Exception e) {

            System.out.println(
                    "Database connection failed!"
            );

            e.printStackTrace();

            return false;
        }
    }


    // =====================================================
    // TEST CUSTOMER TABLE
    // =====================================================

    public static void testCustomerTable() {

        String sql =
                "SELECT COUNT(*) FROM customers";

        try (
                Connection connection =
                        getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet result =
                        statement.executeQuery()
        ) {

            System.out.println(
                    "Java connected database: "
                    + connection.getCatalog()
            );

            if (result.next()) {

                System.out.println(
                        "JAVA CUSTOMER COUNT = "
                        + result.getInt(1)
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "Customer table test failed:"
            );

            e.printStackTrace();
        }
    }


    // =====================================================
    // MAIN
    // =====================================================

    public static void main(String[] args) {

        System.out.println(
                "======================================"
        );

        System.out.println(
                "       SMARTBANK DATABASE TEST"
        );

        System.out.println(
                "======================================"
        );

        testConnection();

        testCustomerTable();

        System.out.println(
                "======================================"
        );
    }
}