import java.util.LinkedList;
import java.util.Queue;

// NEW: queue processes requests first-in, first-out
public class LeaveApprovalSystem {
    private Queue<LeaveRequest> pendingRequests = new LinkedList<>();

    public void addPendingRequest(LeaveRequest request) {
        pendingRequests.add(request);
    }

    public LeaveRequest getNextPendingRequest() {
        return pendingRequests.poll(); // retrieves and removes the head
    }

    public int getPendingRequestCount() {
        return pendingRequests.size();
    }

    public boolean hasPendingRequests() {
        return !pendingRequests.isEmpty();
    }

    // Used to keep the queue consistent when an employee is removed
    public void removeRequestsOf(Employee employee) {
        pendingRequests.removeIf(r -> r.getEmployee() == employee);
    }
}
