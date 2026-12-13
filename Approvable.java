public interface Approvable {
    void approve(String approver);
    void reject(String approver);
    boolean isPending();
}
