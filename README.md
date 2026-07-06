# 🎓 Student Management System — Desktop Application

> A fully functional **Java desktop application** for managing student records,
> built with Java Swing and SQLite. Clean UI, persistent database, real-time updates.

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| Add Students | Name, roll number, 5 subject marks with full validation |
| Live Table | Auto-updating JTable with alternating row colors |
| Search | Real-time name search with partial matching |
| Delete | Confirmation dialog before permanent deletion |
| Statistics | Class average, highest/lowest scorer, grade distribution |
| Persistent | SQLite database — data survives app restarts |
| Shortcuts | Ctrl+N, Ctrl+F, Escape, Delete key support |
| Row Click | Click any row to auto-fill the form |
| Validation | Input validation at every level with clear error messages |

---

## 🖼️ Screenshot

![Screenshot](images/UI.png)

---

## 🏗️ Architecture

```
studentapp/
├── model/
│   └── Student.java               → Core data model + validation
├── exceptions/
│   ├── InvalidMarksException.java → Custom checked exception
│   └── InvalidRollNumberException.java
├── db/
│   └── DatabaseHelper.java        → JDBC + SQLite CRUD layer
├── manager/
│   └── StudentManager.java        → Business logic
├── utils/
│   └── AutoSaveTask.java          → Background thread
└── StudentManagementGUI.java      → Full Swing GUI (MVC)
```

### Design Patterns Used
- **MVC** — Model (`Student`), View (Swing components), Controller (event handlers)
- **Layered Architecture** — GUI → Manager → Database (clean separation)
- **Defense in Depth** — Validation at UI layer + model layer + database layer

---

## 🛠️ Tech Stack

![Java](https://img.shields.io/badge/Java-17+-orange)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-green)
![SQLite](https://img.shields.io/badge/Database-SQLite-blue)
![JDBC](https://img.shields.io/badge/ORM-JDBC-lightgrey)

---

## ▶️ How to Run

### Prerequisites
- Java 17 or higher installed
- SQLite JDBC driver (included in `lib/`)

### Option 1 — Run Script (Easiest)
```bash
# Windows
run.bat

# Mac/Linux
chmod +x run.sh && ./run.sh
```

### Option 2 — Manual
```bash
# Compile
javac -cp "lib/sqlite-jdbc-3.47.1.0.jar" -d out src/studentapp/**/*.java

# Run
java -cp "out:lib/sqlite-jdbc-3.47.1.0.jar" studentapp.StudentManagementGUI
```

### Option 3 — IntelliJ IDEA
```
1. Open project in IntelliJ
2. Add sqlite-jdbc-3.47.1.0.jar as library
   (File → Project Structure → Dependencies → + JAR)
3. Run StudentManagementGUI.java
```

---

## ⌨️ Keyboard Shortcuts

| Shortcut | Action |
|----------|--------|
| `Ctrl+N` | Clear form, ready to add new student |
| `Ctrl+F` | Open search dialog |
| `Escape` | Show all students (reset search) |
| `Delete` | Delete selected student |
| `Enter` | Submit form / move to next field |

---

## 🗄️ Database Schema

```sql
CREATE TABLE students (
    roll_number INTEGER PRIMARY KEY,
    name        TEXT    NOT NULL,
    mark1       REAL    NOT NULL,
    mark2       REAL    NOT NULL,
    mark3       REAL    NOT NULL,
    mark4       REAL    NOT NULL,
    mark5       REAL    NOT NULL,
    average     REAL    NOT NULL,
    grade       TEXT    NOT NULL
);
```

---

## 📊 Grade Scale

| Average | Grade |
|---------|-------|
| ≥ 90 | A+ |
| ≥ 80 | A |
| ≥ 70 | B |
| ≥ 60 | C |
| ≥ 50 | D |
| ≥ 40 | E |
| < 40 | F |

---

## 🔒 Validation Rules

- Name cannot be empty
- Roll number must be 1–75 and unique
- Each mark must be 0–100
- Validated at UI level, model level, and database level

---

## 📬 Connect

[![LinkedIn](https://img.shields.io/badge/LinkedIn-Connect-blue)](https://www.linkedin.com/in/v15hnuj17h)
[![GitHub](https://img.shields.io/badge/GitHub-Follow-black)](https://github.com/v15hnuj17h)

---

> *Part of my Java learning journey — see the full
> [learning repository](https://github.com/v15hnuj17h/Java-Learning-Journey) for all modules and projects.*