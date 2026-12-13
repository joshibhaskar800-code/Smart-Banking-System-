
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminService {


    // =====================================================
    // ADMIN LOGIN
    // =====================================================

    public Admin login(
            String username,
            String password) {

        if (isEmpty(username) ||
            isEmpty(password)) {

            return null;
        }


        String sql =
                "SELECT * FROM admins " +
                "WHERE username = ? AND password = ?";


        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    username.trim()
            );

            statement.setString(
                    2,
                    password
            );


            ResultSet result =
                    statement.executeQuery();


            if (result.next()) {

                return adminFromResult(
                        result
                );
            }


        } catch (Exception e) {

            System.out.println(
                    "Admin login error: "
                    + e.getMessage()
            );
        }


        return null;
    }


    // =====================================================
    // GET ADMIN BY ID
    // =====================================================

    public Admin getAdminById(
            int adminId) {

        String sql =
                "SELECT * FROM admins " +
                "WHERE id = ?";


        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    adminId
            );


            ResultSet result =
                    statement.executeQuery();


            if (result.next()) {

                return adminFromResult(
                        result
                );
            }


        } catch (Exception e) {

            System.out.println(
                    "Get admin error: "
                    + e.getMessage()
            );
        }


        return null;
    }


    // =====================================================
    // GET ADMIN BY USERNAME
    // =====================================================

    public Admin getAdminByUsername(
            String username) {

        String sql =
                "SELECT * FROM admins " +
                "WHERE username = ?";


        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    username
            );


            ResultSet result =
                    statement.executeQuery();


            if (result.next()) {

                return adminFromResult(
                        result
                );
            }


        } catch (Exception e) {

            System.out.println(
                    "Get admin username error: "
                    + e.getMessage()
            );
        }


        return null;
    }


    // =====================================================
    // CHANGE ADMIN PASSWORD
    // =====================================================

    public boolean changePassword(
            int adminId,
            String oldPassword,
            String newPassword) {

        if (isEmpty(oldPassword) ||
            isEmpty(newPassword)) {

            return false;
        }


        String checkSql =
                "SELECT id FROM admins " +
                "WHERE id = ? AND password = ?";


        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                checkSql
                        )
        ) {

            statement.setInt(
                    1,
                    adminId
            );

            statement.setString(
                    2,
                    oldPassword
            );


            ResultSet result =
                    statement.executeQuery();


            if (!result.next()) {

                return false;
            }


        } catch (Exception e) {

            System.out.println(
                    "Admin password check error: "
                    + e.getMessage()
            );

            return false;
        }


        String updateSql =
                "UPDATE admins " +
                "SET password = ? " +
                "WHERE id = ?";


        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                updateSql
                        )
        ) {

            statement.setString(
                    1,
                    newPassword
            );

            statement.setInt(
                    2,
                    adminId
            );


            return statement.executeUpdate() > 0;


        } catch (Exception e) {

            System.out.println(
                    "Admin password update error: "
                    + e.getMessage()
            );

            return false;
        }
    }


    // =====================================================
    // RESULT SET -> ADMIN
    // =====================================================

    private Admin adminFromResult(
            ResultSet result)
            throws Exception {

        Admin admin =
                new Admin();


        admin.setId(
                result.getInt("id")
        );


        admin.setUsername(
                result.getString(
                        "username"
                )
        );


        admin.setPassword(
                result.getString(
                        "password"
                )
        );


        return admin;
    }


    // =====================================================
    // EMPTY CHECK
    // =====================================================

    private boolean isEmpty(
            String value) {

        return value == null ||
               value.trim().isEmpty();
    }
}

