import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** All file and directory handling for the Leave Tracking System. */
public class FileManager {
    private final File dataDir = new File("leavetracker_data");
    private final File employeesDir = new File(dataDir, "employees");
    private final File requestsDir = new File(dataDir, "requests");
    private final File reportsDir = new File(dataDir, "reports");
    private final File backupsDir = new File(dataDir, "backups");
    private final File imagesDir = new File(dataDir, "images");
    private final File employeeDataFile = new File(employeesDir, "employees.csv");

    // ---------- Directories ----------
    public void initializeFileStructure() {
        File[] dirs = {dataDir, employeesDir, requestsDir, reportsDir, backupsDir, imagesDir};
        for (File dir : dirs) {
            if (!dir.exists() && !dir.mkdirs()) {
                System.out.println("Failed to create directory: " + dir.getPath());
            }
        }
    }

    // ---------- Employee data (character streams) ----------
    public void saveEmployeeData(Map<Integer, Employee> directory) {
        try (FileWriter writer = new FileWriter(employeeDataFile)) {
            writer.write("ID,Name,Department,Email,LeaveBalance,TimeZone\n");
            for (Employee e : directory.values()) {
                writer.write(e.getEmployeeId() + "," + clean(e.getName()) + ","
                        + clean(e.getDepartment()) + "," + clean(e.getEmail()) + ","
                        + e.getLeaveBalance() + "," + e.getTimeZone().getId() + "\n");
            }
        } catch (IOException ex) {
            System.out.println("Error saving employee data: " + ex.getMessage());
        }
    }

    public void loadEmployeeData(Map<Integer, Employee> directory) {
        if (!employeeDataFile.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(employeeDataFile))) {
            reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split(",", -1);
                if (p.length < 5) continue; // older files have no time zone
                int id = Integer.parseInt(p[0]);
                Employee e = new Employee(id, p[1], p[2], p[3]);
                e.setLeaveBalance(Integer.parseInt(p[4]));
                if (p.length > 5) e.setTimeZone(p[5]);
                directory.put(id, e);
            }
        } catch (IOException | NumberFormatException | java.time.DateTimeException ex) {
            System.out.println("Error loading employee data: " + ex.getMessage());
        }
    }

    // ---------- Profile images (byte streams) ----------
    public void saveEmployeeImage(Employee employee, File source) {
        if (!source.isFile()) {
            System.out.println("Image not found: " + source.getPath());
            return;
        }
        File target = new File(imagesDir, employee.getEmployeeId() + ".jpg");
        try (FileInputStream in = new FileInputStream(source);
             FileOutputStream out = new FileOutputStream(target)) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }
            System.out.println("Employee image saved");
        } catch (IOException ex) {
            System.out.println("Error saving image: " + ex.getMessage());
        }
    }

    /** Returns the image bytes, or an empty array if there is none. */
    public byte[] loadEmployeeImage(Employee employee) {
        File file = new File(imagesDir, employee.getEmployeeId() + ".jpg");
        if (!file.isFile()) return new byte[0];
        try (FileInputStream in = new FileInputStream(file)) {
            return in.readAllBytes();
        } catch (IOException ex) {
            System.out.println("Error loading image: " + ex.getMessage());
            return new byte[0];
        }
    }

    // ---------- Leave requests: CRUD ----------
    public void saveLeaveRequest(LeaveRequest request) {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("RequestID", String.valueOf(request.getRequestId()));
        data.put("EmployeeID", String.valueOf(request.getEmployee().getEmployeeId()));
        data.put("StartDate", LeaveRequestFormatter.formatForStorage(request.getStartDate()));
        data.put("EndDate", LeaveRequestFormatter.formatForStorage(request.getEndDate()));
        data.put("CreatedAt", request.getCreatedAt().toString()); // UTC
        data.put("DecidedAt", String.valueOf(request.getApprovalTimestamp()));
        data.put("Status", String.valueOf(request.getStatus()));
        data.put("Reason", String.valueOf(request.getReason()));
        data.put("Type", request.getLeaveType()); // UPDATED: keeps the real type
        if (request instanceof SickLeaveRequest) {
            SickLeaveRequest sick = (SickLeaveRequest) request;
            data.put("MedicalCertificate", String.valueOf(sick.isMedicalCertificateProvided()));
        }
        int n = 0;
        for (LeaveRequest.StatusChange change : request.getStatusHistory()) {
            data.put("History" + (++n), change.toRecord());
        }
        writeRequest(data.get("RequestID"), data);
    }

    // UPDATED: rebuilds every saved request, in ID order
    public List<LeaveRequest> loadLeaveRequests(Map<Integer, Employee> employees) {
        List<Integer> ids = new ArrayList<>();
        File[] files = requestsDir.listFiles((dir, name) -> name.matches("\\d+\\.txt"));
        if (files != null) {
            for (File file : files) {
                ids.add(Integer.parseInt(file.getName().replace(".txt", "")));
            }
        }
        Collections.sort(ids);

        List<LeaveRequest> requests = new ArrayList<>();
        for (int id : ids) {
            LeaveRequest.reserveId(id); // even unreadable files keep their ID
            try {
                Map<String, String> data = loadLeaveRequest(String.valueOf(id));
                Employee employee = employees.get(Integer.parseInt(data.get("EmployeeID")));
                if (employee == null) continue;
                requests.add(toRequest(id, employee, data));
            } catch (RuntimeException ex) {
                System.out.println("Skipping unreadable request " + id);
            }
        }
        return requests;
    }

    private LeaveRequest toRequest(int id, Employee employee, Map<String, String> data) {
        LocalDate start = LocalDate.parse(data.get("StartDate"));
        LocalDate end = LocalDate.parse(data.get("EndDate"));
        String reason = data.getOrDefault("Reason", "");

        LeaveRequest request;
        switch (data.getOrDefault("Type", "General")) {
            case "Sick":
                SickLeaveRequest sick = new SickLeaveRequest(employee, start, end, reason);
                sick.setMedicalCertificateProvided(Boolean.parseBoolean(data.get("MedicalCertificate")));
                request = sick;
                break;
            case "Vacation":
                request = new VacationLeaveRequest(employee, start, end, reason);
                break;
            case "Maternity":
                request = new MaternityLeaveRequest(employee, start, end, reason);
                break;
            default:
                request = new LeaveRequest(employee, start, end, reason);
        }

        List<String> history = new ArrayList<>();
        for (int n = 1; data.containsKey("History" + n); n++) {
            history.add(data.get("History" + n));
        }
        String decided = data.get("DecidedAt");
        request.restore(id, data.get("Status"), ZonedDateTime.parse(data.get("CreatedAt")),
                decided == null || decided.equals("null") ? null : ZonedDateTime.parse(decided),
                history);
        return request;
    }

    /** Returns the request's fields, or an empty map if it does not exist. */
    public Map<String, String> loadLeaveRequest(String requestId) {
        Map<String, String> data = new LinkedHashMap<>();
        File file = requestFile(requestId);
        if (!file.exists()) return data;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split(": ", 2);
                if (p.length == 2) data.put(p[0], p[1]);
            }
        } catch (IOException ex) {
            System.out.println("Error loading request: " + ex.getMessage());
        }
        return data;
    }

    public boolean updateLeaveRequest(String requestId, String field, String value) {
        Map<String, String> data = loadLeaveRequest(requestId);
        if (!data.containsKey(field) || field.equals("RequestID")) return false;
        data.put(field, value);
        return writeRequest(requestId, data);
    }

    public boolean deleteLeaveRequest(String requestId) {
        return requestFile(requestId).delete();
    }

    // ---------- Search (returns request IDs) ----------
    public List<String> findByStatus(String status) {
        return find("Status", status);
    }

    public List<String> findByStartDate(String date) {
        return find("StartDate", date);
    }

    public List<String> findByEmployee(int employeeId) {
        return find("EmployeeID", String.valueOf(employeeId));
    }

    private List<String> find(String field, String value) {
        List<String> ids = new ArrayList<>();
        File[] files = requestsDir.listFiles((dir, name) -> name.endsWith(".txt"));
        if (files == null) return ids;
        for (File file : files) {
            String id = file.getName().replace(".txt", "");
            if (value.equalsIgnoreCase(loadLeaveRequest(id).get(field))) ids.add(id);
        }
        Collections.sort(ids);
        return ids;
    }

    // ---------- Backup ----------
    public void backupData() {
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        File target = new File(backupsDir, stamp);
        try {
            for (File source : new File[]{employeesDir, requestsDir, imagesDir}) {
                File[] files = source.listFiles(File::isFile);
                if (files == null) continue;
                File copyDir = new File(target, source.getName());
                Files.createDirectories(copyDir.toPath());
                for (File f : files) {
                    Files.copy(f.toPath(), new File(copyDir, f.getName()).toPath(),
                            StandardCopyOption.REPLACE_EXISTING);
                }
            }
            System.out.println("Backup created: " + target.getPath());
        } catch (IOException ex) {
            System.out.println("Error creating backup: " + ex.getMessage());
        }
    }

    // ---------- Helpers ----------
    private File requestFile(String requestId) {
        return new File(requestsDir, requestId + ".txt");
    }

    private boolean writeRequest(String requestId, Map<String, String> data) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(requestFile(requestId)))) {
            data.forEach((k, v) -> writer.println(k + ": " + v.replaceAll("[\\r\\n]+", " ")));
            return !writer.checkError();
        } catch (IOException ex) {
            System.out.println("Error saving request: " + ex.getMessage());
            return false;
        }
    }

    private String clean(String text) {
        return text.replaceAll("[,\\r\\n]+", " ");
    }
}
