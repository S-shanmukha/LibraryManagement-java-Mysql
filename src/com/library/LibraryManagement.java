import java.sql.*;
import java.sql.Date;
import java.util.Scanner;

public class LibraryManagement{
    private static final String URL = "jdbc:mysql://<hostname>:<port>/<database>?<parameters>\r\n";
    private static final String USER = "sql123456789";
    private static final String PASSWORD = "password";

    public static void main(String[] args){
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            Scanner sc= new Scanner(System.in);
            int choice;
            createtables(connection);
            do{
                System.out.println("=== Library Management System ===");
                System.out.println("1. Add Books");
                System.out.println("2. View Books");
                System.out.println("3. Add User");
                System.out.println("4. View Users");
                System.out.println("5. delete User");
                System.err.println("6. Update User");
                System.out.println("7. Borrow Book");
                System.out.println("8. Return Book");
                System.out.println("9. View Borrowed Books by user");
                System.out.println("10. Book details");
                System.out.println("11. Exit");
                System.out.print("Enter your choice: ");
                choice=sc.nextInt();
                sc.nextLine();
                switch(choice){
                    case 1:
                        addbook(connection, sc);
                        break;
                    case 2:
                        viewBooks(connection);
                        break;
                    case 3:
                        addUser(connection, sc);
                        break;
                    case 4:
                        viewUsers(connection);
                        break;
                    case 5:
                        deleteUser(connection, sc);
                        break;
                    case 6:
                        updateUser(connection, sc);
                        break;
                    case 7:
                        borrowBook(connection, sc);
                        break;
                    case 8:
                        returnBook(connection, sc);
                        break;
                    case 9:
                        viewBorrowedBooks(connection, sc);
                        break;
                    case 10:
                        bookDetails(connection, sc);
                        break;
                    case 11:
                        System.out.println("Exiting...");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");    
                }

            }while(choice!=11);
            connection.close();
        }
        catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found!");
        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    private static void createtables(Connection connection) throws SQLException {

        String createBooksTable="CREATE TABLE IF NOT EXISTS Books (" +
                "bookId INT auto_increment PRIMARY KEY," +
                "title VARCHAR(100) NOT NULL," +
                "author VARCHAR(100) NOT NULL," +
                "publisher VARCHAR(100) NOT NULL," +
                "quantity INT NOT NULL" +
                ");";

        String createUsersTable="CREATE TABLE IF NOT EXISTS Users (" +
                "userId INT auto_increment PRIMARY KEY," +
                "name VARCHAR(100) NOT NULL," +
                "contact VARCHAR(15) NOT NULL"+
                ");";

        String createBorrowedTable="CREATE TABLE IF NOT EXISTS BorrowedBooks (" +
                "issueId INT auto_increment PRIMARY KEY," +
                "userId INT," +
                "bookId INT," +
                "borrowDate DATE NOT NULL," +
                "returnDate DATE," +
                "FOREIGN KEY (userId) REFERENCES Users(userId)," +
                "FOREIGN KEY (bookId) REFERENCES Books(bookId)" +
                ");";

        Statement stmt=connection.createStatement();
        stmt.execute(createBooksTable);
        stmt.execute(createUsersTable);
        stmt.execute(createBorrowedTable);
        stmt.close();
        System.out.println("Tables checked/created successfully.");
    }

    
    private static void addbook(Connection connection, Scanner sc) throws SQLException{

        System.out.println("Enter Book Title: ");
        String title=sc.nextLine();
        System.out.println("Enter Book Author: ");
        String author=sc.nextLine();
        System.out.println("Enter Book Publisher: ");
        String publisher=sc.nextLine();
        System.out.println("Enter Book Quantity: ");
        int quantity=sc.nextInt();
        String query="INSERT INTO Books (title, author, publisher, quantity) VALUES (?,?,?,?)";  
        PreparedStatement pstmt=connection.prepareStatement(query);
        pstmt.setString(1,title);
        pstmt.setString(2,author);
        pstmt.setString(3,publisher);
        pstmt.setInt(4,quantity);
        int rows=pstmt.executeUpdate();
        if(rows>0){
            System.out.println("Book added successfully.");
        }else{
            System.out.println("Failed to add book.");
        }
        pstmt.close();

    }

    private static void viewBooks(Connection connection) throws SQLException{

        Statement stmt=connection.createStatement();
        String query="SELECT * FROM Books";
        ResultSet rs=stmt.executeQuery(query);
        while(rs.next()){
            System.err.printf("ID: %d, Title: %s, Author: %s, Publisher: %s, Quantity: %d\n",
                rs.getInt("bookid"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getString("publisher"),
                rs.getInt("quantity"));
        }
        rs.close();
        stmt.close();
        
    }

    private static void addUser(Connection connection, Scanner sc) throws SQLException{

        System.out.println("Enter User Name: ");
        String name=sc.nextLine();
        System.out.println("Enter User Contact: ");
        String contact=sc.nextLine();
        String query="INSERT INTO Users (name,contact) VALUES(?,?)";
        PreparedStatement pstmt=connection.prepareStatement(query);
        pstmt.setString(1, name);
        pstmt.setString(2, contact);
        int rows =pstmt.executeUpdate();
        if(rows>0){
        System.out.println("User added successfully.");
        }else{
            System.out.println("Failed to add user.");
        }
        pstmt.close();

    }
    
    private static void viewUsers(Connection connection) throws SQLException{

        Statement stmt=connection.createStatement();
        String query="SELECT * FROM Users";
        ResultSet rs=stmt.executeQuery(query);
        while(rs.next()){
            System.out.printf("ID: %d, Name: %s, Contact:%s \n",
            rs.getInt("userId"),
            rs.getString("name"),
            rs.getString("contact"));
        }
        rs.close();
        stmt.close();

    }

    private static void deleteUser(Connection connection, Scanner sc) throws SQLException{

        System.out.println("Enter User ID to delete:");
        int userId=sc.nextInt();
        String query="DELETE FROM Users WHERE userId=?";
        PreparedStatement pstmt=connection.prepareStatement(query);
        pstmt.setInt(1,userId);
        int rows=pstmt.executeUpdate();
        if(rows>0){
            System.out.println("User deleted successfully.");
        }else{
            System.out.println("Failed to delete user.");
        }
        pstmt.close();

    }

    private static void updateUser(Connection connection, Scanner sc) throws SQLException{

        System.out.println("Enter User ID to update:");
        int userId=sc.nextInt();
        sc.nextLine();
        System.out.println("Enter new Name:");
        String name=sc.nextLine();
        System.out.println("Enter new Contact:");
        String contact=sc.nextLine();
        String query="UPDATE Users SET name=?, contact=? WHERE userID=?";
        PreparedStatement pstmt=connection.prepareStatement(query);
        pstmt.setString(1,name);
        pstmt.setString(2,contact);
        pstmt.setInt(3,userId);
        int rows=pstmt.executeUpdate();
        if(rows>0){
            System.out.println("User updated successfully.");
        }else{
            System.out.println("Failed to update user.");
        }
        pstmt.close();

    }

    private static void borrowBook(Connection connection, Scanner sc){
        
        System.out.println("Enter USer ID:");
        int userID=sc.nextInt();
        System.out.println("Enter Book ID:");
        int bookID=sc.nextInt();
        sc.nextLine();
        System.out.println("Enter Borrow Date (YYYY-MM-DD):");
        String borrowDate=sc.nextLine();
        String query="INSERT INTO BorrowedBooks (userId , bookId, borrowDate) VALUES (?,?,?)";

        try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, userID);
            pstmt.setInt(2, bookID);
            pstmt.setDate(3, Date.valueOf(borrowDate)); // may throw IllegalArgumentException
            int rows = pstmt.executeUpdate();
            if(rows > 0) {

            System.out.println("Book borrowed successfully.");
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
            if (rs.next()) {
            int issueId = rs.getInt(1);
            System.out.println("Book issued successfully! Save Issue ID for future reference: " + issueId);
            }
            }

            } else {
                System.out.println("Failed to borrow book.");
            }

        } catch (IllegalArgumentException e) {
        System.out.println("Invalid date format. Use YYYY-MM-DD.");
        } catch (SQLException e) {
        System.out.println("Database error: " + e.getMessage());
        }

    }

    private static void returnBook(Connection connection, Scanner sc) throws SQLException {

        System.out.println("Enter Issue ID:");
        int issueId =sc.nextInt();
        sc.nextLine();
        System.out.println("Enter Return Date (YYYY-MM-DD):");
        String returnDate =sc.nextLine();
        String query="UPDATE BorrowedBooks SET returnDate=? WHERE issueId=?";
        PreparedStatement pstmt=connection.prepareStatement(query);
        pstmt.setDate(1,Date.valueOf(returnDate));
        pstmt.setInt(2,issueId);
        int rows=pstmt.executeUpdate();
        if(rows>0){
            System.out.println("Book returned successfully.");
        }else{
            System.out.println("Failed to return book.");
        }
        pstmt.close();

    }

    private static void viewBorrowedBooks(Connection connection, Scanner sc) throws SQLException {

            System.out.println("Enter UserId:");
            int userId=sc.nextInt();
            String query ="SELECT b.userId as userId, bk.bookId as bookId, bk.title as title, b.borrowDate as borrowDate " +
                          "FROM BorrowedBooks b " +
                          "JOIN Books bk ON b.bookId = bk.bookId " +
                          "WHERE b.userId=? AND b.returnDate IS NULL";
            PreparedStatement pstmt=connection.prepareStatement(query);
            pstmt.setInt(1,userId);
            ResultSet rs=pstmt.executeQuery();
            while(rs.next()){
                System.out.printf("UserId ID: %d, Book ID: %d, Title: %s, Borrow Date: %s\n",
                rs.getInt("userId"),
                rs.getInt("bookId"),
                rs.getString("title"),
                rs.getDate("borrowDate").toString());
            }
            rs.close();
            pstmt.close();

    }

    private static void bookDetails(Connection connection, Scanner sc) throws SQLException {
        
        System.out.println("Enter Book ID:");
        int bookId=sc.nextInt();
        String query="SELECT * FROM Books WHERE bookId=?";
        PreparedStatement pstmt=connection.prepareStatement(query);
        pstmt.setInt(1,bookId);
        ResultSet rs=pstmt.executeQuery();
        if(rs.next()){
            System.out.printf("ID: %d, Title: %s, Author: %s, Publisher: %s, Quantity: %d\n",
            rs.getInt("bookId"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getString("publisher"),
            rs.getInt("quantity"));
        }else{
            System.out.println("Book not found.");
        }
        rs.close();
        pstmt.close();

    }
    

}