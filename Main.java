import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        LeaveTrackingSystem system = new LeaveTrackingSystem();

        // UPDATED: sample data is added only on the first run
        if (system.hasNoEmployees()) {
            runDemo(system);
        } else {
            System.out.println("Loaded saved data.");
            system.displayAllRequests();
            System.out.println("Pending in queue: " + system.getPendingRequestCount());
        }
        system.backup();
    }

    private static void runDemo(LeaveTrackingSystem system) {
        Employee asha = new Employee(101, "Asha", "Engineering");
        Employee ravi = new Employee(102, "Ravi", "HR");
        Employee mina = new Employee(103, "Mina", "Finance");
        asha.setTimeZone("Asia/Kolkata");
        ravi.setTimeZone("Europe/London");
        mina.setTimeZone("America/New_York");
        system.addEmployee(asha);
        system.addEmployee(ravi);
        system.addEmployee(mina);

        system.submitLeaveRequest(new SickLeaveRequest(asha, LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 15), "Flu"));
        system.submitLeaveRequest(new VacationLeaveRequest(ravi, LocalDate.of(2026, 12, 22), LocalDate.of(2026, 12, 31), "Holiday trip"));
        system.submitLeaveRequest(new MaternityLeaveRequest(mina, LocalDate.of(2027, 1, 5), LocalDate.of(2027, 4, 5), "Maternity"));
        system.submitLeaveRequest(new VacationLeaveRequest(asha, LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 5), "Family event"));

        system.displayAllRequests();
        System.out.println("\nLeave types in use: " + system.getLeaveTypes());
        System.out.println("Pending departments: " + system.getDepartmentsWithPendingRequests());
        System.out.println("HR has pending? " + system.hasPendingRequests("HR"));

        System.out.println("\n--- Processing queue (first in, first out) ---");
        System.out.println("Processed: " + system.processNextRequest(true, "Manager"));
        System.out.println("Processed: " + system.processNextRequest(false, "Manager"));
        System.out.println("Pending in queue: " + system.getPendingRequestCount());
        System.out.println("HR has pending? " + system.hasPendingRequests("HR"));

        System.out.println();
        system.displayEmployeeLeaves(101);

        LeaveRequest found = asha.getLeaveRequestById(1);
        if (found != null) {
            System.out.println("\nStatus history of request #1:");
            for (LeaveRequest.StatusChange change : found.getStatusHistory()) {
                System.out.println("  " + change);
            }
        }

        System.out.println("\n--- Date and time features ---");
        if (found != null) {
            System.out.println("Created: " + found.getCreationTimestamp());
            System.out.println("Decided (London): " + system.getLocalApprovalTime(found, "Europe/London"));
            System.out.println("Calendar days: " + found.getLeaveDuration());
            System.out.println("Days until expiry (90-day window): "
                    + LeaveCalculator.daysUntilExpiration(found.getStartDate(), 90));
        }
        system.displayUsageReport(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        LocalDate start = DateParser.parse("2027-03-10");
        LocalDate end = DateParser.parse("03/05/2027");
        DateParser.parse("02/30/2027"); // impossible date
        try {
            system.submitLeaveRequest(new VacationLeaveRequest(ravi, start, end, "Wrong order"));
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        System.out.println("\nRemoving Mina: " + system.removeEmployee(103));
        System.out.println("Lookup 103 after removal: " + system.getEmployeeById(103));
        System.out.println("Pending in queue: " + system.getPendingRequestCount());
    }
}