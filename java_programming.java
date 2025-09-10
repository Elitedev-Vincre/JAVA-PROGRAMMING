import java.util.*;

// Employee class
class Employee {
    protected String empId, name, dept, email;

    public Employee(String empId, String name, String dept, String email) {
        this.empId = empId;
        this.name = name;
        this.dept = dept;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name + " (" + dept + ")";
    }
}

// Manager class (inherits Employee)
class Manager extends Employee {
    double approvalLimit;

    public Manager(String empId, String name, String dept, String email, double approvalLimit) {
        super(empId, name, dept, email);
        this.approvalLimit = approvalLimit;
    }

    @Override
    public String toString() {
        return name + " (Manager, limit=" + approvalLimit + ")";
    }

    public boolean approve(Expense e) {
        if (e.amount <= approvalLimit) {
            e.status = "APPROVED";
            return true;
        } else {
            e.status = "REJECTED";
            return false;
        }
    }
}

// Expense class
class Expense {
    String expenseId, type, status;
    double amount;
    Employee requester;

    public Expense(String expenseId, String type, double amount, Employee requester) {
        this.expenseId = expenseId;
        this.type = type;
        this.amount = amount;
        this.requester = requester;
        this.status = "SUBMITTED";
    }

    @Override
    public String toString() {
        return expenseId + " (" + type + " = " + amount + ", " + status + ")";
    }
}

// Expense Service
class ExpenseService {
    List<Expense> expenses = new ArrayList<>();

    public void submit(Expense e) {
        expenses.add(e);
        System.out.println(e.requester.getName() + " submitted " + e.type + " = " + e.amount);
    }

    public void approveAll(Manager m) {
        System.out.println("\nManager Approval...");
        for (Expense e : expenses) {
            if (m.approve(e)) {
                System.out.println("Approved: " + e.expenseId + " (" + e.amount + ")");
            } else {
                System.out.println("Rejected: " + e.expenseId + " (" + e.amount + " > limit)");
            }
        }
    }

    public void reimburse() {
        System.out.println("\nReimbursement...");
        for (Expense e : expenses) {
            if (e.status.equals("APPROVED")) {
                System.out.println(e.requester.getName() + " reimbursed: " + e.amount);
            }
        }
    }

    public void printSummary() {
        System.out.println("\n--- Summary ---");
        Map<String, Double> totals = new HashMap<>();
        double companyTotal = 0;

        for (Expense e : expenses) {
            if (e.status.equals("APPROVED")) {
                totals.put(e.requester.getName(),
                        totals.getOrDefault(e.requester.getName(), 0.0) + e.amount);
                companyTotal += e.amount;
            }
        }

        for (String emp : totals.keySet()) {
            System.out.println(emp + " total = " + totals.get(emp));
        }
        System.out.println("Company total = " + companyTotal);
    }
}

// Main class
public class ExpenseAppMain {
    public static void main(String[] args) {
        System.out.println("=== Expense Management System ===\n");

        Employee e1 = new Employee("E101", "Alice", "IT", "alice@company.com");
        Employee e2 = new Employee("E102", "Bob", "Finance", "bob@company.com");
        Manager m1 = new Manager("M201", "Charlie", "Finance", "charlie@company.com", 5000);

        System.out.println("Employees:");
        System.out.println(e1);
        System.out.println(e2);
        System.out.println(m1);

        ExpenseService service = new ExpenseService();

        System.out.println("\nSubmitting Expenses...");
        service.submit(new Expense("EXP001", "Travel", 1200, e1));
        service.submit(new Expense("EXP002", "Meals", 300, e2));
        service.submit(new Expense("EXP003", "Travel", 6000, e1));

        service.approveAll(m1);
        service.reimburse();
        service.printSummary();
    }
}
