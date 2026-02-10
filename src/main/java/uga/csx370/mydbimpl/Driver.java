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
    }

}
