public class TestDatabase {

    public static void main(String[] args) {

        System.out.println("Testing SmartBank database...");

        if (Database.testConnection()) {
            System.out.println("SUCCESS: MySQL connected!");
        } else {
            System.out.println("ERROR: MySQL connection failed!");
        }
    }
}
