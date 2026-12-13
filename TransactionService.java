import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class TransactionService {

    // =====================================================
    // ADD DEPOSIT TRANSACTION
    // =====================================================

    public boolean addDeposit(
            int customerId,
            BigDecimal amount,
            BigDecimal balanceAfter) {

        String sql =
                "INSERT INTO transactions " +
                "(customer_id, type, amount, balance_after, " +
                "recipient_id, status, description) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, customerId);
            statement.setString(2, "DEPOSIT");
            statement.setBigDecimal(3, amount);
            statement.setBigDecimal(4, balanceAfter);
            statement.setNull(5, java.sql.Types.INTEGER);
            statement.setString(6, "SUCCESS");
            statement.setString(
                    7,
                    "Money deposited into account"
            );

            return statement.executeUpdate() > 0;

        } catch (Exception e) {

            System.out.println(
                    "Deposit transaction error: "
                    + e.getMessage()
            );

            return false;
        }
    }


    // =====================================================
    // ADD WITHDRAW TRANSACTION
    // =====================================================

    public boolean addWithdraw(
            int customerId,
            BigDecimal amount,
            BigDecimal balanceAfter) {

        String sql =
                "INSERT INTO transactions " +
                "(customer_id, type, amount, balance_after, " +
                "recipient_id, status, description) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, customerId);
            statement.setString(2, "WITHDRAW");
            statement.setBigDecimal(3, amount);
            statement.setBigDecimal(4, balanceAfter);
            statement.setNull(5, java.sql.Types.INTEGER);
            statement.setString(6, "SUCCESS");
            statement.setString(
                    7,
                    "Money withdrawn from account"
            );

            return statement.executeUpdate() > 0;

        } catch (Exception e) {

            System.out.println(
                    "Withdraw transaction error: "
                    + e.getMessage()
            );

            return false;
        }
    }


    // =====================================================
    // ADD TRANSFER TRANSACTION
    // =====================================================

    public boolean addTransfer(
            int customerId,
            int recipientId,
            BigDecimal amount,
            BigDecimal balanceAfter,
            String description) {

        String sql =
                "INSERT INTO transactions " +
                "(customer_id, type, amount, balance_after, " +
                "recipient_id, status, description) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, customerId);
            statement.setString(2, "TRANSFER");
            statement.setBigDecimal(3, amount);
            statement.setBigDecimal(4, balanceAfter);
            statement.setInt(5, recipientId);
            statement.setString(6, "SUCCESS");

            if (description == null ||
                    description.trim().isEmpty()) {

                description =
                        "Money transferred to another account";
            }

            statement.setString(7, description);

            return statement.executeUpdate() > 0;

        } catch (Exception e) {

            System.out.println(
                    "Transfer transaction error: "
                    + e.getMessage()
            );

            return false;
        }
    }


    // =====================================================
    // GET TRANSACTIONS
    // =====================================================

    public List<Transaction> getTransactions(
            int customerId) {

        List<Transaction> list =
                new ArrayList<>();

        String sql =
                "SELECT * FROM transactions " +
                "WHERE customer_id = ? " +
                "ORDER BY created_at DESC";

        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, customerId);

            try (
                    ResultSet result =
                            statement.executeQuery()
            ) {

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
                            result.getBigDecimal(
                                    "balance_after"
                            )
                    );

                    int recipientId =
                            result.getInt(
                                    "recipient_id"
                            );

                    if (!result.wasNull()) {

                        transaction.setRecipientId(
                                recipientId
                        );
                    }

                    transaction.setStatus(
                            result.getString("status")
                    );

                    transaction.setDescription(
                            result.getString(
                                    "description"
                            )
                    );

                    transaction.setCreatedAt(
                            result.getTimestamp(
                                    "created_at"
                            )
                    );

                    list.add(transaction);
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "Get transactions error: "
                    + e.getMessage()
            );
        }

        return list;
    }


    // =====================================================
    // GET CUSTOMER TRANSACTION COUNT
    // =====================================================

    public int getTransactionCount(
            int customerId) {

        String sql =
                "SELECT COUNT(*) " +
                "FROM transactions " +
                "WHERE customer_id = ?";

        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, customerId);

            try (
                    ResultSet result =
                            statement.executeQuery()
            ) {

                if (result.next()) {
                    return result.getInt(1);
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "Transaction count error: "
                    + e.getMessage()
            );
        }

        return 0;
    }
}