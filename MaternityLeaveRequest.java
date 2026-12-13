import java.time.LocalDate;

public class MaternityLeaveRequest extends LeaveRequest {
    public MaternityLeaveRequest(Employee employee, LocalDate startDate, LocalDate endDate, String reason) {
        super(employee, startDate, endDate, reason);
    }

    @Override
    public String getLeaveType() { return "Maternity"; }
}
