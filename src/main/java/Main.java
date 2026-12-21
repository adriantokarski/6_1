import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

class WrongStudentName extends Exception { }
class DuplicateAlbumNumber extends Exception { }

class Main {
    public static Scanner scan = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            try {
                int ex = menu();
                switch (ex) {
                    case 1: exercise1(); break;
                    case 2: exercise2(); break;
                    case 3: exercise3(); break;
                    case 4: exercise4(); break;
                    case 5: exercise5(); break;
                    case 0: return;
                    default: System.out.println("Nieprawidłowa opcja!");
                }
            } catch (IOException e) {
                System.out.println("Błąd operacji na pliku: " + e.getMessage());
            } catch (WrongStudentName e) {
                System.out.println("Błędne imię i nazwisko studenta!");
            } catch (DuplicateAlbumNumber e) {
                System.out.println("Student o takim numerze albumu już istnieje!");
            }
        }
    }

    public static int menu() {
        System.out.println("\nWciśnij:");
        System.out.println("1 - aby dodać studenta");
        System.out.println("2 - aby wypisać wszystkich studentów");
        System.out.println("3 - aby wyszukać studenta po numerze albumu");
        System.out.println("4 - aby usunąć studenta po numerze albumu");
        System.out.println("5 - aby zaktualizować dane studenta po numerze albumu");
        System.out.println("0 - aby wyjść z programu");
        return readInt("Wybór: ");
    }

    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scan.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Błąd: podaj poprawną liczbę całkowitą.");
            }
        }
    }

    public static String ReadName() throws WrongStudentName {
        System.out.print("Podaj imię i nazwisko: ");
        String name = scan.nextLine().trim();
        if (name.isEmpty() || name.contains(";")) {
            throw new WrongStudentName();
        }
        return name;
    }

    public static String ReadAlbumNumber() {
        System.out.print("Podaj numer albumu: ");
        return scan.nextLine().trim();
    }

    public static void exercise1() throws IOException, WrongStudentName, DuplicateAlbumNumber {
        Service service = new Service();
        String albumNumber = ReadAlbumNumber();
        if (albumNumber.isEmpty() || albumNumber.contains(";")) {
            System.out.println("Błędny numer albumu!");
            return;
        }
        if (service.findStudentByAlbumNumber(albumNumber) != null) {
            throw new DuplicateAlbumNumber();
        }
        String name = ReadName();
        int age = readInt("Podaj wiek: ");
        System.out.print("Podaj datę urodzenia (YYYY-MM-DD): ");
        String date = scan.nextLine().trim();
        service.addStudent(new Student(albumNumber, name, age, date));
        System.out.println("Dodano studenta.");
    }

    public static void exercise2() throws IOException {
        ArrayList<Student> students = (new Service()).getStudents();
        if (students.isEmpty()) {
            System.out.println("Baza studentów jest pusta.");
            return;
        }
        for (Student current : students) {
            System.out.println(current.Display());
        }
    }

    public static void exercise3() throws IOException {
        String albumNumber = ReadAlbumNumber();
        Student wanted = (new Service()).findStudentByAlbumNumber(albumNumber);
        if (wanted == null) {
            System.out.println("Nie znaleziono...");
        } else {
            System.out.println("Znaleziono:");
            System.out.println(wanted.Display());
        }
    }

    public static void exercise4() throws IOException {
        String albumNumber = ReadAlbumNumber();
        boolean removed = (new Service()).removeStudentByAlbumNumber(albumNumber);
        if (removed) {
            System.out.println("Usunięto studenta o numerze albumu: " + albumNumber);
        } else {
            System.out.println("Nie znaleziono studenta o podanym numerze albumu.");
        }
    }

    public static void exercise5() throws IOException, WrongStudentName, DuplicateAlbumNumber {
        Service service = new Service();
        System.out.print("Podaj numer albumu studenta do aktualizacji: ");
        String oldAlbumNumber = scan.nextLine().trim();
        Student existing = service.findStudentByAlbumNumber(oldAlbumNumber);
        if (existing == null) {
            System.out.println("Nie znaleziono studenta o podanym numerze albumu.");
            return;
        }

        System.out.println("Aktualne dane: " + existing.Display());
        System.out.print("Podaj nowy numer albumu (może być taki sam jak obecny): ");
        String newAlbumNumber = scan.nextLine().trim();
        if (newAlbumNumber.isEmpty() || newAlbumNumber.contains(";")) {
            System.out.println("Błędny numer albumu!");
            return;
        }
        if (!newAlbumNumber.equals(oldAlbumNumber) && service.findStudentByAlbumNumber(newAlbumNumber) != null) {
            throw new DuplicateAlbumNumber();
        }
        String name = ReadName();
        int age = readInt("Podaj nowy wiek: ");
        System.out.print("Podaj nową datę urodzenia (YYYY-MM-DD): ");
        String date = scan.nextLine().trim();

        service.updateStudentByAlbumNumber(oldAlbumNumber, new Student(newAlbumNumber, name, age, date));
        System.out.println("Zaktualizowano dane studenta.");
    }
}