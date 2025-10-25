package KingdomAnimaliaConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

public class Config {

    private Connection conn = null;
    private static final String URL = "jdbc:sqlite:KingdomAnimalia.db"; // SQLite database file path

    // Constructor to establish the connection
    public Config() {
        try {
            // Load the SQLite JDBC driver
            Class.forName("org.sqlite.JDBC"); 
            conn = DriverManager.getConnection(URL);
            System.out.println("Connection to SQLite established successfully.");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Error: SQLite driver not found.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("❌ Error connecting to database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ------------------------------------------------------------------
    // MODIFIED: initializeDatabase() with tbl_animal and tbl_classification
    // ------------------------------------------------------------------
    public void initializeDatabase() {
        if (conn == null) {
            System.err.println("Database connection failed, cannot initialize tables.");
            return;
        }
        
        try (Statement stmt = conn.createStatement()) {
            
            // 1. Enable Foreign Keys for SQLite (Recommended)
            stmt.execute("PRAGMA foreign_keys = ON;");
            
            // 2. Create tbl_user (Your existing table)
            String createUserTable = "CREATE TABLE IF NOT EXISTS tbl_user (" +
                                     "u_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                     "u_name TEXT NOT NULL," +
                                     "u_pass TEXT NOT NULL," +
                                     "u_email TEXT," +
                                     "u_gender TEXT)";
            stmt.execute(createUserTable); 
            
            // 3. Create tbl_animal
            String createAnimalTableSQL = "CREATE TABLE IF NOT EXISTS tbl_animals ("
                                                 + "Animal_id INTEGER PRIMARY KEY AUTOINCREMENT," // PK
                                                 + "common_name TEXT NOT NULL,"
                                                 + "scientific_name TEXT UNIQUE NOT NULL,"
                                                 + "heaviest_recorded_kg REAL," // REAL for floating point numbers
                                                 + "biggest_recorded_m REAL,"
                                                 + "image_url TEXT,"
                                                 + "description TEXT,"
                                                 + "classification_id INTEGER," // FK to tbl_classification
                                                 + "conservation_id INTEGER," // FK (assuming you'll add this table later)
                                                 + "status TEXT,"
                                                 + "diet TEXT,"
                                                 // Add foreign key constraint for classification_id (Optional but recommended)
                                                 + "FOREIGN KEY(classification_id) REFERENCES tbl_classification(classification_id)"
                                                 + ");";
            stmt.execute(createAnimalTableSQL); 
            
            // 🔑 NEW ADDITION START: Create tbl_classification and seed initial data
            
            // 4. Create tbl_classification
            String createClassificationTableSQL = "CREATE TABLE IF NOT EXISTS tbl_classification ("
                    + "classification_id INTEGER PRIMARY KEY," 
                    + "classification_name TEXT UNIQUE NOT NULL"
                    + ");";
            stmt.execute(createClassificationTableSQL);

            // 5. Insert initial data (seeding)
            // Using PreparedStatement inside the try-with-resources block for efficient seeding
            String insertClassificationsSQL = "INSERT OR IGNORE INTO tbl_classification (classification_id, classification_name) VALUES (?, ?)";

            try (PreparedStatement pstmt = conn.prepareStatement(insertClassificationsSQL)) {
                
                // Common classifications: ID, Name
                
                pstmt.setInt(1, 1);
                pstmt.setString(2, "Mammalia (Mammalia is a class of animals within the phylum Chordata, characterized by the presence of milk-producing mammary glands)");
                pstmt.executeUpdate();
                
                pstmt.setInt(1, 2);
                pstmt.setString(2, "Aves (Commonly known as birds, is a taxonomic class within the phylum Chordata and the kingdom Animalia.)");
                pstmt.executeUpdate();
                
                pstmt.setInt(1, 3);
                pstmt.setString(2, "Reptilia (Air-breathing, amniotic vertebrates, is characterized by internal fertilization, amniotic development, and epidermal scales covering part or all of their body.)");
                pstmt.executeUpdate();
                
                pstmt.setInt(1, 4);
                pstmt.setString(2, "Amphibia (Vertebrates that inhabit both aquatic and terrestrial environments)");
                pstmt.executeUpdate();
                
                pstmt.setInt(1, 5);
                pstmt.setString(2, "Pisces (The Superclass of all Vertebrae, it includes: Fishes, and Sharks) ");
                pstmt.executeUpdate();

            }
            // 🔑 NEW ADDITION END
            
            System.out.println("Tables checked/created and seeded successfully.");

        } catch (SQLException e) {
            System.err.println("❌ Database initialization error: " + e.getMessage());
        }
    }
    
    // ------------------------------------------------------------------
    // Utility Method for INSERT, UPDATE, DELETE (addRecord)
    // ------------------------------------------------------------------
    public void addRecord(String sql, Object[] values) {
        if (conn == null) {
            System.err.println("Database connection is null.");
            return;
        }

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                // PreparedStatement parameters are 1-based index
                pstmt.setObject(i + 1, values[i]); 
            }
            int affectedRows = pstmt.executeUpdate();
            // Optional: You could return a boolean or the affected rows count
            // System.out.println(affectedRows + " row(s) affected by DML operation.");
        } catch (SQLException e) {
            System.err.println("❌ Database operation failed for SQL: " + sql);
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    // ------------------------------------------------------------------
    // Utility Method for SELECT (viewRecords)
    // ------------------------------------------------------------------
    public void viewRecords(String sql, String[] headers, String[] columns) {
        if (conn == null) {
            System.err.println("Database connection is null.");
            return;
        }

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Print headers
            System.out.println("------------------------------------------------------------------");
            StringBuilder headerRow = new StringBuilder("| ");
            // Use String.format to ensure uniform column width (e.g., 15 spaces)
            for (String header : headers) {
                headerRow.append(String.format("%-20s", header)).append(" | ");
            }
            System.out.println(headerRow.toString());
            // Adjust the separator length based on the number of columns and width
            System.out.println("--------------------------------------------------------------------------------------------------------------"); 

            // Print data
            while (rs.next()) {
                StringBuilder dataRow = new StringBuilder("| ");
                for (String colName : columns) {
                    // Using getString/getInt for flexibility, but specific types are better
                    String value = rs.getString(colName);
                    // Use String.format for alignment
                    dataRow.append(String.format("%-20s", value)).append(" | ");
                }
                System.out.println(dataRow.toString());
            }
            System.out.println("--------------------------------------------------------------------------------------------------------------");

        } catch (SQLException e) {
            System.err.println("❌ Database viewing operation failed for SQL: " + sql);
            System.err.println("Error: " + e.getMessage());
        }
    }

    // NOTE: You might need a close() method for graceful shutdown in a real app
    public void closeConnection() {
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}