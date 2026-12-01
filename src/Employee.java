

public class Employee {
    private int id;
    private String name;
    private int deptId;
    private String role; // EMPLOYEE, MANAGER, FINANCE

    public Employee(int id, String name, int deptId, String role) {
        this.id = id;
        this.name = name;
        this.deptId = deptId;
        this.role = role;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getDeptId() { return deptId; }
    public String getRole() { return role; }

    @Override
    public String toString() {
        return id + " | " + name + " | Dept " + deptId + " | " + role;
    }
}