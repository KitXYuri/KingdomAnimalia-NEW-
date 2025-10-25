package KingdomAnimaliaMain;

import KingdomAnimaliaConfig.Config;
import java.util.InputMismatchException;
import java.util.Scanner;

// **SYNTAX ADDED:** Import List and ArrayList for dynamic SQL building in update.
import java.util.List; 
import java.util.ArrayList; 

public class KingdomAnimalia {
    
    // Make these static so helper methods can access them easily
    private static final Scanner sc = new Scanner(System.in);
    private static final Config conf = new Config();
    
    public static void main(String[] args) {
        
        // -------------------------------------------------------------
        // >> ESSENTIAL MODIFICATION: INITIALIZE DATABASE 💾
        // This ensures the connection is established and the table (tbl_user) is created.
        // You MUST ensure your Config.java now creates the tbl_animal, tbl_classification, etc.
        // -------------------------------------------------------------
        System.out.println("Initializing Database connection and checking tables...");
        conf.initializeDatabase();
        System.out.println("Initialization complete. Welcome!");
        
        int action;
        String response = "y";
        
        do{
            try {
                System.out.println("\n==================================");
                System.out.println("      Welcome to Kingdom Animalia");
                System.out.println("==================================");
                System.out.println("1. Users");
                System.out.println("2. Animals"); 
                System.out.println("3. Records");
                System.out.println("4. Exit");
                System.out.print("Enter Action (1-4): ");

                // Input validation block
                action = sc.nextInt();
                sc.nextLine(); // Consume the leftover newline character after sc.nextInt()
            
                switch(action){
                    case 1:
                        handleUserManagement();
                        break;

                    case 2:
                        handleAnimalManagement(); // CALL THE NEW ANIMAL METHOD
                        break;

                    case 3:
                        System.out.println("\n--- Records Management (To be implemented) ---");
                        break;

                    case 4:
                        System.out.println("\nExiting Program...");
                        response = "n"; // Exit condition
                        break;
                        
                    default:
                        System.out.println("❌ Invalid action. Please choose a number from 1 to 4.");
                        break;
                }

                // Logic to ask for continuation, only if the user hasn't chosen to Exit (action 4)
                if (action != 4) {
                    System.out.print("\nWould you like to return to the Main Menu? (y/n): ");
                    response = sc.nextLine().trim();
                }
            
            } catch (InputMismatchException e) {
                // Catches non-integer input for the main action
                System.out.println("❌ Invalid input. Please enter a number for the action.");
                sc.nextLine(); // Consume the invalid token/line
                response = "y"; // Ensure loop continues
            }

        } while(response.equalsIgnoreCase("y"));
        
        sc.close(); // Close the scanner when the program ends
        System.out.println("Program terminated. Goodbye! 👋");
    }
    
    // -------------------------------------------------------------------------
    // NEW HELPER METHOD FOR ANIMAL MANAGEMENT
    // -------------------------------------------------------------------------
    private static void handleAnimalManagement() {
        int choice;
        
        do {
            try {
                System.out.println("\n--- 🐾 Animal Management ---");
                System.out.println("1. Add animal");
                System.out.println("2. View animals");
                System.out.println("3. Update animal");
                System.out.println("4. Delete animal");
                System.out.println("5. View Classifications (NEW)"); // 🔑 NEW CLASSIFICATION FEATURE
                System.out.println("6. Back to Main Menu");
                System.out.print("Enter Choice (1-6): "); // Updated prompt

                choice = sc.nextInt();
                sc.nextLine(); // Consume newline

                switch (choice) {
                    case 1:
                        addAnimal(); // Implement this method
                        break;
                    case 2:
                        viewAnimals(); // Implement this method
                        break;
                    case 3:
                        updateAnimal(); // Implement this method
                        break;
                    case 4:
                        deleteAnimal(); // Implement this method
                        break;
                    case 5: // 🔑 NEW CLASSIFICATION FEATURE
                        viewClassifications();
                        break;
                    case 6: // Updated exit case
                        return; // Exits the loop and returns to the main menu
                    default:
                        System.out.println("❌ Invalid animal option.");
                        break;
                }
                
                // Optional: Ask to continue in animal menu
                if (choice != 6) {
                    System.out.print("\nContinue in Animal Management? (y/n): ");
                    if (sc.nextLine().trim().equalsIgnoreCase("n")) {
                        return; // Exit animal management
                    }
                }

            } catch (InputMismatchException e) {
                System.out.println("❌ Invalid input. Please enter a valid number for the choice.");
                sc.nextLine(); // Consume invalid input
            }
        } while (true);
    }
    
    // -------------------------------------------------------------------------
    // 🔑 NEW CLASSIFICATION FEATURE METHOD
    // -------------------------------------------------------------------------
    private static void viewClassifications() {
        System.out.println("\n--- 🏷️ Available Classifications ---");
        // This SQL assumes a table named 'tbl_classification' with at least 2 columns
        String viewSql = "SELECT classification_id, classification_name FROM tbl_classification ORDER BY classification_id";
        String[] headers = {"ID", "Classification Name"};
        String[] columns = {"classification_id", "classification_name"};
        conf.viewRecords(viewSql, headers, columns);
        System.out.println("-------------------------------------");
    }

    // -------------------------------------------------------------------------
    // ANIMAL CRUD OPERATION METHODS (UPDATED)
    // -------------------------------------------------------------------------
    
    private static void addAnimal() {
        System.out.println("\n-- Add New Animal --");
        
        System.out.print("Common Name: ");
        String commonName = sc.nextLine();
        System.out.print("Scientific Name: ");
        String scientificName = sc.nextLine();
        
        System.out.print("Heaviest Recorded (kg): ");
        String heaviestKgStr = sc.nextLine();
        Double heaviestKg = heaviestKgStr.isEmpty() ? null : Double.valueOf(heaviestKgStr); 
        
        System.out.print("Biggest Recorded (m): ");
        String biggestMStr = sc.nextLine();
        Double biggestM = biggestMStr.isEmpty() ? null : Double.valueOf(biggestMStr); 
        
        System.out.print("Image URL: ");
        String imageUrl = sc.nextLine();
        System.out.print("Description: ");
        String description = sc.nextLine();
        
        // 🔑 CALL TO NEW CLASSIFICATION FEATURE: Show options before asking for ID
        viewClassifications(); 
        
        System.out.print("Classification ID (FK, choose from above list): ");
        String classIdStr = sc.nextLine();
        Integer classificationId = classIdStr.isEmpty() ? null : Integer.valueOf(classIdStr); 
        
        System.out.print("Conservation ID (FK, e.g., 1 for Endangered): ");
        String consIdStr = sc.nextLine();
        Integer conservationId = consIdStr.isEmpty() ? null : Integer.valueOf(consIdStr); 
        
        System.out.print("Status (e.g., Active): ");
        String status = sc.nextLine();
        System.out.print("Diet (e.g., Carnivore): ");
        String diet = sc.nextLine();
        
        String sql = "INSERT INTO tbl_animals (common_name, scientific_name, heaviest_recorded_kg, biggest_recorded_m, image_url, description, classification_id, conservation_id, status, diet) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        Object[] values = {
            commonName, scientificName, heaviestKg, biggestM, imageUrl, 
            description, classificationId, conservationId, status, diet
        }; 
        
        conf.addRecord(sql, values);
        System.out.println("✅ Animal '" + commonName + "' added successfully!");
    }
    
    private static void viewAnimals() {
        System.out.println("\n-- View All Animals (Partial View) --");
        
        // Updated SQL to select more informative fields.
        // NOTE: Ideally, you'd use a JOIN here to show classification_name instead of ID!
        String viewSql = "SELECT Animal_id, common_name, scientific_name, heaviest_recorded_kg, diet, classification_id, conservation_id FROM tbl_animals";
        
        String[] headers = {"ID", "Common Name", "Scientific Name", "Max Kg", "Diet", "Class ID", "Cons ID"};
        String[] columns = {"Animal_id", "common_name", "scientific_name", "heaviest_recorded_kg", "diet", "classification_id", "conservation_id"};
        
        conf.viewRecords(viewSql, headers, columns);
    }
    
    private static void updateAnimal() {
        viewAnimals();
        System.out.println("\n-- Update Animal --");
        
        int updateId;
        try {
            System.out.print("Enter the ID of the animal to update: ");
            updateId = sc.nextInt();
            sc.nextLine(); // Consume newline
        } catch (InputMismatchException e) {
            System.out.println("❌ Invalid ID format. Returning to animal menu.");
            sc.nextLine();
            return;
        }

        System.out.println("\n(Enter new values only. Press Enter to keep current value. Enter '0' or blank for numeric foreign keys.)");
        
        System.out.print("New Common Name: ");
        String newCommonName = sc.nextLine();
        System.out.print("New Scientific Name: ");
        String newScientificName = sc.nextLine();
        System.out.print("New Heaviest Recorded (kg): ");
        String newHeaviestKgStr = sc.nextLine();
        System.out.print("New Biggest Recorded (m): ");
        String newBiggestMStr = sc.nextLine();
        System.out.print("New Image URL: ");
        String newImageUrl = sc.nextLine();
        System.out.print("New Description: ");
        String newDescription = sc.nextLine();
        
        // 🔑 CALL TO NEW CLASSIFICATION FEATURE: Show options before asking for new ID
        viewClassifications(); 
        
        System.out.print("New Classification ID (0 for blank/no change): ");
        String newClassIdStr = sc.nextLine();
        System.out.print("New Conservation ID (0 for blank/no change): ");
        String newConsIdStr = sc.nextLine();
        System.out.print("New Status: ");
        String newStatus = sc.nextLine();
        System.out.print("New Diet: ");
        String newDiet = sc.nextLine();
        
        StringBuilder updateSqlBuilder = new StringBuilder("UPDATE tbl_animals SET ");
        
        String[] updateColumns = {
            "common_name", "scientific_name", "heaviest_recorded_kg", "biggest_recorded_m", 
            "image_url", "description", "classification_id", "conservation_id", "status", "diet"
        };
        String[] newValues = {
            newCommonName, newScientificName, newHeaviestKgStr, newBiggestMStr, 
            newImageUrl, newDescription, newClassIdStr, newConsIdStr, newStatus, newDiet
        };
        
        List<Object> finalValues = new ArrayList<>();
        
        boolean first = true;
        for (int i = 0; i < updateColumns.length; i++) {
            // Check if a new value was provided (not empty and not "0" for foreign keys)
            if (!newValues[i].trim().isEmpty() && !(updateColumns[i].contains("_id") && newValues[i].trim().equals("0"))) {
                if (!first) {
                    updateSqlBuilder.append(", ");
                }
                updateSqlBuilder.append(updateColumns[i]).append(" = ?");
                
                // Logic to parse specific types (Double, Integer) for non-String columns.
                Object valueToAdd = newValues[i];
                if (updateColumns[i].equals("heaviest_recorded_kg") || updateColumns[i].equals("biggest_recorded_m")) {
                    try {
                        valueToAdd = Double.parseDouble(newValues[i]);
                    } catch (NumberFormatException e) {
                        System.out.println("⚠️ Skipping invalid number for " + updateColumns[i] + ".");
                        continue; // Skip this value if parsing fails
                    }
                } else if (updateColumns[i].contains("_id")) {
                    try {
                        valueToAdd = Integer.parseInt(newValues[i]);
                    } catch (NumberFormatException e) {
                        System.out.println("⚠️ Skipping invalid number for " + updateColumns[i] + ".");
                        continue; // Skip this value if parsing fails
                    }
                }
                
                finalValues.add(valueToAdd);
                first = false;
            }
        }
        
        if (finalValues.isEmpty()) {
            System.out.println("ℹ️ No new values provided. Update cancelled.");
            return;
        }
        
        updateSqlBuilder.append(" WHERE Animal_id = ?"); // Use the correct PK name
        
        // Add the ID (an Integer) to the end of the list
        finalValues.add(updateId);
        
        conf.addRecord(updateSqlBuilder.toString(), finalValues.toArray(new Object[0]));
        System.out.println("✅ Animal ID " + updateId + " updated successfully.");
    }
    
    private static void deleteAnimal() {
        viewAnimals();
        System.out.println("\n-- Delete Animal --");
        
        int deleteId;
        try {
            System.out.print("Enter the ID of the animal to DELETE: ");
            deleteId = sc.nextInt();
            sc.nextLine(); // Consume newline
        } catch (InputMismatchException e) {
            System.out.println("❌ Invalid ID format. Returning to animal menu.");
            sc.nextLine();
            return;
        }
        
        System.out.print("⚠️ Confirm deletion for animal ID " + deleteId + "? (y/n): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        String deleteSql = "DELETE FROM tbl_animals WHERE Animal_id = ?"; // Use the correct PK name
        Object[] deleteValues = {deleteId};
        
        conf.addRecord(deleteSql, deleteValues);
        System.out.println("✅ Animal ID " + deleteId + " deleted successfully (if ID existed).");
    }

    // -------------------------------------------------------------------------
    // EXISTING USER MANAGEMENT METHODS (Keeping them for completeness)
    // -------------------------------------------------------------------------

    private static void handleUserManagement() {
        // ... (Your existing handleUserManagement code goes here) ...
        int choice;
        
        do {
            try {
                System.out.println("\n--- Users Management ---");
                System.out.println("1. Add user/s");
                System.out.println("2. View user/s");
                System.out.println("3. Update user/s");
                System.out.println("4. Delete user/s");
                System.out.println("5. Back to Main Menu");
                System.out.print("Enter Choice (1-5): ");

                choice = sc.nextInt();
                sc.nextLine(); // Consume newline

                switch (choice) {
                    case 1:
                        addUser(); 
                        break;
                    case 2:
                        viewUsers();
                        break;
                    case 3:
                        updateUser();
                        break;
                    case 4:
                        deleteUser();
                        break;
                    case 5:
                        return; // Exits the handleUserManagement loop and returns to the main menu
                    default:
                        System.out.println("❌ Invalid user option.");
                        break;
                }
                
                // Optional: Ask to continue in user menu
                if (choice != 5) {
                    System.out.print("\nContinue in User Management? (y/n): ");
                    if (sc.nextLine().trim().equalsIgnoreCase("n")) {
                        return; // Exit user management
                    }
                }

            } catch (InputMismatchException e) {
                System.out.println("❌ Invalid input. Please enter a valid number for the choice.");
                sc.nextLine(); // Consume invalid input
            }
        } while (true); // Loop continues until 'return' (case 5 or user chooses 'n')
    }
    
    private static void addUser() {
        System.out.println("\n-- Add New User --");
        System.out.print("Username: ");
        String nm = sc.nextLine();
        System.out.print("Password: ");
        String ps = sc.nextLine();
        System.out.print("Email: ");
        String em = sc.nextLine();
        System.out.print("Gender: ");
        String gn = sc.nextLine();
        
        String sql = "INSERT INTO tbl_user (u_name, u_pass, u_email, u_gender) VALUES (?, ?, ?, ?)";
        Object[] values = {nm, ps, em, gn}; 
        
        conf.addRecord(sql, values);
        System.out.println("✅ User '" + nm + "' added successfully!");
    }
    
    private static void viewUsers() {
        System.out.println("\n-- View All Users --");
        String viewUserSql = "SELECT u_id, u_name, u_email, u_gender FROM tbl_user";
        String[] userHeaders = {"ID", "Username", "Email", "Gender"};
        String[] userColumns = {"u_id", "u_name", "u_email", "u_gender"};
        conf.viewRecords(viewUserSql, userHeaders, userColumns);
    }
    
    private static void updateUser() {
        viewUsers(); // Show users before prompting for ID
        System.out.println("\n-- Update User --");
        
        int updateId;
        try {
            System.out.print("Enter the ID of the user to update: ");
            updateId = sc.nextInt();
            sc.nextLine(); // Consume newline
        } catch (InputMismatchException e) {
            System.out.println("❌ Invalid ID format. Returning to user menu.");
            sc.nextLine();
            return;
        }

        System.out.println("\n(Enter new values only. Press Enter to keep current value.)");
        System.out.print("New Username: ");
        String newNm = sc.nextLine();
        System.out.print("New Password: ");
        String newPs = sc.nextLine();
        System.out.print("New Email: ");
        String newEm = sc.nextLine();
        System.out.print("New Gender: ");
        String newGn = sc.nextLine();
        
        StringBuilder updateSqlBuilder = new StringBuilder("UPDATE tbl_user SET ");
        String[] updateColumns = {"u_name", "u_pass", "u_email", "u_gender"};
        String[] newValues = {newNm, newPs, newEm, newGn};
        
        List<Object> finalValues = new ArrayList<>(); 
        
        boolean first = true;
        for (int i = 0; i < updateColumns.length; i++) {
            if (!newValues[i].trim().isEmpty()) {
                if (!first) {
                    updateSqlBuilder.append(", ");
                }
                updateSqlBuilder.append(updateColumns[i]).append(" = ?");
                finalValues.add(newValues[i]);
                first = false;
            }
        }
        
        if (finalValues.isEmpty()) {
            System.out.println("ℹ️ No new values provided. Update cancelled.");
            return;
        }
        
        updateSqlBuilder.append(" WHERE u_id = ?");
        String updateSql = updateSqlBuilder.toString();
        
        // Add the ID (an Integer) to the end of the list
        finalValues.add(updateId);
        
        conf.addRecord(updateSql, finalValues.toArray(new Object[0]));
        System.out.println("✅ User ID " + updateId + " updated successfully.");
    }
    
    private static void deleteUser() {
        viewUsers(); // Show users before prompting for ID
        System.out.println("\n-- Delete User --");
        
        int deleteId;
        try {
            System.out.print("Enter the ID of the user to DELETE: ");
            deleteId = sc.nextInt();
            sc.nextLine(); // Consume newline
        } catch (InputMismatchException e) {
            System.out.println("❌ Invalid ID format. Returning to user menu.");
            sc.nextLine();
            return;
        }
        
        System.out.print("⚠️ Confirm deletion for user ID " + deleteId + "? (y/n): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        String deleteSql = "DELETE FROM tbl_user WHERE u_id = ?";
        // ID is an integer, so pass it as an Integer object
        Object[] deleteValues = {deleteId};
        
        conf.addRecord(deleteSql, deleteValues);
        System.out.println("✅ User ID " + deleteId + " deleted successfully (if ID existed).");
    }
}