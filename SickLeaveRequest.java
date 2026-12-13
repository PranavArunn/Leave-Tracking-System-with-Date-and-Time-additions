import java.time.LocalDate;

public class SickLeaveRequest extends LeaveRequest {
    private boolean medicalCertificateProvided;

    public SickLeaveRequest(Employee employee, LocalDate startDate, LocalDate endDate, String reason) {
        super(employee, startDate, endDate, reason);
    }

    @Override
    public String getLeaveType() { return "Sick"; }

    public boolean isMedicalCertificateProvided() { return medicalCertificateProvided; }
    public void setMedicalCertificateProvided(boolean provided) { medicalCertificateProvided = provided; }
}

