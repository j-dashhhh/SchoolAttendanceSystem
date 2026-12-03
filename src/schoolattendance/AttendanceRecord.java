
package schoolattendance;

public class AttendanceRecord {

    private String studentId;
    private String date;
    private String status;
    private String timeIn;
    private String remarks;
    private String markedBy;

    public AttendanceRecord(
            String studentId,
            String date,
            String status,
            String timeIn,
            String remarks,
            String markedBy) {

        this.studentId = studentId;
        this.date = date;
        this.status = status;
        this.timeIn = timeIn;
        this.remarks = remarks;
        this.markedBy = markedBy;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    public String getTimeIn() {
        return timeIn;
    }

    public String getRemarks() {
        return remarks;
    }

    public String getMarkedBy() {
        return markedBy;
    }

    public void update(
            String status,
            String timeIn,
            String remarks,
            String markedBy) {

        this.status = status;
        this.timeIn = timeIn;
        this.remarks = remarks;
        this.markedBy = markedBy;
    }
}
