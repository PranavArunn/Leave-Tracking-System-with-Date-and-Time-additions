import java.time.ZoneId;
import java.util.ArrayList;

public class Employee {
    private int employeeId;
    private String name;
    private String department;
    private String email;
    public static final int DEFAULT_LEAVE_BALANCE = 20; // UPDATED: vacation business days
    private int leaveBalance = DEFAULT_LEAVE_BALANCE;
    private ZoneId timeZone = ZoneId.of("UTC");

    // NEW: ArrayList stores the leave requests of each employee
    private ArrayList<LeaveRequest> leaveHistory = new ArrayList<>();

    public Employee(int employeeId, String name, String department) {
        this(employeeId, name, department, "");
    }

    public Employee(int employeeId, String name, String department, String email) {
        this.email = email;
        this.employeeId = employeeId;
        this.name = name;
        this.department = department;
    }

    // NEW
    public void addLeaveRequest(LeaveRequest request) {
        leaveHistory.add(request);
    }

    // NEW
    public ArrayList<LeaveRequest> getLeaveHistory() {
        return leaveHistory;
    }

    // NEW: search by id
    public LeaveRequest getLeaveRequestById(int requestId) {
        for (LeaveRequest request : leaveHistory) {
            if (request.getRequestId() == requestId) {
                return request;
            }
        }
        return null; // Request not found
    }

    // NEW: display all leave requests for this employee
    public void displayLeaveHistory() {
        System.out.println("Leave history for " + name + ":");
        if (leaveHistory.isEmpty()) {
            System.out.println("  (no requests)");
            return;
        }
        for (LeaveRequest request : leaveHistory) {
            System.out.println("  " + request);
        }
    }

    public String getEmail() { return email; }
    public int getLeaveBalance() { return leaveBalance; }
    public void setLeaveBalance(int leaveBalance) { this.leaveBalance = leaveBalance; }
    public ZoneId getTimeZone() { return timeZone; }
    public void setTimeZone(String zone) { this.timeZone = ZoneId.of(zone); }
    public int getEmployeeId() { return employeeId; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
}
