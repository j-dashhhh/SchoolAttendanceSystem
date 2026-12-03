package schoolattendance;

public class Student {
    private String id;
    private String name;
    private String grade;
    private String section;
    private String gender;
    private String contact;

    public Student(String id, String name, String grade,
                   String section, String gender, String contact) {
        this.id = id;
        this.name = name;
        this.grade = grade;
        this.section = section;
        this.gender = gender;
        this.contact = contact;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getGrade() {
        return grade;
    }

    public String getSection() {
        return section;
    }

    public String getGender() {
        return gender;
    }

    public String getContact() {
        return contact;
    }

    public void update(String name, String grade,
                       String section, String gender, String contact) {
        this.name = name;
        this.grade = grade;
        this.section = section;
        this.gender = gender;
        this.contact = contact;
    }
}