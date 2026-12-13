
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class WorkerService {

    // =====================================================
    // WORKER LOGIN
    // =====================================================

    public Worker login(
            String username,
            String password) {

        if (isEmpty(username) ||
            isEmpty(password)) {

            return null;
        }

        String sql =
                "SELECT * FROM workers " +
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

                return workerFromResult(result);
            }

        } catch (Exception e) {

            System.out.println(
                    "Worker login error: "
                    + e.getMessage()
            );
        }

        return null;
    }


    // =====================================================
    // WORKER SIGNUP
    // =====================================================

    public Worker signup(
            String fullName,
            String employeeId,
            String email,
            String phone,
            String department,
            String username,
            String password) {

        if (isEmpty(fullName) ||
            isEmpty(employeeId) ||
            isEmpty(email) ||
            isEmpty(username) ||
            isEmpty(password)) {

            return null;
        }


        // Check employee ID

        if (existsByEmployeeId(employeeId)) {

            System.out.println(
                    "Employee ID already exists."
            );

            return null;
        }


        // Check email

        if (existsByEmail(email)) {

            System.out.println(
                    "Email already exists."
            );

            return null;
        }


        // Check username

        if (existsByUsername(username)) {

            System.out.println(
                    "Username already exists."
            );

            return null;
        }


        String sql =
                "INSERT INTO workers " +
                "(full_name, employee_id, email, phone, " +
                "department, username, password) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";


        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            statement.setString(
                    1,
                    fullName.trim()
            );

            statement.setString(
                    2,
                    employeeId.trim()
            );

            statement.setString(
                    3,
                    email.trim()
            );

            statement.setString(
                    4,
                    phone
            );

            statement.setString(
                    5,
                    department
            );

            statement.setString(
                    6,
                    username.trim()
            );

            statement.setString(
                    7,
                    password
            );


            int rows =
                    statement.executeUpdate();


            if (rows > 0) {

                ResultSet keys =
                        statement.getGeneratedKeys();

                if (keys.next()) {

                    int workerId =
                            keys.getInt(1);

                    return getWorkerById(
                            workerId
                    );
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "Worker signup error: "
                    + e.getMessage()
            );
        }

        return null;
    }


    // =====================================================
    // GET WORKER BY ID
    // =====================================================

    public Worker getWorkerById(
            int workerId) {

        String sql =
                "SELECT * FROM workers " +
                "WHERE id = ?";


        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    workerId
            );

            ResultSet result =
                    statement.executeQuery();


            if (result.next()) {

                return workerFromResult(
                        result
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "Get worker error: "
                    + e.getMessage()
            );
        }

        return null;
    }


    // =====================================================
    // GET WORKER BY USERNAME
    // =====================================================

    public Worker getWorkerByUsername(
            String username) {

        String sql =
                "SELECT * FROM workers " +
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

                return workerFromResult(
                        result
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "Get worker username error: "
                    + e.getMessage()
            );
        }

        return null;
    }


    // =====================================================
    // UPDATE WORKER PROFILE
    // =====================================================

    public boolean updateProfile(
            int workerId,
            String fullName,
            String email,
            String phone,
            String department) {

        if (isEmpty(fullName) ||
            isEmpty(email)) {

            return false;
        }


        String sql =
                "UPDATE workers " +
                "SET full_name = ?, " +
                "email = ?, " +
                "phone = ?, " +
                "department = ? " +
                "WHERE id = ?";


        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    fullName.trim()
            );

            statement.setString(
                    2,
                    email.trim()
            );

            statement.setString(
                    3,
                    phone
            );

            statement.setString(
                    4,
                    department
            );

            statement.setInt(
                    5,
                    workerId
            );


            return statement.executeUpdate() > 0;


        } catch (Exception e) {

            System.out.println(
                    "Worker update error: "
                    + e.getMessage()
            );

            return false;
        }
    }


    // =====================================================
    // CHANGE PASSWORD
    // =====================================================

    public boolean changePassword(
            int workerId,
            String oldPassword,
            String newPassword) {

        if (isEmpty(oldPassword) ||
            isEmpty(newPassword)) {

            return false;
        }


        String checkSql =
                "SELECT id FROM workers " +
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
                    workerId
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
                    "Worker password check error: "
                    + e.getMessage()
            );

            return false;
        }


        String updateSql =
                "UPDATE workers " +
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
                    workerId
            );


            return statement.executeUpdate() > 0;


        } catch (Exception e) {

            System.out.println(
                    "Worker password update error: "
                    + e.getMessage()
            );

            return false;
        }
    }


    // =====================================================
    // CHECK EMPLOYEE ID
    // =====================================================

    private boolean existsByEmployeeId(
            String employeeId) {

        String sql =
                "SELECT id FROM workers " +
                "WHERE employee_id = ?";


        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    employeeId.trim()
            );


            ResultSet result =
                    statement.executeQuery();


            return result.next();


        } catch (Exception e) {

            System.out.println(
                    "Employee ID check error: "
                    + e.getMessage()
            );

            return false;
        }
    }


    // =====================================================
    // CHECK EMAIL
    // =====================================================

    private boolean existsByEmail(
            String email) {

        String sql =
                "SELECT id FROM workers " +
                "WHERE email = ?";


        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    email.trim()
            );


            ResultSet result =
                    statement.executeQuery();


            return result.next();


        } catch (Exception e) {

            System.out.println(
                    "Worker email check error: "
                    + e.getMessage()
            );

            return false;
        }
    }


    // =====================================================
    // CHECK USERNAME
    // =====================================================

    private boolean existsByUsername(
            String username) {

        String sql =
                "SELECT id FROM workers " +
                "WHERE username = ?";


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


            ResultSet result =
                    statement.executeQuery();


            return result.next();


        } catch (Exception e) {

            System.out.println(
                    "Worker username check error: "
                    + e.getMessage()
            );

            return false;
        }
    }


    // =====================================================
    // RESULT SET -> WORKER
    // =====================================================

    private Worker workerFromResult(
            ResultSet result)
            throws Exception {

        Worker worker =
                new Worker();


        worker.setId(
                result.getInt("id")
        );


        worker.setFullName(
                result.getString(
                        "full_name"
                )
        );


        worker.setEmployeeId(
                result.getString(
                        "employee_id"
                )
        );


        worker.setEmail(
                result.getString(
                        "email"
                )
        );


        worker.setPhone(
                result.getString(
                        "phone"
                )
        );


        worker.setDepartment(
                result.getString(
                        "department"
                )
        );


        worker.setUsername(
                result.getString(
                        "username"
                )
        );


        worker.setPassword(
                result.getString(
                        "password"
                )
        );


        worker.setCreatedAt(
                result.getTimestamp(
                        "created_at"
                )
        );


        return worker;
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

