import java.math.BigDecimal;
import java.sql.Timestamp;

public class Transaction {

    private int id;
    private int customerId;
    private String type;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private Integer recipientId;
    private String status;
    private String description;
    private Timestamp createdAt;


    // =====================================================
    // DEFAULT CONSTRUCTOR
    // =====================================================

    public Transaction() {
    }


    // =====================================================
    // FULL CONSTRUCTOR
    // =====================================================

    public Transaction(
            int id,
            int customerId,
            String type,
            BigDecimal amount,
            BigDecimal balanceAfter,
            Integer recipientId,
            String status,
            String description,
            Timestamp createdAt) {

        this.id = id;
        this.customerId = customerId;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.recipientId = recipientId;
        this.status = status;
        this.description = description;
        this.createdAt = createdAt;
    }


    // =====================================================
    // ID
    // =====================================================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    // =====================================================
    // CUSTOMER ID
    // =====================================================

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }


    // =====================================================
    // TYPE
    // =====================================================

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }


    // =====================================================
    // AMOUNT
    // =====================================================

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }


    // =====================================================
    // BALANCE AFTER
    // =====================================================

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(
            BigDecimal balanceAfter) {

        this.balanceAfter = balanceAfter;
    }


    // =====================================================
    // RECIPIENT ID
    // =====================================================

    public Integer getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(
            Integer recipientId) {

        this.recipientId = recipientId;
    }


    // =====================================================
    // STATUS
    // =====================================================

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    // =====================================================
    // DESCRIPTION
    // =====================================================

    public String getDescription() {
        return description;
    }

    public void setDescription(
            String description) {

        this.description = description;
    }


    // =====================================================
    // CREATED AT
    // =====================================================

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(
            Timestamp createdAt) {

        this.createdAt = createdAt;
    }


    // =====================================================
    // TO STRING
    // =====================================================

    @Override
    public String toString() {

        return "Transaction{" +

                "id=" + id +

                ", customerId=" +
                customerId +

                ", type='" +
                type + '\'' +

                ", amount=" +
                amount +

                ", balanceAfter=" +
                balanceAfter +

                ", recipientId=" +
                recipientId +

                ", status='" +
                status + '\'' +

                ", description='" +
                description + '\'' +

                ", createdAt=" +
                createdAt +

                '}';
    }
}