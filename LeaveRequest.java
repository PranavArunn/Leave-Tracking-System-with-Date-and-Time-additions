import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class LeaveRequest implements Approvable {
    private static int nextId = 1;

    private int requestId;
    private Employee employee;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private String status = "Pending";

    // Timestamps are stored in UTC
    private ZonedDateTime createdAt = ZonedDateTime.now(ZoneOffset.UTC);
    private ZonedDateTime approvalTimestamp; // set on approval or rejection

    // NEW: list keeps the ordered history of status changes
    private ArrayList<StatusChange> statusHistory = new ArrayList<>();

    public LeaveRequest(Employee employee, LocalDate startDate, LocalDate endDate, String reason) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start and end dates are required");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date " + endDate + " is before start date " + startDate);
        }
        this.requestId = nextId++;
        this.employee = employee;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
    }

    // Inner class (from the advanced OOP part)
    public class StatusChange {
        private String oldStatus;
        private String newStatus;
        private String changedBy;
        private ZonedDateTime changedOn = ZonedDateTime.now(ZoneOffset.UTC);

        // UPDATED: rebuilds a change from its saved "old|new|by|time" form
        private StatusChange(String record) {
            String[] p = record.split("\\|", 4);
            oldStatus = p[0];
            newStatus = p[1];
            changedBy = p[2];
            changedOn = ZonedDateTime.parse(p[3]);
        }

        String toRecord() {
            return oldStatus + "|" + newStatus + "|" + changedBy.replace('|', ' ') + "|" + changedOn;
        }

        public StatusChange(String oldStatus, String newStatus, String changedBy) {
            this.oldStatus = oldStatus;
            this.newStatus = newStatus;
            this.changedBy = changedBy;
        }

        @Override
        public String toString() {
            return oldStatus + " -> " + newStatus + " by " + changedBy + " on "
                    + LeaveRequestFormatter.formatTimestamp(changedOn, employee.getTimeZone());
        }
    }

    // UPDATED: restores a saved request
    void restore(int id, String savedStatus, ZonedDateTime created,
                 ZonedDateTime decided, List<String> history) {
        requestId = id;
        status = savedStatus;
        createdAt = created;
        approvalTimestamp = decided;
        for (String record : history) {
            statusHistory.add(new StatusChange(record));
        }
        reserveId(id);
    }

    // UPDATED: new requests never reuse a saved ID
    static void reserveId(int usedId) {
        nextId = Math.max(nextId, usedId + 1);
    }

    private void changeStatus(String newStatus, String changedBy) {
        if (!isPending()) return; // a request is decided only once
        statusHistory.add(new StatusChange(status, newStatus, changedBy));
        status = newStatus;
        approvalTimestamp = ZonedDateTime.now(ZoneOffset.UTC);
    }

    @Override
    public void approve(String approver) { changeStatus("Approved", approver); }

    @Override
    public void reject(String approver) { changeStatus("Rejected", approver); }

    @Override
    public boolean isPending() { return status.equals("Pending"); }

    public String getLeaveType() { return "General"; } // overridden by subclasses

    // Calendar days, counting both the start and end date
    public int getLeaveDuration() {
        return (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    public int getBusinessDays() {
        return LeaveCalculator.calculateBusinessDays(startDate, endDate);
    }

    // Creation time in the employee's own time zone
    public String getCreationTimestamp() {
        return LeaveRequestFormatter.formatTimestamp(createdAt, employee.getTimeZone());
    }

    public ZonedDateTime getCreatedAt() { return createdAt; }
    public ZonedDateTime getApprovalTimestamp() { return approvalTimestamp; }
    public String getReason() { return reason; }
    public int getRequestId() { return requestId; }
    public Employee getEmployee() { return employee; }
    public String getStatus() { return status; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public ArrayList<StatusChange> getStatusHistory() { return statusHistory; }

    @Override
    public String toString() {
        return "Request #" + requestId + " [" + getLeaveType() + "] " + employee.getName()
                + " (" + employee.getDepartment() + ") "
                + LeaveRequestFormatter.formatForDisplay(startDate) + " to "
                + LeaveRequestFormatter.formatForDisplay(endDate)
                + " (" + getBusinessDays() + " business days) - " + status + " - " + reason;
    }
}
