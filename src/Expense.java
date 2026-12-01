

import java.time.LocalDate;

public class Expense {
    private int id, empId, deptId;
    private String category, justification, documentRef, status;
    private double amount;
    private LocalDate date;

    public Expense(int id, int empId, int deptId, String category, double amount,
                   String justification, LocalDate date, String documentRef, String status) {
        this.id = id;
        this.empId = empId;
        this.deptId = deptId;
        this.category = category;
        this.amount = amount;
        this.justification = justification;
        this.date = date;
        this.documentRef = documentRef;
        this.status = status;
    }

    public int getId() { return id; }
    public int getEmpId() { return empId; }
    public int getDeptId() { return deptId; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getJustification() { return justification; }
    public LocalDate getDate() { return date; }
    public String getDocumentRef() { return documentRef; }
    public String getStatus() { return status; }

    public boolean isPending() { return status.equals("SUBMITTED") || status.equals("REVIEWED"); }
    public boolean isApproved() { return status.equals("APPROVED") || status.equals("PAID"); }

    @Override
    public String toString() {
        return id + " | Emp " + empId + " | Dept " + deptId + " | " + category + " | ₹" + amount
                + " | " + date + " | Bill " + documentRef + " | " + status;
    }
}