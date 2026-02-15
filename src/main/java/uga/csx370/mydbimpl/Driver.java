/**
 * Copyright (c) 2025 Sami Menik, PhD. All rights reserved.
 * 
 * Unauthorized copying of this file, via any medium, is strictly prohibited.
 * This software is provided "as is," without warranty of any kind.
 */
package uga.csx370.mydbimpl;

import java.util.List;

import uga.csx370.mydb.Relation;
import uga.csx370.mydb.RelationBuilder;
import uga.csx370.mydb.Type;
import uga.csx370.mydb.RA;


public class Driver {

    public static void main(String[] args) {

        // Loading tables

        Relation advisor = new RelationBuilder()
                .attributeNames(List.of("s_ID", "i_ID"))
                .attributeTypes(List.of(Type.STRING, Type.STRING))
                .build();
        advisor.loadData("tables/advisor_export.csv");

        Relation classroom = new RelationBuilder()
                .attributeNames(List.of("building", "room_number", "capacity"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.INTEGER))
                .build();
        classroom.loadData("tables/classroom_export.csv");

        Relation course = new RelationBuilder()
                .attributeNames(List.of("course_id", "title", "dept_name", "credits"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.INTEGER))
                .build();
        course.loadData("tables/course_export.csv");

        Relation department = new RelationBuilder()
                .attributeNames(List.of("dept_name", "building", "budget"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.DOUBLE))
                .build();
        department.loadData("tables/department_export.csv");

        Relation instructor = new RelationBuilder()
                .attributeNames(List.of("ID", "name", "dept_name", "salary"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.DOUBLE))
                .build();
        instructor.loadData("tables/instructor_export.csv");

        Relation prereq = new RelationBuilder()
                .attributeNames(List.of("course_id", "prereq_id"))
                .attributeTypes(List.of(Type.STRING, Type.STRING))
                .build();
        prereq.loadData("tables/prereq_export.csv");

        Relation section = new RelationBuilder()
                .attributeNames(List.of("course_id", "sec_id", "semester", "year", "building", "room_number", "time_slot_id"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.STRING, Type.STRING, Type.STRING, Type.STRING))
                .build();
        section.loadData("tables/section_export.csv");

        Relation student = new RelationBuilder()
                .attributeNames(List.of("ID", "name", "dept_name", "tot_cred"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.INTEGER))
                .build();
        student.loadData("tables/student_export.csv");

        Relation takes = new RelationBuilder()
                .attributeNames(List.of("ID", "course_id", "sec_id", "semester", "year", "grade"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.STRING, Type.STRING, Type.STRING))
                .build();
        takes.loadData("tables/takes_export.csv");

        Relation teaches = new RelationBuilder()
                .attributeNames(List.of("ID", "course_id", "sec_id", "semester", "year"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.STRING, Type.STRING))
                .build();
        teaches.loadData("tables/teaches_export.csv");

        Relation time_slot = new RelationBuilder()
                .attributeNames(List.of("time_slot_id", "day", "start_hr", "start_min", "end_hr", "end_min"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.INTEGER, Type.INTEGER, Type.INTEGER, Type.INTEGER))
                .build();
        time_slot.loadData("tables/time_slot_export.csv");

        RA engine = new RAImpl();

        // ============================================================
        // Query 1 (INTERSECTION) - student, takes, course
        // ============================================================
        
        System.out.println("(INTERSECTION):");
        System.out.println("Find students who have taken courses in BOTH Fall and Spring semesters (Comp. Sci. department only).");

        Relation st = engine.join(student, takes);
        Relation stc = engine.join(st, course); // 3 tables total

        int semIdx = stc.getAttrIndex("semester");
        int deptIdx = stc.getAttrIndex("dept_name");
        String restrictDept = "Comp. Sci.";

        Relation fall = engine.select(stc, row ->
                row.get(semIdx).getAsString().equals("Fall")
                        && row.get(deptIdx).getAsString().equals(restrictDept));
        Relation fallIDs = engine.project(fall, List.of("ID", "name"));

        Relation spring = engine.select(stc, row ->
                row.get(semIdx).getAsString().equals("Spring")
                        && row.get(deptIdx).getAsString().equals(restrictDept));
        Relation springIDs = engine.project(spring, List.of("ID", "name"));

        Relation q1 = engine.intersect(fallIDs, springIDs);
        q1.print();
        System.out.println();

        // ============================================================
        // Query 2 (DIFFERENCE) - student, takes, course
        // ============================================================
        System.out.println("(DIFFERENCE):");
        System.out.println("Find students who have NEVER taken a course offered by their OWN department (Psychology department only).");

        // rename dept_name to avoid natural join on dept_name
        Relation studentR = engine.rename(student, List.of("dept_name"), List.of("s_dept"));
        Relation courseR  = engine.rename(course,  List.of("dept_name"), List.of("c_dept"));

        Relation st2 = engine.join(studentR, takes);
        Relation stc2 = engine.join(st2, courseR); // 3 tables total

        int sIdx = stc2.getAttrIndex("s_dept");
        int cIdx = stc2.getAttrIndex("c_dept");

        Relation tookOwnDept = engine.select(stc2,
                row -> row.get(sIdx).getAsString().equals(row.get(cIdx).getAsString()));

        String restrictDeptQ2 = "Psychology";
        int studentDeptIdx = student.getAttrIndex("dept_name");
        Relation studentsInDept = engine.select(student, row ->
                row.get(studentDeptIdx).getAsString().equals(restrictDeptQ2));
        Relation allStudents = engine.project(studentsInDept, List.of("ID", "name"));
        Relation ownDeptStudents = engine.project(tookOwnDept, List.of("ID", "name"));

        Relation q2 = engine.diff(allStudents, ownDeptStudents);
        q2.print();
        System.out.println();

        // ============================================================
        // Query 3 (RENAME) - instructor, teaches, course
        // ============================================================

        System.out.println("(RENAME QUERY):");
        System.out.println("Find instructor names and course titles where instructor teaches a course from their own department (Comp. Sci. only).");

        // Rename dept_name in course
        Relation courseRenamed = engine.rename(
                        course,
                        List.of("dept_name"),
                        List.of("course_dept"));

        Relation it = engine.join(instructor, teaches);

        Relation itc = engine.join(it, courseRenamed);

        int instrDeptIdx = itc.getAttrIndex("dept_name");
        int courseDeptIdx = itc.getAttrIndex("course_dept");

        Relation filtered = engine.select(itc,
                        row -> row.get(instrDeptIdx).getAsString()
                                        .equals(row.get(courseDeptIdx).getAsString()));

        String restrictDeptQ3 = "Comp. Sci.";
        Relation filteredDept = engine.select(filtered, row ->
                row.get(instrDeptIdx).getAsString().equals(restrictDeptQ3));
        Relation qA = engine.project(filteredDept, List.of("name", "title"));
        qA.print();
        System.out.println();

        
        // ============================================================
        // Query 4 (CARTESIAN PRODUCT) - instructor, teaches, department 
        // ============================================================

        System.out.println("(CARTESIAN PRODUCT QUERY):");
        System.out.println("Find instructor names and department buildings where department budget > 800000 (instructors who teach).");

        Relation instructorTeaches = engine.join(instructor, teaches);
        Relation departmentRenamed = engine.rename(
                        department,
                        List.of("dept_name"),
                        List.of("dept_name_dept"));

        Relation cross = engine.cartesianProduct(instructorTeaches, departmentRenamed);

        int instrDept = cross.getAttrIndex("dept_name");
        int deptDept = cross.getAttrIndex("dept_name_dept");
        int budgetIdx = cross.getAttrIndex("budget");

        Relation selected = engine.select(cross,
                        row -> row.get(instrDept).getAsString()
                                        .equals(row.get(deptDept).getAsString())
                                        && row.get(budgetIdx).getAsDouble() > 800000.0);

        Relation qB = engine.project(selected, List.of("name", "building"));
        qB.print();
        System.out.println();


        // ============================================================
        // Query 5 (UNION) - instructor, student, department
        // ============================================================

        System.out.println("(UNION):");
        System.out.println("Find all instructors and students in departments in the 'Whitman' building whose name starts with 'A' or 'B'.");

        int buildingIdx = department.getAttrIndex("building");
        Relation deptsInBuilding = engine.select(department,
                row -> row.get(buildingIdx).getAsString().equals("Whitman"));
        Relation deptNamesInBuilding = engine.project(deptsInBuilding, List.of("dept_name"));

        Relation instructorsInBuilding = engine.join(instructor, deptNamesInBuilding);
        Relation instructorNames = engine.project(instructorsInBuilding, List.of("name"));
        int nameIdx = instructorNames.getAttrIndex("name");
        Relation instructorNamesFiltered = engine.select(instructorNames, row -> {
            String n = row.get(nameIdx).getAsString();
            return n.startsWith("A") || n.startsWith("B");
        });

        Relation studentsInBuilding = engine.join(student, deptNamesInBuilding);
        Relation studentNames = engine.project(studentsInBuilding, List.of("name"));
        Relation studentNamesFiltered = engine.select(studentNames, row -> {
            String n = row.get(nameIdx).getAsString();
            return n.startsWith("A") || n.startsWith("B");
        });

        Relation allPeople = engine.union(instructorNamesFiltered, studentNamesFiltered);
        allPeople.print();
        System.out.println();

        // ============================================================
        // Query 6 (RENAME + JOIN) - student, advisor, instructor 
        // ============================================================
        System.out.println("(RENAME + JOIN):");
        System.out.println("Find student names and their advisor names for Biology students whose name starts with 'A'.");

        Relation studentForAdv = engine.rename(student, List.of("ID", "name", "dept_name"), List.of("s_ID", "student_name", "s_dept"));
        Relation instructorForAdv = engine.rename(instructor, List.of("ID", "name"), List.of("i_ID", "advisor_name"));

        Relation stAdv = engine.join(studentForAdv, advisor);
        Relation stAdvInst = engine.join(stAdv, instructorForAdv);

        int sDeptIdx = stAdvInst.getAttrIndex("s_dept");
        int studentNameIdx = stAdvInst.getAttrIndex("student_name");
        Relation filteredAdv = engine.select(stAdvInst, row ->
                row.get(sDeptIdx).getAsString().equals("Biology")
                        && row.get(studentNameIdx).getAsString().startsWith("A"));
        Relation q6 = engine.project(filteredAdv, List.of("student_name", "advisor_name"));
        q6.print();
        System.out.println();


        // ============================================================
        // Query 7 (PROJECT + UNION) - course, section, department, classroom
        // ============================================================
        
        System.out.println("(PROJECT + UNION):");
        System.out.println("Find all courses (ID and title) that meet in rooms with capacity > 50 OR are offered by departments with budget > $1,000,000.");

        Relation largeClassrooms = engine.select(classroom,
            row -> row.get(classroom.getAttrIndex("capacity")).getAsInt() > 50);
        Relation largeRooms = engine.project(largeClassrooms, List.of("building", "room_number"));
        
        Relation sectionsInLargeRooms = engine.join(section, largeRooms);
        Relation coursesInLargeRooms = engine.project(sectionsInLargeRooms, List.of("course_id"));
        Relation coursesLargeWithTitle = engine.join(coursesInLargeRooms, course);
        Relation largeRoomCourses = engine.project(coursesLargeWithTitle, List.of("course_id", "title"));

        Relation highBudgetDepts = engine.select(department,
            row -> row.get(department.getAttrIndex("budget")).getAsDouble() > 1000000);
        Relation highBudgetDeptNames = engine.project(highBudgetDepts, List.of("dept_name"));
        
        Relation coursesHighBudget = engine.join(course, highBudgetDeptNames);
        Relation highBudgetCourses = engine.project(coursesHighBudget, List.of("course_id", "title"));

        Relation allCourses = engine.union(largeRoomCourses, highBudgetCourses);
        allCourses.print();
        System.out.println();

    } //main

} //Driver
