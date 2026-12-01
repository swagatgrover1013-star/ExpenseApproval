
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.*;
import java.util.*;

public class DatabaseManager {
    // Connection details are read from db.properties (not committed to git).
    // Copy db.properties.example to db.properties and fill in your MySQL password.
    private static final String URL;
    private static final String USER;
    private static final String PASS;

    static {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Could not read db.properties. Copy db.properties.example to db.properties "
                    + "and set your MySQL password.", e);
        }
        URL = p.getProperty("db.url", "jdbc:mysql://localhost:3306/expense_db");
        USER = p.getProperty("db.user", "root");
        PASS = p.getProperty("db.password", "");
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

 
    public void execute(String sql, Object... values) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
            ps.executeUpdate();
            System.out.println("Saved successfully.");
        }
    }

  
    public List<Department> getDepartments() throws SQLException {
        List<Department> list = new ArrayList<>();
        try (Connection conn = getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM departments")) {
            while (rs.next())
                list.add(new Department(rs.getInt("dept_id"), rs.getString("dept_name"), rs.getDouble("budget")));
        }
        return list;
    }

    public List<Employee> getEmployees() throws SQLException {
        List<Employee> list = new ArrayList<>();
        try (Connection conn = getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM employees")) {
            while (rs.next())
                list.add(new Employee(rs.getInt("emp_id"), rs.getString("emp_name"), rs.getInt("dept_id"), rs.getString("role")));
        }
        return list;
    }

    public Map<String, Double> getCategoryLimits() throws SQLException {
        Map<String, Double> map = new HashMap<>();
        try (Connection conn = getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM categories")) {
            while (rs.next())
                map.put(rs.getString("category_name").toLowerCase(), rs.getDouble("approval_limit"));
        }
        return map;
    }

    public List<Expense> getExpenses() throws SQLException {
        List<Expense> list = new ArrayList<>();
        try (Connection conn = getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM expenses")) {
            while (rs.next())
                list.add(new Expense(rs.getInt("expense_id"), rs.getInt("emp_id"), rs.getInt("dept_id"),
                        rs.getString("category"), rs.getDouble("amount"), rs.getString("justification"),
                        rs.getDate("submit_date").toLocalDate(), rs.getString("document_ref"), rs.getString("status")));
        }
        return list;
    }

    public void printDecisions(int expenseId) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM decisions WHERE expense_id = ?")) {
            ps.setInt(1, expenseId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                System.out.println(rs.getString("old_status") + " -> " + rs.getString("new_status")
                        + " | By: " + rs.getString("decided_by") + " | " + rs.getString("remarks"));
        }
    }

    // ---------- TRANSACTION 1: save expense + its first decision record ----------
    public void submitExpense(Expense e) throws SQLException {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO expenses (emp_id, dept_id, category, amount, justification, submit_date, document_ref) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, e.getEmpId());
                ps.setInt(2, e.getDeptId());
                ps.setString(3, e.getCategory());
                ps.setDouble(4, e.getAmount());
                ps.setString(5, e.getJustification());
                ps.setDate(6, java.sql.Date.valueOf(e.getDate()));
                ps.setString(7, e.getDocumentRef());
                ps.executeUpdate();

                ResultSet keys = ps.getGeneratedKeys();
                keys.next();
                int newId = keys.getInt(1);

                logDecision(conn, newId, "NEW", "SUBMITTED", "Emp " + e.getEmpId(), "New request");
                conn.commit();
                System.out.println("Expense submitted with ID: " + newId);
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    // ---------- TRANSACTION 2: change status + save decision record ----------
    public void updateStatus(int id, String oldStatus, String newStatus, String by, String remarks) throws SQLException {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                PreparedStatement ps = conn.prepareStatement("UPDATE expenses SET status = ? WHERE expense_id = ?");
                ps.setString(1, newStatus);
                ps.setInt(2, id);
                ps.executeUpdate();

                logDecision(conn, id, oldStatus, newStatus, by, remarks);
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    private void logDecision(Connection conn, int id, String from, String to, String by, String remarks) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO decisions (expense_id, old_status, new_status, decided_by, remarks) VALUES (?, ?, ?, ?, ?)");
        ps.setInt(1, id);
        ps.setString(2, from);
        ps.setString(3, to);
        ps.setString(4, by);
        ps.setString(5, remarks);
        ps.executeUpdate();
    }
}