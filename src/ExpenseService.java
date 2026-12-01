import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;


public class ExpenseService {
    private final DatabaseManager db = new DatabaseManager();

    public List<Department> departments = new ArrayList<>();
    public List<Employee> employees = new ArrayList<>();
    public List<Expense> expenses = new ArrayList<>();
    public Map<String, Double> categoryLimits = new HashMap<>();

    // Which status can come after which
    private static final Map<String, List<String>> FLOW = new HashMap<>();
    static {
        FLOW.put("SUBMITTED", List.of("REVIEWED", "REJECTED"));
        FLOW.put("REVIEWED", List.of("APPROVED", "REJECTED"));
        FLOW.put("APPROVED", List.of("PAID"));
        FLOW.put("REJECTED", List.of());
        FLOW.put("PAID", List.of());
    }

    // Reload all data from MySQL
    public void refresh() throws SQLException {
        departments = db.getDepartments();
        employees = db.getEmployees();
        expenses = db.getExpenses();
        categoryLimits = db.getCategoryLimits();
    }

    // ---------- 1. Registration ----------
    public void addDepartment(String name, double budget) throws SQLException {
        db.execute("INSERT INTO departments (dept_name, budget) VALUES (?, ?)", name, budget);
    }

    public void addEmployee(String name, int deptId, String role) throws SQLException {
        db.execute("INSERT INTO employees (emp_name, dept_id, role) VALUES (?, ?, ?)", name, deptId, role);
    }

    public void addCategory(String name, double limit) throws SQLException {
        db.execute("INSERT INTO categories (category_name, approval_limit) VALUES (?, ?)", name, limit);
    }

    // ---------- 2 & 3. Submit with validation ----------
    public void submitExpense(int empId, String category, double amount, String reason, LocalDate date, String bill)
            throws Exception {
        refresh();
        Employee emp = findEmployee(empId);

        Double limit = categoryLimits.get(category.toLowerCase());
        if (limit == null)
            throw new InvalidExpenseException("Category not found: " + category);
        if (amount <= 0 || amount > limit)
            throw new InvalidExpenseException("Amount must be between 1 and the " + category + " limit of ₹" + limit);

        boolean duplicate = expenses.stream()
                .anyMatch(e -> e.getDocumentRef().equalsIgnoreCase(bill) && !e.getStatus().equals("REJECTED"));
        if (duplicate)
            throw new DuplicateExpenseException("Bill " + bill + " has already been submitted.");

        double available = remainingBudget(emp.getDeptId()) - pendingAmount(emp.getDeptId());
        if (amount > available)
            throw new BudgetExceededException("Only ₹" + available + " is left in the department budget.");

        db.submitExpense(new Expense(0, empId, emp.getDeptId(), category, amount, reason, date, bill, "SUBMITTED"));
    }

    // ---------- 4. Move expense to next stage ----------
    public void changeStatus(int expenseId, String newStatus, int byEmpId, String remarks) throws Exception {
        refresh();
        Expense e = expenses.stream().filter(x -> x.getId() == expenseId).findFirst()
                .orElseThrow(() -> new InvalidExpenseException("Expense not found."));
        Employee by = findEmployee(byEmpId);

        if (!FLOW.get(e.getStatus()).contains(newStatus))
            throw new InvalidExpenseException("Cannot change " + e.getStatus() + " to " + newStatus);
        if (by.getRole().equals("EMPLOYEE") || by.getId() == e.getEmpId())
            throw new InvalidExpenseException("You are not allowed to do this.");
        if (newStatus.equals("PAID") && !by.getRole().equals("FINANCE"))
            throw new InvalidExpenseException("Only FINANCE can mark as PAID.");
        if (newStatus.equals("APPROVED") && e.getAmount() > remainingBudget(e.getDeptId()))
            throw new BudgetExceededException("Not enough budget to approve.");

        db.updateStatus(expenseId, e.getStatus(), newStatus, by.getName(), remarks);
    }

    public void printDecisions(int expenseId) throws SQLException {
        db.printDecisions(expenseId);
    }

    private Employee findEmployee(int id) throws InvalidExpenseException {
        return employees.stream().filter(e -> e.getId() == id).findFirst()
                .orElseThrow(() -> new InvalidExpenseException("Employee not found."));
    }

    // ---------- 5. Reports (Streams) ----------
    public double approvedAmount(int deptId) {
        return expenses.stream().filter(e -> e.getDeptId() == deptId && e.isApproved())
                .mapToDouble(Expense::getAmount).sum();
    }

    public double pendingAmount(int deptId) {
        return expenses.stream().filter(e -> e.getDeptId() == deptId && e.isPending())
                .mapToDouble(Expense::getAmount).sum();
    }

    public double remainingBudget(int deptId) {
        double budget = departments.stream().filter(d -> d.getId() == deptId)
                .mapToDouble(Department::getBudget).findFirst().orElse(0);
        return budget - approvedAmount(deptId);
    }

    public List<Expense> pendingExpenses() {
        return expenses.stream().filter(Expense::isPending)
                .sorted(Comparator.comparing(Expense::getDate))
                .collect(Collectors.toList());
    }
}