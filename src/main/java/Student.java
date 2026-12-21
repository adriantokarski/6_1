public class Student {

    private String AlbumNumber;
    private String Name;
    private int Age;
    private String Date;

    public Student(String albumNumber, String name, int age, String date) {
        AlbumNumber = albumNumber;
        Name = name;
        Age = age;
        Date = date;
    }

    public String GetAlbumNumber() { return AlbumNumber; }
    public String GetName() { return Name; }
    public int GetAge() { return Age; }
    public String GetDate() { return Date; }

    public String ToString() {
        return AlbumNumber + ";" + Name + ";" + Integer.toString(Age) + ";" + Date;
    }

    public String Display() {
        return "Nr albumu: " + AlbumNumber
                + " | Imię i nazwisko: " + Name
                + " | Wiek: " + Age
                + " | Data ur.: " + Date;
    }

    public static Student Parse(String str) {
        String[] data = str.split(";", -1);
        if (data.length != 4) {
            return new Student("Parse Error", "Parse Error", -1, "");
        }
        try {
            return new Student(data[0], data[1], Integer.parseInt(data[2]), data[3]);
        } catch (NumberFormatException e) {
            return new Student("Parse Error", "Parse Error", -1, "");
        }
    }
}