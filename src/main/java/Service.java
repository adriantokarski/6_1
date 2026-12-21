import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class Service {

    private static final String DB_FILE = "db.txt";

    public void addStudent(Student student) throws IOException {
        if (findStudentByAlbumNumber(student.GetAlbumNumber()) != null) {
            throw new IllegalArgumentException("Student o tym numerze albumu już istnieje.");
        }
        try (BufferedWriter b = new BufferedWriter(new FileWriter(DB_FILE, true))) {
            b.append(student.ToString());
            b.newLine();
        }
    }

    public ArrayList<Student> getStudents() throws IOException {
        ArrayList<Student> ret = new ArrayList<>();
        File file = new File(DB_FILE);
        if (!file.exists()) {
            return ret;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                ret.add(Student.Parse(line));
            }
        }
        return ret;
    }

    private void saveStudents(ArrayList<Student> students) throws IOException {
        try (BufferedWriter b = new BufferedWriter(new FileWriter(DB_FILE, false))) {
            for (Student student : students) {
                b.append(student.ToString());
                b.newLine();
            }
        }
    }

    public Student findStudentByAlbumNumber(String albumNumber) throws IOException {
        for (Student current : this.getStudents()) {
            if (current.GetAlbumNumber().equals(albumNumber)) {
                return current;
            }
        }
        return null;
    }

    public boolean removeStudentByAlbumNumber(String albumNumber) throws IOException {
        ArrayList<Student> students = this.getStudents();
        boolean removed = students.removeIf(s -> s.GetAlbumNumber().equals(albumNumber));
        if (removed) {
            saveStudents(students);
        }
        return removed;
    }

    public boolean updateStudentByAlbumNumber(String oldAlbumNumber, Student updatedStudent) throws IOException {
        ArrayList<Student> students = this.getStudents();
        if (!oldAlbumNumber.equals(updatedStudent.GetAlbumNumber())) {
            for (Student current : students) {
                if (current.GetAlbumNumber().equals(updatedStudent.GetAlbumNumber())) {
                    throw new IllegalArgumentException("Nowy numer albumu jest już zajęty.");
                }
            }
        }
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).GetAlbumNumber().equals(oldAlbumNumber)) {
                students.set(i, updatedStudent);
                saveStudents(students);
                return true;
            }
        }
        return false;
    }

    public ArrayList<Student> filterStudentsByAge(int minAge, int maxAge) throws IOException {
        ArrayList<Student> result = new ArrayList<>();
        for (Student current : this.getStudents()) {
            int age = current.GetAge();
            if (age >= minAge && age <= maxAge) {
                result.add(current);
            }
        }
        return result;
    }
}