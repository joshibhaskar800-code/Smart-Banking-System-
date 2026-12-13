import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

public class SmartBankServer {

    private static final int PORT = 8080;

    private static final CustomerService customerService =
            new CustomerService();

    private static final WorkerService workerService =
            new WorkerService();

    private static final AdminService adminService =
            new AdminService();


    // =====================================================
    // MAIN
    // =====================================================

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(PORT),
                0
        );

        // =================================================
        // TEST
        // =================================================

        server.createContext(
                "/api/test",
                SmartBankServer::test
        );


        // =================================================
        // CUSTOMER
        // =================================================

        server.createContext(
                "/api/customer/signup",
                SmartBankServer::customerSignup
        );

        server.createContext(
                "/api/customer/login",
                SmartBankServer::customerLogin
        );

        server.createContext(
                "/api/customer/profile",
                SmartBankServer::customerProfile
        );

        server.createContext(
                "/api/customer/update-profile",
                SmartBankServer::updateCustomerProfile
        );

        server.createContext(
                "/api/customer/change-password",
                SmartBankServer::changePassword
        );

        server.createContext(
                "/api/customer/deposit",
                SmartBankServer::deposit
        );

        server.createContext(
                "/api/customer/withdraw",
                SmartBankServer::withdraw
        );

        server.createContext(
                "/api/customer/transfer",
                SmartBankServer::transfer
        );

        server.createContext(
                "/api/customer/transactions",
                SmartBankServer::customerTransactions
        );

        server.createContext(
                "/api/customer/count",
                SmartBankServer::customerCount
        );


        // =================================================
        // ADMIN
        // =================================================

        server.createContext(
                "/api/admin/login",
                SmartBankServer::adminLogin
        );


        // =================================================
        // WORKER
        // =================================================

        server.createContext(
                "/api/worker/signup",
                SmartBankServer::workerSignup
        );

        server.createContext(
                "/api/worker/login",
                SmartBankServer::workerLogin
        );


        // =================================================
        // START
        // =================================================

        server.setExecutor(null);

        server.start();

        System.out.println("=================================");
        System.out.println("SmartBank Backend Started");
        System.out.println("Server: http://localhost:" + PORT);
        System.out.println("=================================");
    }


    // =====================================================
    // TEST
    // =====================================================

    private static void test(
            HttpExchange exchange) throws IOException {

        addCors(exchange);

        sendJson(
                exchange,
                200,
                "{\"success\":true,\"message\":\"SmartBank API is working\"}"
        );
    }


    // =====================================================
    // CUSTOMER SIGNUP
    // =====================================================

    private static void customerSignup(
            HttpExchange exchange) throws IOException {

        addCors(exchange);

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            sendJson(
                    exchange,
                    405,
                    "{\"success\":false,\"message\":\"POST required\"}"
            );

            return;
        }

        Map<String, String> data =
                readFormData(exchange);

        String fullName = data.get("fullName");
        String email = data.get("email");
        String phone = data.get("phone");
        String gender = data.get("gender");
        String dateOfBirth = data.get("dateOfBirth");
        String address = data.get("address");
        String username = data.get("username");
        String password = data.get("password");


        try {

            Customer customer =
                    customerService.signup(
                            fullName,
                            email,
                            phone,
                            gender,
                            dateOfBirth,
                            address,
                            username,
                            password
                    );


            if (customer != null) {

                String json =
                        "{"
                        + "\"success\":true,"
                        + "\"message\":\"Customer signup successful\","
                        + "\"id\":" + customer.getId() + ","
                        + "\"fullName\":\""
                        + escape(customer.getFullName())
                        + "\","
                        + "\"email\":\""
                        + escape(customer.getEmail())
                        + "\","
                        + "\"phone\":\""
                        + escape(customer.getPhone())
                        + "\","
                        + "\"username\":\""
                        + escape(customer.getUsername())
                        + "\","
                        + "\"accountNumber\":\""
                        + escape(customer.getAccountNumber())
                        + "\","
                        + "\"balance\":"
                        + customer.getBalance()
                        + "}";


                sendJson(
                        exchange,
                        200,
                        json
                );

            } else {

                sendJson(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Customer signup failed\"}"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(
                    exchange,
                    400,
                    "{\"success\":false,\"message\":\"Customer signup failed\"}"
            );
        }
    }


    // =====================================================
    // CUSTOMER LOGIN
    // =====================================================

    private static void customerLogin(
            HttpExchange exchange) throws IOException {

        addCors(exchange);

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            sendJson(
                    exchange,
                    405,
                    "{\"success\":false,\"message\":\"POST required\"}"
            );

            return;
        }

        Map<String, String> data =
                readFormData(exchange);

        String username =
                data.get("username");

        String password =
                data.get("password");


        Customer customer =
                customerService.login(
                        username,
                        password
                );


        if (customer != null) {

            String json =
                    "{"
                    + "\"success\":true,"
                    + "\"message\":\"Customer login successful\","
                    + "\"id\":" + customer.getId() + ","
                    + "\"fullName\":\""
                    + escape(customer.getFullName())
                    + "\","
                    + "\"username\":\""
                    + escape(customer.getUsername())
                    + "\","
                    + "\"accountNumber\":\""
                    + escape(customer.getAccountNumber())
                    + "\","
                    + "\"balance\":"
                    + customer.getBalance()
                    + "}";


            sendJson(
                    exchange,
                    200,
                    json
            );

        } else {

            sendJson(
                    exchange,
                    401,
                    "{\"success\":false,\"message\":\"Invalid username or password\"}"
            );
        }
    }


    // =====================================================
    // CUSTOMER PROFILE
    // =====================================================

    private static void customerProfile(
            HttpExchange exchange) throws IOException {

        addCors(exchange);

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("GET")) {

            sendJson(
                    exchange,
                    405,
                    "{\"success\":false,\"message\":\"GET required\"}"
            );

            return;
        }

        Map<String, String> params =
                getQueryParams(
                        exchange.getRequestURI().getQuery()
                );

        String idValue =
                params.get("customerId");


        if (idValue == null) {

            sendJson(
                    exchange,
                    400,
                    "{\"success\":false,\"message\":\"customerId required\"}"
            );

            return;
        }


        try {

            int customerId =
                    Integer.parseInt(idValue);


            String sql =
                    "SELECT id, full_name, email, phone, "
                    + "gender, date_of_birth, address, username, "
                    + "account_number, balance "
                    + "FROM customers WHERE id=?";


            try (
                    Connection connection =
                            Database.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        customerId
                );


                ResultSet result =
                        statement.executeQuery();


                if (result.next()) {

                    String json =
                            "{"
                            + "\"success\":true,"
                            + "\"id\":"
                            + result.getInt("id")
                            + ","
                            + "\"fullName\":\""
                            + escape(result.getString("full_name"))
                            + "\","
                            + "\"email\":\""
                            + escape(result.getString("email"))
                            + "\","
                            + "\"phone\":\""
                            + escape(result.getString("phone"))
                            + "\","
                            + "\"gender\":\""
                            + escape(result.getString("gender"))
                            + "\","
                            + "\"dateOfBirth\":\""
                            + escape(result.getString("date_of_birth"))
                            + "\","
                            + "\"address\":\""
                            + escape(result.getString("address"))
                            + "\","
                            + "\"username\":\""
                            + escape(result.getString("username"))
                            + "\","
                            + "\"accountNumber\":\""
                            + escape(result.getString("account_number"))
                            + "\","
                            + "\"balance\":"
                            + result.getBigDecimal("balance")
                            + "}";


                    sendJson(
                            exchange,
                            200,
                            json
                    );

                } else {

                    sendJson(
                            exchange,
                            404,
                            "{\"success\":false,\"message\":\"Customer not found\"}"
                    );
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(
                    exchange,
                    500,
                    "{\"success\":false,\"message\":\"Database error\"}"
            );
        }
    }


    // =====================================================
    // UPDATE PROFILE
    // =====================================================

    private static void updateCustomerProfile(
            HttpExchange exchange) throws IOException {

        addCors(exchange);

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            sendJson(
                    exchange,
                    405,
                    "{\"success\":false,\"message\":\"POST required\"}"
            );

            return;
        }


        Map<String, String> data =
                readFormData(exchange);


        try {

            int customerId =
                    Integer.parseInt(
                            data.get("customerId")
                    );


            String sql =
                    "UPDATE customers SET "
                    + "full_name=?, email=?, phone=?, "
                    + "gender=?, date_of_birth=?, address=? "
                    + "WHERE id=?";


            try (
                    Connection connection =
                            Database.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        data.get("fullName")
                );

                statement.setString(
                        2,
                        data.get("email")
                );

                statement.setString(
                        3,
                        data.get("phone")
                );

                statement.setString(
                        4,
                        data.get("gender")
                );

                statement.setString(
                        5,
                        data.get("dateOfBirth")
                );

                statement.setString(
                        6,
                        data.get("address")
                );

                statement.setInt(
                        7,
                        customerId
                );


                int rows =
                        statement.executeUpdate();


                if (rows == 0) {

                    sendJson(
                            exchange,
                            404,
                            "{\"success\":false,\"message\":\"Customer not found\"}"
                    );

                    return;
                }


                sendJson(
                        exchange,
                        200,
                        "{\"success\":true,\"message\":\"Profile updated successfully\"}"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(
                    exchange,
                    400,
                    "{\"success\":false,\"message\":\"Invalid data\"}"
            );
        }
    }


    // =====================================================
    // CHANGE PASSWORD
    // =====================================================

    private static void changePassword(
            HttpExchange exchange) throws IOException {

        addCors(exchange);

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            sendJson(
                    exchange,
                    405,
                    "{\"success\":false,\"message\":\"POST required\"}"
            );

            return;
        }


        Map<String, String> data =
                readFormData(exchange);


        try {

            int customerId =
                    Integer.parseInt(
                            data.get("customerId")
                    );


            String oldPassword =
                    data.get("oldPassword");

            String newPassword =
                    data.get("newPassword");


            String check =
                    "SELECT id FROM customers "
                    + "WHERE id=? AND password=?";


            try (
                    Connection connection =
                            Database.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(check)
            ) {

                statement.setInt(
                        1,
                        customerId
                );

                statement.setString(
                        2,
                        oldPassword
                );


                ResultSet result =
                        statement.executeQuery();


                if (!result.next()) {

                    sendJson(
                            exchange,
                            401,
                            "{\"success\":false,\"message\":\"Old password is incorrect\"}"
                    );

                    return;
                }
            }


            String update =
                    "UPDATE customers SET password=? WHERE id=?";


            try (
                    Connection connection =
                            Database.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(update)
            ) {

                statement.setString(
                        1,
                        newPassword
                );

                statement.setInt(
                        2,
                        customerId
                );

                statement.executeUpdate();
            }


            sendJson(
                    exchange,
                    200,
                    "{\"success\":true,\"message\":\"Password changed successfully\"}"
            );

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(
                    exchange,
                    400,
                    "{\"success\":false,\"message\":\"Invalid data\"}"
            );
        }
    }


    // =====================================================
    // DEPOSIT
    // =====================================================

    private static void deposit(
            HttpExchange exchange) throws IOException {

        addCors(exchange);

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            sendJson(
                    exchange,
                    405,
                    "{\"success\":false,\"message\":\"POST required\"}"
            );

            return;
        }


        Map<String, String> data =
                readFormData(exchange);


        Connection connection = null;


        try {

            int customerId =
                    Integer.parseInt(
                            data.get("customerId")
                    );

            BigDecimal amount =
                    new BigDecimal(
                            data.get("amount")
                    );


            if (amount.compareTo(BigDecimal.ZERO) <= 0) {

                sendJson(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Invalid amount\"}"
                );

                return;
            }


            connection =
                    Database.getConnection();

            connection.setAutoCommit(false);


            // ---------------------------------------------
            // UPDATE BALANCE
            // ---------------------------------------------

            String update =
                    "UPDATE customers "
                    + "SET balance=balance+? "
                    + "WHERE id=?";


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(update)
            ) {

                statement.setBigDecimal(
                        1,
                        amount
                );

                statement.setInt(
                        2,
                        customerId
                );


                int rows =
                        statement.executeUpdate();


                if (rows == 0) {

                    connection.rollback();

                    sendJson(
                            exchange,
                            404,
                            "{\"success\":false,\"message\":\"Customer not found\"}"
                    );

                    return;
                }
            }


            // ---------------------------------------------
            // GET NEW BALANCE
            // ---------------------------------------------

            BigDecimal newBalance =
                    getBalance(
                            connection,
                            customerId
                    );


            // ---------------------------------------------
            // INSERT TRANSACTION
            // ---------------------------------------------

            String transaction =
                    "INSERT INTO transactions "
                    + "(customer_id,type,amount,balance_after) "
                    + "VALUES (?, 'DEPOSIT', ?, ?)";


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    transaction
                            )
            ) {

                statement.setInt(
                        1,
                        customerId
                );

                statement.setBigDecimal(
                        2,
                        amount
                );

                statement.setBigDecimal(
                        3,
                        newBalance
                );


                statement.executeUpdate();
            }


            connection.commit();


            sendJson(
                    exchange,
                    200,
                    "{"
                    + "\"success\":true,"
                    + "\"message\":\"Deposit successful\","
                    + "\"amount\":" + amount + ","
                    + "\"balance\":" + newBalance
                    + "}"
            );


        } catch (Exception e) {

            if (connection != null) {

                try {
                    connection.rollback();
                } catch (Exception ignored) {
                }
            }


            e.printStackTrace();


            sendJson(
                    exchange,
                    400,
                    "{\"success\":false,\"message\":\"Deposit failed\"}"
            );


        } finally {

            if (connection != null) {

                try {
                    connection.close();
                } catch (Exception ignored) {
                }
            }
        }
    }


    // =====================================================
    // WITHDRAW
    // =====================================================

    private static void withdraw(
            HttpExchange exchange) throws IOException {

        addCors(exchange);

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            sendJson(
                    exchange,
                    405,
                    "{\"success\":false,\"message\":\"POST required\"}"
            );

            return;
        }


        Map<String, String> data =
                readFormData(exchange);


        Connection connection = null;


        try {

            int customerId =
                    Integer.parseInt(
                            data.get("customerId")
                    );

            BigDecimal amount =
                    new BigDecimal(
                            data.get("amount")
                    );


            if (amount.compareTo(BigDecimal.ZERO) <= 0) {

                sendJson(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Invalid amount\"}"
                );

                return;
            }


            connection =
                    Database.getConnection();

            connection.setAutoCommit(false);


            // ---------------------------------------------
            // WITHDRAW MONEY
            // ---------------------------------------------

            String update =
                    "UPDATE customers "
                    + "SET balance=balance-? "
                    + "WHERE id=? AND balance>=?";


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(update)
            ) {

                statement.setBigDecimal(
                        1,
                        amount
                );

                statement.setInt(
                        2,
                        customerId
                );

                statement.setBigDecimal(
                        3,
                        amount
                );


                int rows =
                        statement.executeUpdate();


                if (rows == 0) {

                    connection.rollback();

                    sendJson(
                            exchange,
                            400,
                            "{\"success\":false,\"message\":\"Insufficient balance or customer not found\"}"
                    );

                    return;
                }
            }


            BigDecimal newBalance =
                    getBalance(
                            connection,
                            customerId
                    );


            // ---------------------------------------------
            // INSERT TRANSACTION
            // ---------------------------------------------

            String transaction =
                    "INSERT INTO transactions "
                    + "(customer_id,type,amount,balance_after) "
                    + "VALUES (?, 'WITHDRAW', ?, ?)";


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    transaction
                            )
            ) {

                statement.setInt(
                        1,
                        customerId
                );

                statement.setBigDecimal(
                        2,
                        amount
                );

                statement.setBigDecimal(
                        3,
                        newBalance
                );

                statement.executeUpdate();
            }


            connection.commit();


            sendJson(
                    exchange,
                    200,
                    "{"
                    + "\"success\":true,"
                    + "\"message\":\"Withdrawal successful\","
                    + "\"amount\":" + amount + ","
                    + "\"balance\":" + newBalance
                    + "}"
            );


        } catch (Exception e) {

            if (connection != null) {

                try {
                    connection.rollback();
                } catch (Exception ignored) {
                }
            }


            e.printStackTrace();


            sendJson(
                    exchange,
                    400,
                    "{\"success\":false,\"message\":\"Withdrawal failed\"}"
            );


        } finally {

            if (connection != null) {

                try {
                    connection.close();
                } catch (Exception ignored) {
                }
            }
        }
    }


    // =====================================================
    // TRANSFER
    // =====================================================

    private static void transfer(
            HttpExchange exchange) throws IOException {

        addCors(exchange);

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            sendJson(
                    exchange,
                    405,
                    "{\"success\":false,\"message\":\"POST required\"}"
            );

            return;
        }


        Map<String, String> data =
                readFormData(exchange);


        Connection connection = null;


        try {

            int senderId =
                    Integer.parseInt(
                            data.get("senderId")
                    );

            int receiverId =
                    Integer.parseInt(
                            data.get("receiverId")
                    );

            BigDecimal amount =
                    new BigDecimal(
                            data.get("amount")
                    );


            if (amount.compareTo(BigDecimal.ZERO) <= 0) {

                sendJson(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Invalid amount\"}"
                );

                return;
            }


            if (senderId == receiverId) {

                sendJson(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Cannot transfer to yourself\"}"
                );

                return;
            }


            connection =
                    Database.getConnection();

            connection.setAutoCommit(false);


            // ---------------------------------------------
            // CHECK RECEIVER
            // ---------------------------------------------

            String checkReceiver =
                    "SELECT id FROM customers WHERE id=?";


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    checkReceiver
                            )
            ) {

                statement.setInt(
                        1,
                        receiverId
                );


                ResultSet result =
                        statement.executeQuery();


                if (!result.next()) {

                    connection.rollback();

                    sendJson(
                            exchange,
                            404,
                            "{\"success\":false,\"message\":\"Receiver not found\"}"
                    );

                    return;
                }
            }


            // ---------------------------------------------
            // REMOVE FROM SENDER
            // ---------------------------------------------

            String sender =
                    "UPDATE customers "
                    + "SET balance=balance-? "
                    + "WHERE id=? AND balance>=?";


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(sender)
            ) {

                statement.setBigDecimal(
                        1,
                        amount
                );

                statement.setInt(
                        2,
                        senderId
                );

                statement.setBigDecimal(
                        3,
                        amount
                );


                int rows =
                        statement.executeUpdate();


                if (rows == 0) {

                    connection.rollback();

                    sendJson(
                            exchange,
                            400,
                            "{\"success\":false,\"message\":\"Insufficient balance or sender not found\"}"
                    );

                    return;
                }
            }


            // ---------------------------------------------
            // ADD TO RECEIVER
            // ---------------------------------------------

            String receiver =
                    "UPDATE customers "
                    + "SET balance=balance+? "
                    + "WHERE id=?";


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(receiver)
            ) {

                statement.setBigDecimal(
                        1,
                        amount
                );

                statement.setInt(
                        2,
                        receiverId
                );


                statement.executeUpdate();
            }


            // ---------------------------------------------
            // GET BALANCES
            // ---------------------------------------------

            BigDecimal senderBalance =
                    getBalance(
                            connection,
                            senderId
                    );

            BigDecimal receiverBalance =
                    getBalance(
                            connection,
                            receiverId
                    );


            // ---------------------------------------------
            // SENDER TRANSACTION
            // ---------------------------------------------

            String senderTransaction =
                    "INSERT INTO transactions "
                    + "(customer_id,type,amount,balance_after) "
                    + "VALUES (?, 'TRANSFER_OUT', ?, ?)";


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    senderTransaction
                            )
            ) {

                statement.setInt(
                        1,
                        senderId
                );

                statement.setBigDecimal(
                        2,
                        amount
                );

                statement.setBigDecimal(
                        3,
                        senderBalance
                );

                statement.executeUpdate();
            }


            // ---------------------------------------------
            // RECEIVER TRANSACTION
            // ---------------------------------------------

            String receiverTransaction =
                    "INSERT INTO transactions "
                    + "(customer_id,type,amount,balance_after) "
                    + "VALUES (?, 'TRANSFER_IN', ?, ?)";


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    receiverTransaction
                            )
            ) {

                statement.setInt(
                        1,
                        receiverId
                );

                statement.setBigDecimal(
                        2,
                        amount
                );

                statement.setBigDecimal(
                        3,
                        receiverBalance
                );

                statement.executeUpdate();
            }


            connection.commit();


            sendJson(
                    exchange,
                    200,
                    "{"
                    + "\"success\":true,"
                    + "\"message\":\"Transfer successful\","
                    + "\"amount\":" + amount + ","
                    + "\"senderBalance\":" + senderBalance
                    + "}"
            );


        } catch (Exception e) {

            if (connection != null) {

                try {
                    connection.rollback();
                } catch (Exception ignored) {
                }
            }


            e.printStackTrace();


            sendJson(
                    exchange,
                    400,
                    "{\"success\":false,\"message\":\"Transfer failed\"}"
            );


        } finally {

            if (connection != null) {

                try {
                    connection.close();
                } catch (Exception ignored) {
                }
            }
        }
    }


    // =====================================================
    // GET BALANCE
    // =====================================================

    private static BigDecimal getBalance(
            Connection connection,
            int customerId) throws Exception {

        String sql =
                "SELECT balance FROM customers WHERE id=?";


        try (
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    customerId
            );


            ResultSet result =
                    statement.executeQuery();


            if (result.next()) {

                return result.getBigDecimal(
                        "balance"
                );
            }
        }


        throw new Exception(
                "Customer not found"
        );
    }


    // =====================================================
    // CUSTOMER TRANSACTIONS
    // =====================================================

    private static void customerTransactions(
            HttpExchange exchange) throws IOException {

        addCors(exchange);

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("GET")) {

            sendJson(
                    exchange,
                    405,
                    "{\"success\":false,\"message\":\"GET required\"}"
            );

            return;
        }


        Map<String, String> params =
                getQueryParams(
                        exchange.getRequestURI().getQuery()
                );


        String idValue =
                params.get("customerId");


        if (idValue == null) {

            sendJson(
                    exchange,
                    400,
                    "{\"success\":false,\"message\":\"customerId required\"}"
            );

            return;
        }


        try {

            int customerId =
                    Integer.parseInt(idValue);


            String sql =
                    "SELECT id, customer_id, type, amount, "
                    + "balance_after, created_at "
                    + "FROM transactions "
                    + "WHERE customer_id=? "
                    + "ORDER BY id DESC";


            try (
                    Connection connection =
                            Database.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        customerId
                );


                ResultSet result =
                        statement.executeQuery();


                StringBuilder json =
                        new StringBuilder();


                json.append(
                        "{\"success\":true,"
                );

                json.append(
                        "\"customerId\":"
                );

                json.append(
                        customerId
                );

                json.append(
                        ",\"transactions\":["
                );


                boolean first = true;


                while (result.next()) {

                    if (!first) {
                        json.append(",");
                    }

                    first = false;


                    json.append("{");

                    json.append(
                            "\"id\":"
                    );

                    json.append(
                            result.getInt("id")
                    );


                    json.append(
                            ",\"customerId\":"
                    );

                    json.append(
                            result.getInt("customer_id")
                    );


                    json.append(
                            ",\"type\":\""
                    );

                    json.append(
                            escape(
                                    result.getString("type")
                            )
                    );

                    json.append("\"");


                    json.append(
                            ",\"amount\":"
                    );

                    json.append(
                            result.getBigDecimal("amount")
                    );


                    json.append(
                            ",\"balanceAfter\":"
                    );

                    json.append(
                            result.getBigDecimal("balance_after")
                    );


                    json.append(
                            ",\"createdAt\":\""
                    );

                    json.append(
                            escape(
                                    String.valueOf(
                                            result.getTimestamp(
                                                    "created_at"
                                            )
                                    )
                            )
                    );

                    json.append("\"");


                    json.append("}");
                }


                json.append("]}");


                sendJson(
                        exchange,
                        200,
                        json.toString()
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(
                    exchange,
                    500,
                    "{\"success\":false,\"message\":\"Database error\"}"
            );
        }
    }


    // =====================================================
    // CUSTOMER COUNT
    // =====================================================

    private static void customerCount(
            HttpExchange exchange) throws IOException {

        addCors(exchange);

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("GET")) {

            sendJson(
                    exchange,
                    405,
                    "{\"success\":false,\"message\":\"GET required\"}"
            );

            return;
        }


        String sql =
                "SELECT COUNT(*) AS total FROM customers";


        try (
                Connection connection =
                        Database.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet result =
                        statement.executeQuery()
        ) {

            if (result.next()) {

                int count =
                        result.getInt("total");


                sendJson(
                        exchange,
                        200,
                        "{\"success\":true,\"count\":"
                        + count
                        + "}"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(
                    exchange,
                    500,
                    "{\"success\":false,\"message\":\"Database error\"}"
            );
        }
    }


    // =====================================================
    // WORKER SIGNUP
    // =====================================================

    private static void workerSignup(
            HttpExchange exchange) throws IOException {

        addCors(exchange);

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            sendJson(
                    exchange,
                    405,
                    "{\"success\":false,\"message\":\"POST required\"}"
            );

            return;
        }


        Map<String, String> data =
                readFormData(exchange);


        try {

            Worker worker =
                    workerService.signup(
                            data.get("fullName"),
                            data.get("employeeId"),
                            data.get("email"),
                            data.get("phone"),
                            data.get("department"),
                            data.get("username"),
                            data.get("password")
                    );


            if (worker != null) {

                String json =
                        "{"
                        + "\"success\":true,"
                        + "\"message\":\"Worker signup successful\","
                        + "\"id\":" + worker.getId() + ","
                        + "\"employeeId\":\""
                        + escape(worker.getEmployeeId())
                        + "\","
                        + "\"username\":\""
                        + escape(worker.getUsername())
                        + "\""
                        + "}";


                sendJson(
                        exchange,
                        200,
                        json
                );

            } else {

                sendJson(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Worker signup failed\"}"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(
                    exchange,
                    400,
                    "{\"success\":false,\"message\":\"Worker signup failed\"}"
            );
        }
    }


    // =====================================================
    // WORKER LOGIN
    // =====================================================

    private static void workerLogin(
            HttpExchange exchange) throws IOException {

        addCors(exchange);

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            sendJson(
                    exchange,
                    405,
                    "{\"success\":false,\"message\":\"POST required\"}"
            );

            return;
        }


        Map<String, String> data =
                readFormData(exchange);


        Worker worker =
                workerService.login(
                        data.get("username"),
                        data.get("password")
                );


        if (worker != null) {

            String json =
                    "{"
                    + "\"success\":true,"
                    + "\"message\":\"Worker login successful\","
                    + "\"id\":" + worker.getId() + ","
                    + "\"fullName\":\""
                    + escape(worker.getFullName())
                    + "\","
                    + "\"employeeId\":\""
                    + escape(worker.getEmployeeId())
                    + "\","
                    + "\"department\":\""
                    + escape(worker.getDepartment())
                    + "\""
                    + "}";


            sendJson(
                    exchange,
                    200,
                    json
            );

        } else {

            sendJson(
                    exchange,
                    401,
                    "{\"success\":false,\"message\":\"Invalid username or password\"}"
            );
        }
    }


    // =====================================================
    // ADMIN LOGIN
    // =====================================================

    private static void adminLogin(
            HttpExchange exchange) throws IOException {

        addCors(exchange);

        if (!exchange.getRequestMethod()
                .equalsIgnoreCase("POST")) {

            sendJson(
                    exchange,
                    405,
                    "{\"success\":false,\"message\":\"POST required\"}"
            );

            return;
        }


        Map<String, String> data =
                readFormData(exchange);


        Admin admin =
                adminService.login(
                        data.get("username"),
                        data.get("password")
                );


        if (admin != null) {

            String json =
                    "{"
                    + "\"success\":true,"
                    + "\"message\":\"Admin login successful\","
                    + "\"id\":" + admin.getId() + ","
                    + "\"username\":\""
                    + escape(admin.getUsername())
                    + "\""
                    + "}";


            sendJson(
                    exchange,
                    200,
                    json
            );

        } else {

            sendJson(
                    exchange,
                    401,
                    "{\"success\":false,\"message\":\"Invalid username or password\"}"
            );
        }
    }


    // =====================================================
    // QUERY PARAMETERS
    // =====================================================

    private static Map<String, String> getQueryParams(
            String query) {

        Map<String, String> params =
                new HashMap<>();


        if (query == null ||
                query.isEmpty()) {

            return params;
        }


        String[] pairs =
                query.split("&");


        for (String pair : pairs) {

            String[] keyValue =
                    pair.split("=", 2);


            String key =
                    URLDecoder.decode(
                            keyValue[0],
                            StandardCharsets.UTF_8
                    );


            String value = "";


            if (keyValue.length > 1) {

                value =
                        URLDecoder.decode(
                                keyValue[1],
                                StandardCharsets.UTF_8
                        );
            }


            params.put(
                    key,
                    value
            );
        }


        return params;
    }


    // =====================================================
    // READ FORM DATA
    // =====================================================

    private static Map<String, String> readFormData(
            HttpExchange exchange)
            throws IOException {

        InputStream input =
                exchange.getRequestBody();


        String body =
                new String(
                        input.readAllBytes(),
                        StandardCharsets.UTF_8
                );


        Map<String, String> data =
                new HashMap<>();


        if (body.isEmpty()) {

            return data;
        }


        String[] pairs =
                body.split("&");


        for (String pair : pairs) {

            String[] keyValue =
                    pair.split("=", 2);


            String key =
                    URLDecoder.decode(
                            keyValue[0],
                            StandardCharsets.UTF_8
                    );


            String value = "";


            if (keyValue.length > 1) {

                value =
                        URLDecoder.decode(
                                keyValue[1],
                                StandardCharsets.UTF_8
                        );
            }


            data.put(
                    key,
                    value
            );
        }


        return data;
    }


    // =====================================================
    // CORS
    // =====================================================

    private static void addCors(
            HttpExchange exchange) {

        exchange.getResponseHeaders()
                .set(
                        "Access-Control-Allow-Origin",
                        "*"
                );

        exchange.getResponseHeaders()
                .set(
                        "Access-Control-Allow-Methods",
                        "GET, POST, OPTIONS"
                );

        exchange.getResponseHeaders()
                .set(
                        "Access-Control-Allow-Headers",
                        "Content-Type"
                );
    }


    // =====================================================
    // SEND JSON
    // =====================================================

    private static void sendJson(
            HttpExchange exchange,
            int statusCode,
            String response)
            throws IOException {

        exchange.getResponseHeaders()
                .set(
                        "Content-Type",
                        "application/json"
                );


        sendResponse(
                exchange,
                statusCode,
                response
        );
    }


    // =====================================================
    // SEND RESPONSE
    // =====================================================

    private static void sendResponse(
            HttpExchange exchange,
            int statusCode,
            String response)
            throws IOException {

        byte[] bytes =
                response.getBytes(
                        StandardCharsets.UTF_8
                );


        exchange.sendResponseHeaders(
                statusCode,
                bytes.length
        );


        try (
                OutputStream output =
                        exchange.getResponseBody()
        ) {

            output.write(bytes);
        }
    }


    // =====================================================
    // ESCAPE JSON
    // =====================================================

    private static String escape(
            String value) {

        if (value == null) {

            return "";
        }


        return value
                .replace(
                        "\\",
                        "\\\\"
                )
                .replace(
                        "\"",
                        "\\\""
                );
    }
}