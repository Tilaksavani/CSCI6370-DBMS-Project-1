package uga.csx370.mydbimpl;

import java.util.List;
import java.util.ArrayList;

import uga.csx370.mydb.Predicate;
import uga.csx370.mydb.RA;
import uga.csx370.mydb.Relation;
import uga.csx370.mydb.Cell;
import uga.csx370.mydb.RelationBuilder;
import uga.csx370.mydb.Type;

public class RAImpl implements RA {

    @Override
    public Relation select(Relation rel, Predicate p) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'select'");
    }

    @Override
    public Relation project(Relation rel, List<String> attrs) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'project'");
    }

    @Override
    public Relation union(Relation rel1, Relation rel2) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'union'");
    }

    @Override
    public Relation intersect(Relation rel1, Relation rel2) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'intersect'");
    }

    @Override
    public Relation diff(Relation rel1, Relation rel2) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'diff'");
    }

    @Override
    public Relation rename(Relation rel, List<String> origAttr, List<String> renamedAttr) {
        if (origAttr.size() != renamedAttr.size()) {
            throw new IllegalArgumentException("Attribute lists must have same size");
        }

        List<String> newAttrNames = new ArrayList<>();
        for (String attr : rel.getAttrs()) {
            int idx = origAttr.indexOf(attr);
            if (idx != -1) {
                newAttrNames.add(renamedAttr.get(idx));
            } else {
                newAttrNames.add(attr);
            }
        }

        List<Type> newAttrTypes = new ArrayList<>(rel.getTypes());

        Relation newRel = new RelationBuilder()
                .attributeNames(newAttrNames)
                .attributeTypes(newAttrTypes)
                .build();

        for (int i = 0; i < rel.getSize(); i++) {
            newRel.insert(rel.getRow(i));
        }

        return newRel;
    }

    @Override
    public Relation cartesianProduct(Relation rel1, Relation rel2) {
        // 1) attribute names
        List<String> newAttrNames = new ArrayList<>();

        for (String attr : rel1.getAttrs()) {
            newAttrNames.add(attr);
        }

        for (String attr : rel2.getAttrs()) {
            newAttrNames.add("R2_" + attr);
        }

        // 2) attribute types
        List<Type> newAttrTypes = new ArrayList<>();
        newAttrTypes.addAll(rel1.getTypes());
        newAttrTypes.addAll(rel2.getTypes());

        // 3) new empty relation
        Relation result = new RelationBuilder()
                .attributeNames(newAttrNames)
                .attributeTypes(newAttrTypes)
                .build();

        // 4)combining rows
        for (int i = 0; i < rel1.getSize(); i++) {
            List<Cell> row1 = rel1.getRow(i);
            for (int j = 0; j < rel2.getSize(); j++) {
                List<Cell> row2 = rel2.getRow(j);

                List<Cell> newRow = new ArrayList<>();
                newRow.addAll(row1);
                newRow.addAll(row2);

                result.insert(newRow);
            }
        }

        return result;
    }

    @Override
    public Relation join(Relation rel1, Relation rel2) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'join'");
    }

    @Override
    public Relation join(Relation rel1, Relation rel2, Predicate p) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'join'");
    }

}