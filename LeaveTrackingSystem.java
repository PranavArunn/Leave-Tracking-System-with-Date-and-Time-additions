import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class LeaveTrackingSystem {
    // NEW: maps for quick lookup
    private HashMap<Integer, Employee> employeeById = new HashMap<>();
    private HashMap<Integer, LeaveRequest> requestById = new HashMap<>();

    // NEW: list for ordered access
    private ArrayList<LeaveRequest> allRequests = new ArrayList<>();

    // NEW: sets for unique collections
    private HashSet<String> leaveTypes = new HashSet<>();
    private HashSet<String> departmentsWithPendingRequests = new HashSet<>();

    // NEW: queue for processing (first-in, first-out)
    private LeaveApprovalSystem approvalSystem = new LeaveApprovalSystem();

    // UPDATED: saving and loading
    private final FileManager fileManager = new FileManager();

    public LeaveTrackingSystem() {
        LeaveCalculator.loadHolidays("holidays.txt");
        fileManager.initializeFileStructure();
        fileManager.loadEmployeeData(employeeById);
        for (LeaveRequest request : fileManager.loadLeaveRequests(employeeById)) {
            register(request);
        }
        updateDepartmentsWithPendingRequests();
    }

    private void register(LeaveRequest request) {
        request.getEmployee().addLeaveRequest(request);  // employee's own ArrayList
        allRequests.add(request);                        // ordered list of everything
        requestById.put(request.getRequestId(), request);// fast lookup by id
        leaveTypes.add(request.getLeaveType());          // unique leave types
        if (request.isPending()) {
            approvalSystem.addPendingRequest(request);   // waiting line
        }
    }

    public boolean hasNoEmployees() {
        return employeeById.isEmpty();
    }

    public void backup() {
        fileManager.backupData();
    }

    // ---------- Employees (HashMap) ----------
    public boolean addEmployee(Employee employee) {
        if (employeeById.containsKey(employee.getEmployeeId())) {
            return false; // ID already used
        }
        employeeById.put(employee.getEmployeeId(), employee);
        fileManager.saveEmployeeData(employeeById);
        return true;
    }

    public Employee getEmployeeById(int employeeId) {
        return employeeById.get(employeeId);
    }

    // Keeps ALL collections consistent when an employee leaves
    public boolean removeEmployee(int employeeId) {
        Employee employee = employeeById.get(employeeId);
        if (employee == null) {
            return false;
        }
        employeeById.remove(employeeId);
        for (LeaveRequest request : employee.getLeaveHistory()) {
            requestById.remove(request.getRequestId());
            fileManager.deleteLeaveRequest(String.valueOf(request.getRequestId()));
        }
        allRequests.removeIf(r -> r.getEmployee() == employee);
        approvalSystem.removeRequestsOf(employee);
        fileManager.saveEmployeeData(employeeById);
        updateDepartmentsWithPendingRequests();
        return true;
    }

    // ---------- Requests (list + map + set + queue) ----------
    public boolean submitLeaveRequest(LeaveRequest request) {
        Employee employee = request.getEmployee();
        if (employeeById.get(employee.getEmployeeId()) != employee
                || requestById.containsKey(request.getRequestId())) {
            return false; // unknown employee or already submitted
        }
        register(request);
        fileManager.saveLeaveRequest(request);
        updateDepartmentsWithPendingRequests();
        return true;
    }

    public LeaveRequest getRequestById(int requestId) {
        return requestById.get(requestId);
    }

    // Processes the oldest pending request
    public LeaveRequest processNextRequest(boolean approve, String approver) {
        LeaveRequest request = approvalSystem.getNextPendingRequest();
        if (request == null) {
            return null;
        }
        if (approve) {
            request.approve(approver);
        } else {
            request.reject(approver);
        }
        fileManager.saveLeaveRequest(request);
        fileManager.saveEmployeeData(employeeById); // balance may have changed
        updateDepartmentsWithPendingRequests();
        return request;
    }

    // ---------- Departments with pending requests (HashSet) ----------
    public void updateDepartmentsWithPendingRequests() {
        departmentsWithPendingRequests.clear();
        for (LeaveRequest request : allRequests) {
            if (request.getStatus().equals("Pending")) {
                departmentsWithPendingRequests.add(request.getEmployee().getDepartment());
            }
        }
    }

    public boolean hasPendingRequests(String department) {
        return departmentsWithPendingRequests.contains(department);
    }

    // ---------- Reports ----------
    public void displayAllRequests() {
        System.out.println("All requests (in order submitted):");
        for (LeaveRequest request : allRequests) {
            System.out.println("  " + request);
        }
    }

    public void displayEmployeeLeaves(int employeeId) {
        Employee employee = employeeById.get(employeeId);
        if (employee == null) {
            System.out.println("Employee " + employeeId + " not found.");
            return;
        }
        employee.displayLeaveHistory();
    }

    // Approval/rejection time converted to any time zone
    public String getLocalApprovalTime(LeaveRequest request, String timeZone) {
        if (request.getApprovalTimestamp() == null) {
            return "Not processed yet";
        }
        return LeaveRequestFormatter.formatTimestamp(request.getApprovalTimestamp(), ZoneId.of(timeZone));
    }

    // Approved leave that falls inside the period (only the overlapping business days count)
    public void displayUsageReport(LocalDate from, LocalDate to) {
        System.out.println("Approved leave from " + LeaveRequestFormatter.formatForReport(from)
                + " to " + LeaveRequestFormatter.formatForReport(to) + ":");
        int total = 0;
        for (LeaveRequest request : allRequests) {
            if (!request.getStatus().equals("Approved")) continue;
            LocalDate start = request.getStartDate().isAfter(from) ? request.getStartDate() : from;
            LocalDate end = request.getEndDate().isBefore(to) ? request.getEndDate() : to;
            if (start.isAfter(end)) continue;
            int days = LeaveCalculator.calculateBusinessDays(start, end);
            total += days;
            System.out.println("  " + request.getEmployee().getName() + " [" + request.getLeaveType()
                    + "]: " + days + " business days");
        }
        System.out.println("  Total: " + total);
    }

    public HashSet<String> getLeaveTypes() { return leaveTypes; }
    public HashSet<String> getDepartmentsWithPendingRequests() { return departmentsWithPendingRequests; }
    public int getPendingRequestCount() { return approvalSystem.getPendingRequestCount(); }
}
