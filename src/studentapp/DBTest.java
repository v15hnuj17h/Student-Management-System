// Use for testing the database in CLI

// You are inside MainProject (ie. outside studentapp)

// javac -cp "studentapp/lib/*" studentapp/DBTest.java studentapp/db/*.java studentapp/manager/*.java studentapp/model/*.java studentapp/exceptions/*.java studentapp/utils/*.java
// java -cp ".;studentapp/lib/*" studentapp.DBTest

// C:.
// │   students
// │
// └───studentapp
//     │   DBTest.class
//     │   DBTest.java
//     │
//     ├───db
//     │       DatabaseHelper.class
//     │       DatabaseHelper.java
//     │
//     ├───exceptions
//     │       InvalidMarksException.class
//     │       InvalidMarksException.java
//     │       InvalidRollNumberException.class
//     │       InvalidRollNumberException.java
//     │
//     ├───lib
//     │       sqlite-jdbc-3.53.2.0-natives-windows.jar
//     │       sqlite-jdbc-3.53.2.0-without-natives.jar
//     │
//     ├───manager
//     │       StudentManager.class
//     │       StudentManager.java
//     │
//     ├───model
//     │       Student.class
//     │       Student.java
//     │
//     └───utils
//             AutoSaveTask.class
//             AutoSaveTask.java

package studentapp;

import studentapp.db.DatabaseHelper;
import studentapp.exceptions.InvalidMarksException;
import studentapp.model.Student;
import java.util.List;

public class DBTest {
    public static void main(String[] args) {

        DatabaseHelper db = new DatabaseHelper();

        // ── Step 1: Initialize ───────────────────
        System.out.println("=== Step 1: Initialize ===");
        db.initialize();

        // ── Step 2: Insert students ──────────────
        System.out.println("\n=== Step 2: Insert ===");
        try {
            boolean r1 = db.insertStudent(
                new Student("Arjun Kumar",  101,
                    new double[]{85, 90, 78, 92, 88}));
            boolean r2 = db.insertStudent(
                new Student("Priya Sharma", 102,
                    new double[]{96, 98, 95, 99, 90}));
            boolean r3 = db.insertStudent(
                new Student("Rahul Nair",   103,
                    new double[]{70, 65, 72, 68, 74}));
            boolean r4 = db.insertStudent(
                new Student("Meera Pillai", 104,
                    new double[]{55, 60, 58, 62, 57}));

            System.out.println("Arjun  inserted: " + r1);
            System.out.println("Priya  inserted: " + r2);
            System.out.println("Rahul  inserted: " + r3);
            System.out.println("Meera  inserted: " + r4);

        } catch (InvalidMarksException e) {
            System.out.println("✗ " + e.getMessage());
        }

        // ── Step 3: Duplicate insert test ────────
        System.out.println("\n=== Step 3: Duplicate Test ===");
        try {
            boolean dup = db.insertStudent(
                new Student("Duplicate", 101,  // roll 101 already exists!
                    new double[]{50, 50, 50, 50, 50}));
            System.out.println("Duplicate inserted: " + dup);
            // Expected: false (PRIMARY KEY violation)
        } catch (InvalidMarksException e) {
            System.out.println("✗ " + e.getMessage());
        }

        // ── Step 4: Display all ──────────────────
        System.out.println("\n=== Step 4: Display All ===");
        List<Student> all = db.getAllStudents();
        System.out.println("Total in DB: " + all.size());
        for (Student s : all) {
            s.displayInfo();
        }

        // ── Step 5: Search ───────────────────────
        System.out.println("\n=== Step 5: Search 'ar' ===");
        List<Student> results = db.searchByName("ar");
        System.out.println("Matches: " + results.size());
        for (Student s : results) {
            System.out.println("  Found: " + s.getName());
        }

        // ── Step 6: Roll number exists check ─────
        System.out.println("\n=== Step 6: Exists Check ===");
        System.out.println("Roll 101 exists: " + db.rollNumberExists(101));
        System.out.println("Roll 999 exists: " + db.rollNumberExists(999));

        // ── Step 7: Delete ───────────────────────
        System.out.println("\n=== Step 7: Delete Roll 103 ===");
        boolean deleted = db.deleteStudent(103);
        System.out.println("Deleted: " + deleted);

        // ── Step 8: Verify delete ────────────────
        System.out.println("\n=== Step 8: Verify (should be 3) ===");
        System.out.println("Total after delete: "
                            + db.getAllStudents().size());

        // ── Step 9: Delete non-existent ──────────
        System.out.println("\n=== Step 9: Delete Non-existent ===");
        boolean notFound = db.deleteStudent(999);
        System.out.println("Delete 999 result: " + notFound);
        // Expected: false
    }
}