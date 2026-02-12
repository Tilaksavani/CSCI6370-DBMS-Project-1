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
import uga.csx370.mydb.Predicate;


public class Driver {

    public static void main(String[] args) {

        // Following is an example of how to use the relation class.
        // This creates a table with three columns with below mentioned
        // column names and data types.
        // After creating the table, data is loaded from a CSV file.
        // Path should be replaced with a correct file path for a compatible
        // CSV file.

        Relation rel1 = new RelationBuilder()
                .attributeNames(List.of("Col01_Name", "Col02_Name", "Col03_Name"))
                .attributeTypes(List.of(Type.INTEGER, Type.STRING, Type.DOUBLE))
                .build();
        rel1.loadData("/path/to/exported/csv_file");
        rel1.print();


        /* TESTING CODE (Uncomment to test)
        // 1. Building relation + loading data
        Relation rel = new RelationBuilder()
                .attributeNames(List.of("ID", "name", "dept_name", "salary"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.DOUBLE))
                .build();
        rel.loadData("/Users/andytadesse/instructor_exports/mysql-files/instructor_export.csv");
        System.out.println("--- Original table ---");
        rel.print();

        RA ra = new RAImpl();

        // --- Predicate 1: salary > 70000 (DOUBLE) ---
        Predicate salaryOver70k = row -> row.get(3).getAsDouble() > 70000.0;
        Relation r1 = ra.select(rel, salaryOver70k);
        System.out.println("--- Select: salary > 70000 ---");
        r1.print();
        */

        /*
        // --- Predicate 2: dept_name = "Comp. Sci." (STRING equality) ---
        Predicate compSciDept = row -> "Comp. Sci.".equals(row.get(2).getAsString());
        Relation r2 = ra.select(rel, compSciDept);
        System.out.println("--- Select: dept_name = 'Comp. Sci.' ---");
        r2.print();

        // --- Predicate 3: name starts with "C" (STRING) ---
        Predicate nameStartsWithC = row -> row.get(1).getAsString().startsWith("C");
        Relation r3 = ra.select(rel, nameStartsWithC);
        System.out.println("--- Select: name starts with 'C' ---");
        r3.print();

        // --- Predicate 4: ID = "12121" (STRING) ---
        Predicate idEquals = row -> "12121".equals(row.get(0).getAsString());
        Relation r4 = ra.select(rel, idEquals);
        System.out.println("--- Select: ID = '12121' ---");
        r4.print();
        */


        /* TESTING CODE (Uncomment to test)
        // --- Table 1: instructor ---
        // System.out.println("myid: 811154351");

        Relation rel1 = new RelationBuilder()
                .attributeNames(List.of("ID", "name", "dept_name", "salary"))
                .attributeTypes(List.of(Type.INTEGER, Type.STRING, Type.STRING, Type.DOUBLE))
                .build();
        rel1.loadData("C:/Users/tilak/Desktop/DBMS/Assignment 2/mysql-files/instructor_export.csv");
        // rel1.print();

        // --- Table 2: department ---
        // System.out.println("myid: 811154351");

        Relation rel2 = new RelationBuilder()
                .attributeNames(List.of("dept_name", "building", "budget"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.DOUBLE))
                .build();

        rel2.loadData("C:/Users/tilak/Desktop/DBMS/Assignment 2/mysql-files/department_export.csv");
        // rel2.print();

        // ---------- TESTING IMPLEMENTATION ----------
        System.out.println("myid: 811154351");

        RA ra = new RAImpl();

        // RENAME
        System.out.println("\n=== TEST: RENAME ===");
        Relation renamed = ra.rename(
                rel1,
                List.of("name"),
                List.of("instructor_name"));
        renamed.print();

        // CARTESIAN PRODUCT
        System.out.println("\n=== TEST: CARTESIAN PRODUCT ===");
        Relation cartesian = ra.cartesianProduct(rel1, rel2);
        cartesian.print();
        */

        //Relation student = new RelationBuilder()
        //      .attributeNames(List.of("ID", "name", "dept_name", "tot_cred"))
        //         .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.STRING))
         //       .build();
        //student.loadData("/Users/pavanramnandigam/cs_project_exports/mysql-files/student_export.csv");

        //Relation takes = new RelationBuilder()
        //        .attributeNames(List.of("ID", "course_id", "sec_id", "semester", "year", "grade"))
        //        .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.STRING, Type.STRING, Type.STRING))
        //        .build();
        //takes.loadData("/Users/pavanramnandigam/cs_project_exports/mysql-files/takes_export.csv");

        //Relation course = new RelationBuilder()
        //        .attributeNames(List.of("course_id", "title", "dept_name", "credits"))
        //        .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.STRING))
        //        .build();
        //course.loadData("/Users/pavanramnandigam/cs_project_exports/mysql-files/course_export.csv");

        // ============================================================
        // Query 1 (INTERSECTION) - uses 3 tables: student, takes, course
        // ============================================================
        
        //System.out.println("(INTERSECTION):");
        //System.out.println("Find students who have taken courses in BOTH Fall and Spring semesters.");

        //Relation st = engine.join(student, takes);
        //Relation stc = engine.join(st, course); // 3 tables total

        //int semIdx = stc.getAttrIndex("semester");

        //Relation fall = engine.select(stc, row -> row.get(semIdx).getAsString().equals("Fall"));
        //Relation fallIDs = engine.project(fall, List.of("ID", "name"));

        //Relation spring = engine.select(stc, row -> row.get(semIdx).getAsString().equals("Spring"));
        //Relation springIDs = engine.project(spring, List.of("ID", "name"));

        //Relation q1 = engine.intersect(fallIDs, springIDs);
        //q1.print();
        //System.out.println();

        // ============================================================
        // Query 2 (DIFFERENCE) - uses 3 tables: student, takes, course
        // ============================================================
        //System.out.println("(DIFFERENCE):");
        //System.out.println("Find students who have NEVER taken a course offered by their OWN department.");

        // rename dept_name to avoid natural join on dept_name
        //Relation studentR = engine.rename(student, List.of("dept_name"), List.of("s_dept"));
        //Relation courseR  = engine.rename(course,  List.of("dept_name"), List.of("c_dept"));

        //Relation st2 = engine.join(studentR, takes);
        //Relation stc2 = engine.join(st2, courseR); // 3 tables total

        //int sIdx = stc2.getAttrIndex("s_dept");
        //int cIdx = stc2.getAttrIndex("c_dept");

        //Relation tookOwnDept = engine.select(stc2,
        //        row -> row.get(sIdx).getAsString().equals(row.get(cIdx).getAsString()));

        //Relation allStudents = engine.project(student, List.of("ID", "name"));
        //Relation ownDeptStudents = engine.project(tookOwnDept, List.of("ID", "name"));

        //Relation q2 = engine.diff(allStudents, ownDeptStudents);
        //q2.print();
        //System.out.println();//

        // ============================================================
        // Query 3 (RENAME) - instructor, teaches, course
        // ============================================================

        // System.out.println("(RENAME QUERY):");
        // System.out.println("Find instructor names and course titles where instructor teaches a course from their own department.");

        // Relation instructor = new RelationBuilder()
        //                 .attributeNames(List.of("ID", "name", "dept_name", "salary"))
        //                 .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.DOUBLE))
        //                 .build();
        // instructor.loadData("C:/Users/tilak/Desktop/DBMS/Assignment 2/mysql-files/instructor_export.csv");

        // Relation teaches = new RelationBuilder()
        //                 .attributeNames(List.of("ID", "course_id", "sec_id", "semester", "year"))
        //                 .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.STRING,
        //                                 Type.STRING))
        //                 .build();
        // teaches.loadData("C:/Users/tilak/Desktop/DBMS/Assignment 2/mysql-files/teaches_export.csv");

        // Relation course = new RelationBuilder()
        //                 .attributeNames(List.of("course_id", "title", "dept_name", "credits"))
        //                 .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.STRING))
        //                 .build();
        // course.loadData("C:/Users/tilak/Desktop/DBMS/Assignment 2/mysql-files/course_export.csv");

        // RA engine = new RAImpl();

        // // Rename dept_name in course
        // Relation courseRenamed = engine.rename(
        //                 course,
        //                 List.of("dept_name"),
        //                 List.of("course_dept"));

        // Relation it = engine.join(instructor, teaches);

        // Relation itc = engine.join(it, courseRenamed);

        // int instrDeptIdx = itc.getAttrIndex("dept_name");
        // int courseDeptIdx = itc.getAttrIndex("course_dept");

        // Relation filtered = engine.select(itc,
        //                 row -> row.get(instrDeptIdx).getAsString()
        //                                 .equals(row.get(courseDeptIdx).getAsString()));

        // Relation qA = engine.project(filtered, List.of("name", "title"));
        // qA.print();
        // System.out.println();

        // ============================================================
        // Query 4 (CARTESIAN PRODUCT) - instructor, department
        // ============================================================

        // System.out.println("(CARTESIAN PRODUCT QUERY):");
        // System.out.println("Find instructor names and department buildings where department budget > 800000.");

        // Relation department = new RelationBuilder()
        //                 .attributeNames(List.of("dept_name", "building", "budget"))
        //                 .attributeTypes(List.of(Type.STRING, Type.STRING, Type.DOUBLE))
        //                 .build();
        // department.loadData("C:/Users/tilak/Desktop/DBMS/Assignment 2/mysql-files/department_export.csv");

        // Relation departmentRenamed = engine.rename(
        //                 department,
        //                 List.of("dept_name"),
        //                 List.of("dept_name_dept"));

        // Relation cross = engine.cartesianProduct(instructor, departmentRenamed);

        // int instrDept = cross.getAttrIndex("dept_name");
        // int deptDept = cross.getAttrIndex("dept_name_dept");
        // int budgetIdx = cross.getAttrIndex("budget");

        // Relation selected = engine.select(cross,
        //                 row -> row.get(instrDept).getAsString()
        //                                 .equals(row.get(deptDept).getAsString())
        //                                 && row.get(budgetIdx).getAsDouble() > 800000.0);

        // Relation qB = engine.project(selected, List.of("name", "building"));
        // qB.print();
        // System.out.println();

    }

}
