import java.time.LocalDate;

public class VacationLeaveRequest extends LeaveRequest {
    public VacationLeaveRequest(Employee employee, LocalDate startDate, LocalDate endDate, String reason) {
        super(employee, startDate, endDate, reason);
    }

    @Override
    public String getLeaveType() { return "Vacation"; }

    // UPDATED: approving vacation deducts business days from the balance
    @Override
    public void approve(String approver) {
        if (!isPending()) return;
        int days = getBusinessDays();
        int balance = getEmployee().getLeaveBalance();
        if (days > balance) {
            reject("System (insufficient balance)");
            return;
        }
        super.approve(approver);
        getEmployee().setLeaveBalance(balance - days);
    }
}
