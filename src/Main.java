
import java.time.LocalDate;
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);

    static String text(String msg) { System.out.print(msg); return sc.nextLine(); }
    static int num(String msg) { return Integer.parseInt(text(msg)); }
    static double amt(String msg) { return Double.parseDouble(text(msg)); }

    public static void main(String[] args) {
        ExpenseService service = new ExpenseService();
        System.out.println("=== JAVA-P075: Department Expense Approval Workflow ===");

        while (true) {
            System.out.println("\n1. Register Department\n2. Register Employee\n3. Register Expense Category"
                    + "\n4. View All Data\n5. Submit Expense\n6. Review / Approve / Reject / Pay"
                    + "\n7. View Decision History\n8. Reports\n0. Exit");
            try {
                int choice = num("Select option: ");
                if (choice == 0) break;

                switch (choice) {
                    case 1 -> service.addDepartment(text("Department name: "), amt("Budget: "));
                    case 2 -> service.addEmployee(text("Employee name: "), num("Department ID: "),
                            text("Role (EMPLOYEE/MANAGER/FINANCE): ").toUpperCase());
                    case 3 -> service.addCategory(text("Category name: "), amt("Limit per request: "));
                    case 4 -> {
                        service.refresh();
                        service.departments.forEach(System.out::println);
                        service.employees.forEach(System.out::println);
                        service.categoryLimits.forEach((k, v) -> System.out.println(k + " limit: ₹" + v));
                        service.expenses.forEach(System.out::println);
                    }
                    case 5 -> service.submitExpense(num("Employee ID: "), text("Category: "), amt("Amount: "),
                            text("Justification: "), LocalDate.parse(text("Date (YYYY-MM-DD): ")),
                            text("Bill / Document no.: "));
                    case 6 -> {
                        service.changeStatus(num("Expense ID: "), text("New status (REVIEWED/APPROVED/REJECTED/PAID): ").toUpperCase(),
                                num("Your Employee ID: "), text("Remarks: "));
                        System.out.println("Status updated.");
                    }
                    case 7 -> service.printDecisions(num("Expense ID: "));
                    case 8 -> {
                        service.refresh();
                        System.out.println("\n--- BUDGET REPORT ---");
                        for (Department d : service.departments)
                            System.out.println(d.getName() + " | Approved: ₹" + service.approvedAmount(d.getId())
                                    + " | Pending: ₹" + service.pendingAmount(d.getId())
                                    + " | Remaining: ₹" + service.remainingBudget(d.getId()));
                        System.out.println("\n--- PENDING APPROVALS ---");
                        service.pendingExpenses().forEach(System.out::println);
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}