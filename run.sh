#!/bin/bash
echo "Compiling..."
javac -cp "lib/sqlite-jdbc-3.47.1.0.jar" -d out \
  src/studentapp/model/*.java \
  src/studentapp/exceptions/*.java \
  src/studentapp/manager/*.java \
  src/studentapp/utils/*.java \
  src/studentapp/db/*.java \
  src/studentapp/*.java

echo "Starting Student Management System..."
java -cp "out:lib/sqlite-jdbc-3.47.1.0.jar" \
  studentapp.StudentManagementGUI