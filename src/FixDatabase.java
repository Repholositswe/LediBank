
import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FixDatabase {

    public static void main(String[] args) {

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("Connected to MySQL!");

            // Step 1: Remove the foreign key temporarily
            System.out.println("Removing foreign key...");

            stmt.executeUpdate(
                    "ALTER TABLE transactions " +
                            "DROP FOREIGN KEY transactions_ibfk_1"
            );

            // Step 2: Enable AUTO_INCREMENT
            System.out.println("Enabling AUTO_INCREMENT...");

            stmt.executeUpdate(
                    "ALTER TABLE accounts " +
                            "MODIFY COLUMN account_number " +
                            "INT NOT NULL AUTO_INCREMENT"
            );

            // Step 3: Restore the foreign key
            System.out.println("Restoring foreign key...");

            stmt.executeUpdate(
                    "ALTER TABLE transactions " +
                            "ADD CONSTRAINT transactions_ibfk_1 " +
                            "FOREIGN KEY (account_number) " +
                            "REFERENCES accounts(account_number)"
            );

            // Step 4: Verify
            String sql =
                    "SHOW COLUMNS FROM accounts " +
                            "LIKE 'account_number'";

            try (ResultSet rs = stmt.executeQuery(sql)) {

                if (rs.next()) {

                    String extra = rs.getString("Extra");

                    System.out.println("Extra: " + extra);

                    if ("auto_increment".equalsIgnoreCase(extra)) {

                        System.out.println(
                                "SUCCESS! AUTO_INCREMENT is enabled!"
                        );

                    } else {

                        System.out.println(
                                "AUTO_INCREMENT was not enabled."
                        );
                    }
                }
            }

        } catch (SQLException e) {

            System.out.println("DATABASE FIX FAILED!");

            e.printStackTrace();
        }
    }
}

