import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class CustomerService {

    // =========================================================
    // LOGIN
    // =========================================================

    public Customer login(String username, String password) {

        String sql =
                "SELECT * FROM customers " +
                "WHERE username = ? AND password = ?";

        try (
                Connection connection = Database.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, username);
            statement.setString(2, password);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapCustomer(result);
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "Customer login error: " + e.getMessage()
            );
        }

        return null;
    }


    // =========================================================
    // SIGNUP
    // =========================================================

    public Customer signup(
            String fullName,
            String email,
            String phone,
            String gender,
            String dateOfBirth,
            String address,
            String username,
            String password) {

        if (isEmpty(fullName)
                || isEmpty(email)
                || isEmpty(username)
                || isEmpty(password)) {

            System.out.println(
                    "Required signup field is missing."
            );

            return null;
        }

        if (existsByEmail(email)) {

            System.out.println("Email already exists.");
            return null;
        }

        if (existsByUsername(username)) {

            System.out.println("Username already exists.");
            return null;
        }

        String accountNumber = generateAccountNumber();

        String sql =
                "INSERT INTO customers " +
                "(full_name, email, phone, gender, " +
                "date_of_birth, address, username, password, " +
                "account_number, balance, account_age_days) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (
                Connection connection = Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            statement.setString(1, fullName.trim());
            statement.setString(2, email.trim());
            statement.setString(3, phone);
            statement.setString(4, gender);
            statement.setString(5, dateOfBirth);
            statement.setString(6, address);
            statement.setString(7, username.trim());
            statement.setString(8, password);
            statement.setString(9, accountNumber);

            statement.setBigDecimal(
                    10,
                    BigDecimal.ZERO
            );

            statement.setInt(11, 0);

            int rows = statement.executeUpdate();

            if (rows == 0) {
                return null;
            }

            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {

                    int customerId = keys.getInt(1);

                    return getCustomerById(customerId);
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "Customer signup error: " + e.getMessage()
            );
        }

        return null;
    }


    // =========================================================
    // GET CUSTOMER BY ID
    // =========================================================

    public Customer getCustomerById(int customerId) {

        String sql =
                "SELECT * FROM customers WHERE id = ?";

        try (
                Connection connection = Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, customerId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapCustomer(result);
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "Get customer error: " + e.getMessage()
            );
        }

        return null;
    }


    // =========================================================
    // FIND CUSTOMER BY ID
    // =========================================================

    public Customer findById(int customerId) {

        return getCustomerById(customerId);
    }


    // =========================================================
    // GET CUSTOMER BY USERNAME
    // =========================================================

    public Customer getCustomerByUsername(String username) {

        String sql =
                "SELECT * FROM customers WHERE username = ?";

        try (
                Connection connection = Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapCustomer(result);
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "Get customer by username error: "
                            + e.getMessage()
            );
        }

        return null;
    }


    // =========================================================
    // UPDATE PROFILE
    // =========================================================

    public boolean updateProfile(
            int customerId,
            String fullName,
            String email,
            String phone) {

        String sql =
                "UPDATE customers " +
                "SET full_name = ?, email = ?, phone = ? " +
                "WHERE id = ?";

        try (
                Connection connection = Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, phone);
            statement.setInt(4, customerId);

            return statement.executeUpdate() > 0;

        } catch (Exception e) {

            System.out.println(
                    "Update profile error: " + e.getMessage()
            );

            return false;
        }
    }


    // =========================================================
    // CHANGE PASSWORD
    // =========================================================

    public boolean changePassword(
            int customerId,
            String oldPassword,
            String newPassword) {

        String checkSql =
                "SELECT id FROM customers " +
                "WHERE id = ? AND password = ?";

        try (
                Connection connection = Database.getConnection();

                PreparedStatement checkStatement =
                        connection.prepareStatement(checkSql)
        ) {

            checkStatement.setInt(1, customerId);
            checkStatement.setString(2, oldPassword);

            try (ResultSet result =
                         checkStatement.executeQuery()) {

                if (!result.next()) {
                    return false;
                }
            }

            String updateSql =
                    "UPDATE customers " +
                    "SET password = ? WHERE id = ?";

            try (
                    PreparedStatement updateStatement =
                            connection.prepareStatement(updateSql)
            ) {

                updateStatement.setString(1, newPassword);
                updateStatement.setInt(2, customerId);

                return updateStatement.executeUpdate() > 0;
            }

        } catch (Exception e) {

            System.out.println(
                    "Change password error: " + e.getMessage()
            );

            return false;
        }
    }


    // =========================================================
    // DEPOSIT
    // =========================================================

    public Customer deposit(
            int customerId,
            BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            return null;
        }

        Connection connection = null;

        try {

            connection = Database.getConnection();

            connection.setAutoCommit(false);

            String sql =
                    "UPDATE customers " +
                    "SET balance = balance + ? " +
                    "WHERE id = ?";

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setBigDecimal(1, amount);
                statement.setInt(2, customerId);

                int rows = statement.executeUpdate();

                if (rows == 0) {

                    connection.rollback();
                    return null;
                }
            }

            BigDecimal newBalance =
                    getBalance(connection, customerId);

            if (newBalance == null) {

                connection.rollback();
                return null;
            }

            insertTransaction(
                    connection,
                    customerId,
                    "DEPOSIT",
                    amount,
                    newBalance,
                    null,
                    "SUCCESS",
                    "Money deposited into account"
            );

            connection.commit();

            return getCustomerById(customerId);

        } catch (Exception e) {

            rollback(connection);

            System.out.println(
                    "Deposit error: " + e.getMessage()
            );

            return null;

        } finally {

            closeConnection(connection);
        }
    }


    // =========================================================
    // WITHDRAW
    // =========================================================

    public Customer withdraw(
            int customerId,
            BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            return null;
        }

        Connection connection = null;

        try {

            connection = Database.getConnection();

            connection.setAutoCommit(false);

            String sql =
                    "UPDATE customers " +
                    "SET balance = balance - ? " +
                    "WHERE id = ? AND balance >= ?";

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setBigDecimal(1, amount);
                statement.setInt(2, customerId);
                statement.setBigDecimal(3, amount);

                int rows = statement.executeUpdate();

                if (rows == 0) {

                    connection.rollback();
                    return null;
                }
            }

            BigDecimal newBalance =
                    getBalance(connection, customerId);

            if (newBalance == null) {

                connection.rollback();
                return null;
            }

            insertTransaction(
                    connection,
                    customerId,
                    "WITHDRAW",
                    amount,
                    newBalance,
                    null,
                    "SUCCESS",
                    "Money withdrawn from account"
            );

            connection.commit();

            return getCustomerById(customerId);

        } catch (Exception e) {

            rollback(connection);

            System.out.println(
                    "Withdraw error: " + e.getMessage()
            );

            return null;

        } finally {

            closeConnection(connection);
        }
    }


    // =========================================================
    // TRANSFER
    // =========================================================

    public Customer transfer(
            int customerId,
            String recipientAccountNumber,
            BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0
                || isEmpty(recipientAccountNumber)) {

            return null;
        }

        Connection connection = null;

        try {

            connection = Database.getConnection();

            connection.setAutoCommit(false);

            Integer recipientId = null;

            // Find recipient
            String recipientSql =
                    "SELECT id FROM customers " +
                    "WHERE account_number = ?";

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    recipientSql
                            )
            ) {

                statement.setString(
                        1,
                        recipientAccountNumber
                );

                try (ResultSet result =
                             statement.executeQuery()) {

                    if (!result.next()) {

                        connection.rollback();
                        return null;
                    }

                    recipientId =
                            result.getInt("id");
                }
            }

            // Same account
            if (recipientId == customerId) {

                connection.rollback();
                return null;
            }

            // Remove from sender
            String senderSql =
                    "UPDATE customers " +
                    "SET balance = balance - ? " +
                    "WHERE id = ? AND balance >= ?";

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    senderSql
                            )
            ) {

                statement.setBigDecimal(1, amount);
                statement.setInt(2, customerId);
                statement.setBigDecimal(3, amount);

                int rows = statement.executeUpdate();

                if (rows == 0) {

                    connection.rollback();
                    return null;
                }
            }

            // Add to receiver
            String receiverSql =
                    "UPDATE customers " +
                    "SET balance = balance + ? " +
                    "WHERE id = ?";

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    receiverSql
                            )
            ) {

                statement.setBigDecimal(1, amount);
                statement.setInt(2, recipientId);

                int rows = statement.executeUpdate();

                if (rows == 0) {

                    connection.rollback();
                    return null;
                }
            }

            // Get balances
            BigDecimal senderBalance =
                    getBalance(connection, customerId);

            BigDecimal receiverBalance =
                    getBalance(connection, recipientId);

            if (senderBalance == null
                    || receiverBalance == null) {

                connection.rollback();
                return null;
            }

            // Sender transaction
            insertTransaction(
                    connection,
                    customerId,
                    "TRANSFER",
                    amount,
                    senderBalance,
                    recipientId,
                    "SUCCESS",
                    "Money transferred to account "
                            + recipientAccountNumber
            );

            // Receiver transaction
            insertTransaction(
                    connection,
                    recipientId,
                    "TRANSFER",
                    amount,
                    receiverBalance,
                    customerId,
                    "SUCCESS",
                    "Money received from customer "
                            + customerId
            );

            connection.commit();

            return getCustomerById(customerId);

        } catch (Exception e) {

            rollback(connection);

            System.out.println(
                    "Transfer error: " + e.getMessage()
            );

            return null;

        } finally {

            closeConnection(connection);
        }
    }


    // =========================================================
    // GET TRANSACTIONS
    // =========================================================

    public List<Transaction> getTransactions(
            int customerId) {

        List<Transaction> transactions =
                new ArrayList<>();

        String sql =
                "SELECT id, customer_id, type, amount, " +
                "balance_after, recipient_id, status, " +
                "description, created_at " +
                "FROM transactions " +
                "WHERE customer_id = ? " +
                "ORDER BY created_at DESC, id DESC";

        try (
                Connection connection = Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, customerId);

            try (ResultSet result =
                         statement.executeQuery()) {

                while (result.next()) {

                    Transaction transaction =
                            new Transaction();

                    transaction.setId(
                            result.getInt("id")
                    );

                    transaction.setCustomerId(
                            result.getInt("customer_id")
                    );

                    transaction.setType(
                            result.getString("type")
                    );

                    transaction.setAmount(
                            result.getBigDecimal("amount")
                    );

                    transaction.setBalanceAfter(
                            result.getBigDecimal("balance_after")
                    );

                    int recipientId =
                            result.getInt("recipient_id");

                    if (result.wasNull()) {

                        transaction.setRecipientId(null);

                    } else {

                        transaction.setRecipientId(
                                recipientId
                        );
                    }

                    transaction.setStatus(
                            result.getString("status")
                    );

                    transaction.setDescription(
                            result.getString("description")
                    );

                    Timestamp createdAt =
                            result.getTimestamp("created_at");

                    transaction.setCreatedAt(createdAt);

                    transactions.add(transaction);
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "Transaction history error: "
                            + e.getMessage()
            );
        }

        return transactions;
    }


    // =========================================================
    // CUSTOMER COUNT
    // =========================================================

    public int getCustomerCount() {

        String sql =
                "SELECT COUNT(*) FROM customers";

        try (
                Connection connection = Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet result =
                        statement.executeQuery()
        ) {

            if (result.next()) {
                return result.getInt(1);
            }

        } catch (Exception e) {

            System.out.println(
                    "Customer count error: "
                            + e.getMessage()
            );
        }

        return 0;
    }


    // =========================================================
    // CHECK EMAIL
    // =========================================================

    private boolean existsByEmail(String email) {

        String sql =
                "SELECT id FROM customers WHERE email = ?";

        try (
                Connection connection = Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, email);

            try (ResultSet result =
                         statement.executeQuery()) {

                return result.next();
            }

        } catch (Exception e) {

            System.out.println(
                    "Email check error: " + e.getMessage()
            );

            return false;
        }
    }


    // =========================================================
    // CHECK USERNAME
    // =========================================================

    private boolean existsByUsername(String username) {

        String sql =
                "SELECT id FROM customers " +
                "WHERE username = ?";

        try (
                Connection connection = Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, username);

            try (ResultSet result =
                         statement.executeQuery()) {

                return result.next();
            }

        } catch (Exception e) {

            System.out.println(
                    "Username check error: "
                            + e.getMessage()
            );

            return false;
        }
    }


    // =========================================================
    // GENERATE ACCOUNT NUMBER
    // =========================================================

    private String generateAccountNumber() {

        long number =
                System.currentTimeMillis()
                        % 1000000000000L;

        return String.format(
                "%012d",
                number
        );
    }


    // =========================================================
    // EMPTY CHECK
    // =========================================================

    private boolean isEmpty(String value) {

        return value == null
                || value.trim().isEmpty();
    }


    // =========================================================
    // GET BALANCE
    // =========================================================

    private BigDecimal getBalance(
            Connection connection,
            int customerId)
            throws Exception {

        String sql =
                "SELECT balance FROM customers WHERE id = ?";

        try (
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, customerId);

            try (ResultSet result =
                         statement.executeQuery()) {

                if (result.next()) {

                    return result.getBigDecimal("balance");
                }
            }
        }

        return null;
    }


    // =========================================================
    // INSERT TRANSACTION
    // =========================================================

    private void insertTransaction(
            Connection connection,
            int customerId,
            String type,
            BigDecimal amount,
            BigDecimal balanceAfter,
            Integer recipientId,
            String status,
            String description)
            throws Exception {

        String sql =
                "INSERT INTO transactions " +
                "(customer_id, type, amount, balance_after, " +
                "recipient_id, status, description) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, customerId);

            statement.setString(2, type);

            statement.setBigDecimal(3, amount);

            statement.setBigDecimal(
                    4,
                    balanceAfter
            );

            if (recipientId == null) {

                statement.setNull(
                        5,
                        Types.INTEGER
                );

            } else {

                statement.setInt(
                        5,
                        recipientId
                );
            }

            statement.setString(6, status);

            statement.setString(
                    7,
                    description
            );

            statement.executeUpdate();
        }
    }


    // =========================================================
    // MAP DATABASE ROW TO CUSTOMER
    // =========================================================

    private Customer mapCustomer(
            ResultSet result)
            throws Exception {

        Customer customer =
                new Customer();

        customer.setId(
                result.getInt("id")
        );

        customer.setFullName(
                result.getString("full_name")
        );

        customer.setEmail(
                result.getString("email")
        );

        customer.setPhone(
                result.getString("phone")
        );

        customer.setGender(
                result.getString("gender")
        );

        customer.setDateOfBirth(
                result.getString("date_of_birth")
        );

        customer.setAddress(
                result.getString("address")
        );

        customer.setUsername(
                result.getString("username")
        );

        customer.setPassword(
                result.getString("password")
        );

        customer.setAccountNumber(
                result.getString("account_number")
        );

        customer.setBalance(
                result.getBigDecimal("balance")
        );

        customer.setAccountAgeDays(
                result.getInt("account_age_days")
        );

        customer.setCreatedAt(
                result.getTimestamp("created_at")
        );

        return customer;
    }


    // =========================================================
    // ROLLBACK
    // =========================================================

    private void rollback(
            Connection connection) {

        try {

            if (connection != null) {
                connection.rollback();
            }

        } catch (Exception ignored) {
        }
    }


    // =========================================================
    // CLOSE CONNECTION
    // =========================================================

    private void closeConnection(
            Connection connection) {

        try {

            if (connection != null) {
                connection.close();
            }

        } catch (Exception ignored) {
        }
    }
}