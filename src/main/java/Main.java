import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.text.Collator;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.util.Scanner;

class WrongStudentName extends Exception { }
class WrongAlbumNumber extends Exception { }
class DuplicateAlbumNumber extends Exception { }
class WrongAge extends Exception { }
class WrongDateOfBirth extends Exception { }

class Main {
    public static Scanner scan = new Scanner(System.in);

    private static final DateTimeFormatter STRICT_DATE =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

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
                    case 6: exercise6(); break;
                    case 7: exercise7(); break;
                    case 8: exercise8(); break;
                    case 0: return;
                    default: System.out.println("Nieprawidłowa opcja!");
                }
            } catch (IOException e) {
                System.out.println("Błąd operacji na pliku: " + e.getMessage());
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
        System.out.println("6 - Wyświetl posortowaną listę studentów");
        System.out.println("7 - Filtruj studentów");
        System.out.println("8 - Generuj raport");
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

    public static String readValidAlbumNumber(Service service, String currentAlbum, String prompt)
            throws IOException {
        while (true) {
            try {
                System.out.print(prompt);
                String album = scan.nextLine().trim();
                if (album.isEmpty() || album.contains(";")) {
                    throw new WrongAlbumNumber();
                }
                if (!album.equals(currentAlbum) && service.findStudentByAlbumNumber(album) != null) {
                    throw new DuplicateAlbumNumber();
                }
                return album;
            } catch (WrongAlbumNumber e) {
                System.out.println("Błąd: numer albumu nie może być pusty ani zawierać znaku ';'. Spróbuj ponownie.");
            } catch (DuplicateAlbumNumber e) {
                System.out.println("Błąd: numer albumu już istnieje w bazie. Spróbuj ponownie.");
            }
        }
    }

    public static String readValidName() {
        while (true) {
            try {
                return ReadName();
            } catch (WrongStudentName e) {
                System.out.println("Błąd: imię i nazwisko nie mogą być puste ani zawierać znaku ';'. Spróbuj ponownie.");
            }
        }
    }

    public static int readValidAge(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int age = Integer.parseInt(scan.nextLine().trim());
                if (age < 16 || age > 100) {
                    throw new WrongAge();
                }
                return age;
            } catch (NumberFormatException e) {
                System.out.println("Błąd: wiek musi być liczbą całkowitą. Spróbuj ponownie.");
            } catch (WrongAge e) {
                System.out.println("Błąd: wiek musi być liczbą całkowitą z przedziału od 16 do 100. Spróbuj ponownie.");
            }
        }
    }

    public static String readValidDate(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scan.nextLine().trim();
                if (!input.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    throw new WrongDateOfBirth();
                }
                try {
                    LocalDate.parse(input, STRICT_DATE);
                } catch (DateTimeParseException e) {
                    throw new WrongDateOfBirth();
                }
                return input;
            } catch (WrongDateOfBirth e) {
                System.out.println("Błąd: podaj poprawną datę w formacie YYYY-MM-DD (np. 2004-05-20). Spróbuj ponownie.");
            }
        }
    }

    public static void exercise1() throws IOException {
        Service service = new Service();
        String albumNumber = readValidAlbumNumber(service, null, "Podaj numer albumu: ");
        String name = readValidName();
        int age = readValidAge("Podaj wiek (16-100): ");
        String date = readValidDate("Podaj datę urodzenia (YYYY-MM-DD): ");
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

    public static void exercise5() throws IOException {
        Service service = new Service();
        System.out.print("Podaj numer albumu studenta do aktualizacji: ");
        String oldAlbumNumber = scan.nextLine().trim();
        Student existing = service.findStudentByAlbumNumber(oldAlbumNumber);
        if (existing == null) {
            System.out.println("Nie znaleziono studenta o podanym numerze albumu.");
            return;
        }

        System.out.println("Aktualne dane: " + existing.Display());
        String newAlbumNumber = readValidAlbumNumber(
                service, oldAlbumNumber, "Podaj nowy numer albumu (może być taki sam jak obecny): ");
        String name = readValidName();
        int age = readValidAge("Podaj nowy wiek (16-100): ");
        String date = readValidDate("Podaj nową datę urodzenia (YYYY-MM-DD): ");

        service.updateStudentByAlbumNumber(oldAlbumNumber, new Student(newAlbumNumber, name, age, date));
        System.out.println("Zaktualizowano dane studenta.");
    }

    private static int compareAlbumNumbers(String a, String b) {
        boolean aNum = a.matches("\\d+");
        boolean bNum = b.matches("\\d+");
        if (aNum && bNum) {
            String aClean = a.replaceFirst("^0+", "");
            String bClean = b.replaceFirst("^0+", "");
            if (aClean.isEmpty()) aClean = "0";
            if (bClean.isEmpty()) bClean = "0";
            if (aClean.length() != bClean.length()) {
                return Integer.compare(aClean.length(), bClean.length());
            }
            int cmp = aClean.compareTo(bClean);
            if (cmp != 0) return cmp;
        } else if (aNum != bNum) {
            return aNum ? -1 : 1;
        }
        return a.compareToIgnoreCase(b);
    }

    public static void exercise6() throws IOException {
        ArrayList<Student> students = new ArrayList<>((new Service()).getStudents());
        if (students.isEmpty()) {
            System.out.println("Baza studentów jest pusta.");
            return;
        }

        System.out.println("Wybierz kryterium sortowania:");
        System.out.println("1 - alfabetycznie według imienia i nazwiska");
        System.out.println("2 - według wieku - rosnąco");
        System.out.println("3 - według wieku - malejąco");
        System.out.println("4 - według numeru albumu");
        System.out.print("Wybór: ");

        Comparator<Student> comparator;
        String choice = scan.nextLine().trim();
        switch (choice) {
            case "1":
                Collator plCollator = Collator.getInstance(Locale.forLanguageTag("pl-PL"));
                plCollator.setStrength(Collator.SECONDARY);
                comparator = (s1, s2) -> plCollator.compare(s1.GetName(), s2.GetName());
                break;
            case "2":
                comparator = Comparator.comparingInt(Student::GetAge);
                break;
            case "3":
                comparator = Comparator.comparingInt(Student::GetAge).reversed();
                break;
            case "4":
                comparator = (s1, s2) -> compareAlbumNumbers(s1.GetAlbumNumber(), s2.GetAlbumNumber());
                break;
            default:
                System.out.println("Nieprawidłowy wybór.");
                return;
        }

        students.sort(comparator);
        for (Student current : students) {
            System.out.println(current.Display());
        }
    }

    public static void exercise7() throws IOException {
        int minAge = readInt("Podaj minimalny wiek: ");
        int maxAge = readInt("Podaj maksymalny wiek: ");
        if (minAge > maxAge) {
            System.out.println("Błąd: minimalny wiek nie może być większy od maksymalnego.");
            return;
        }

        ArrayList<Student> filtered = (new Service()).filterStudentsByAge(minAge, maxAge);
        if (filtered.isEmpty()) {
            System.out.println("Brak studentów w przedziale wieku od " + minAge + " do " + maxAge + ".");
            return;
        }

        System.out.println("Studenci w wieku od " + minAge + " do " + maxAge + " lat:");
        for (Student current : filtered) {
            System.out.println(current.Display());
        }
    }

    public static void exercise8() throws IOException {
        ArrayList<Student> students = (new Service()).getStudents();
        StringBuilder report = new StringBuilder();

        if (students.isEmpty()) {
            report.append("=== RAPORT STUDENTÓW ===\n");
            report.append("Liczba wszystkich studentów: 0\n");
            report.append("Baza danych studentów jest pusta - brak pozostałych statystyk do wyznaczenia.\n");
        } else {
            int sumAge = 0;
            int minAge = students.get(0).GetAge();
            int maxAge = students.get(0).GetAge();
            int under25 = 0;

            for (Student current : students) {
                int age = current.GetAge();
                sumAge += age;
                if (age < minAge) minAge = age;
                if (age > maxAge) maxAge = age;
                if (age < 25) under25++;
            }

            double avgAge = (double) sumAge / students.size();

            report.append("=== RAPORT STUDENTÓW ===\n");
            report.append("Liczba wszystkich studentów: ").append(students.size()).append("\n");
            report.append(String.format(Locale.forLanguageTag("pl-PL"), "Średni wiek studentów: %.2f\n", avgAge));

            report.append("Najmłodszy student (studenci) [wiek ").append(minAge).append("]:\n");
            for (Student current : students) {
                if (current.GetAge() == minAge) {
                    report.append("  - ").append(current.Display()).append("\n");
                }
            }

            report.append("Najstarszy student (studenci) [wiek ").append(maxAge).append("]:\n");
            for (Student current : students) {
                if (current.GetAge() == maxAge) {
                    report.append("  - ").append(current.Display()).append("\n");
                }
            }

            report.append("Liczba studentów w wieku poniżej 25 lat: ").append(under25).append("\n");
        }

        String content = report.toString();
        System.out.print(content);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("report.txt", false))) {
            writer.write(content);
        }
        System.out.println("Raport zapisano do pliku report.txt.");
    }
}