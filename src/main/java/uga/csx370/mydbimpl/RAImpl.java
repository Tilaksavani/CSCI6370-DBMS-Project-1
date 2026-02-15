package uga.csx370.mydbimpl;

import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import uga.csx370.mydb.Predicate;
import uga.csx370.mydb.RA;
import uga.csx370.mydb.Relation;
import uga.csx370.mydb.Cell;
import uga.csx370.mydb.RelationBuilder;
import uga.csx370.mydb.Type;

public class RAImpl implements RA {

    @Override
    public Relation select(Relation rel, Predicate p) {
        if (rel == null || p == null) {
            throw new IllegalArgumentException("Relation and predicate cannot be null");
        } //if

        RelationBuilder builder = new RelationBuilder()
            .attributeNames(rel.getAttrs())
            .attributeTypes(rel.getTypes());
        Relation result = builder.build();

        for (int i = 0; i < rel.getSize(); i++) {
            if (p.check(rel.getRow(i))) {
                result.insert(rel.getRow(i));
            } //if
        } //for

        return result;
    } // Select

    @Override
    public Relation project(Relation rel, List<String> attrs) {
        // PROJECT implementation
        if (rel == null) {
            throw new IllegalArgumentException("Relation cannot be null");
        }
        if (attrs == null || attrs.isEmpty()) {
            throw new IllegalArgumentException("Attribute list cannot be null or empty");
        } //if
                
        // Check all attributes exist
        for (String attr : attrs) {
            if (!rel.hasAttr(attr)) {
                throw new IllegalArgumentException("Attribute '" + attr + "' not found in relation");
            } //if
        } //for
                
        // Get indices and types of requested attributes
        List<Integer> attrIndices = new ArrayList<>();
        List<Type> newTypes = new ArrayList<>();
                
        for (String attr : attrs) {
            int idx = rel.getAttrIndex(attr);
            attrIndices.add(idx);
            newTypes.add(rel.getTypes().get(idx));
        } //for
                
        // Create new relation
        RelationBuilder builder = new RelationBuilder()
            .attributeNames(attrs)
            .attributeTypes(newTypes);
        Relation result = builder.build();
                
        // Use set to eliminate duplicates
        Set<String> seenRows = new HashSet<>();
                
        for (int i = 0; i < rel.getSize(); i++) { //for
            List<Cell> originalRow = rel.getRow(i);
            List<Cell> newRow = new ArrayList<>(); //newRow
                    
                for (int idx : attrIndices) {
                    newRow.add(originalRow.get(idx));
                }
                    
                String rowKey = rowToString(newRow);
                    if (!seenRows.contains(rowKey)) {
                        seenRows.add(rowKey);
                        result.insert(newRow);
                    }
                }
                
        return result; 
    }

    @Override
    public Relation union(Relation rel1, Relation rel2) {
        // UNION implementation
        if (rel1 == null || rel2 == null) {
            throw new IllegalArgumentException("Relations cannot be null");
        }
        
        // Check union compatibility
        List<Type> types1 = rel1.getTypes();
        List<Type> types2 = rel2.getTypes();
        List<String> attrs1 = rel1.getAttrs();
        
        if (types1.size() != types2.size()) {
            throw new IllegalArgumentException("Relations have different number of columns");
        }
        
        for (int i = 0; i < types1.size(); i++) {
            if (!types1.get(i).equals(types2.get(i))) {
                throw new IllegalArgumentException("Column type mismatch at position " + i);
            }
        }
        
        // Create new relation with schema from rel1
        RelationBuilder builder = new RelationBuilder()
            .attributeNames(attrs1)
            .attributeTypes(types1);
        Relation result = builder.build();
        
        // Use set to eliminate duplicates
        Set<String> seenRows = new HashSet<>();
        
        // Add rows from rel1
        for (int i = 0; i < rel1.getSize(); i++) {
            List<Cell> row = rel1.getRow(i);
            String rowKey = rowToString(row);
            if (!seenRows.contains(rowKey)) {
                seenRows.add(rowKey);
                result.insert(row);
            }
        }
        
        // Add rows from rel2
        for (int i = 0; i < rel2.getSize(); i++) {
            List<Cell> row = rel2.getRow(i);
            String rowKey = rowToString(row);
            if (!seenRows.contains(rowKey)) {
                seenRows.add(rowKey);
                result.insert(row);
            }
        }
        
        return result;
    }
    
    // Helper method for duplicate checking
    private String rowToString(List<Cell> row) {
        StringBuilder sb = new StringBuilder();
        for (Cell cell : row) {
            switch (cell.getType()) {
                case INTEGER:
                    sb.append(cell.getAsInt()).append("|");
                    break;
                case DOUBLE:
                    sb.append(String.format("%.6f", cell.getAsDouble())).append("|");
                    break;
                case STRING:
                    sb.append(cell.getAsString()).append("|");
                    break;
            }
        }
        return sb.toString();
    }

    @Override
    public Relation intersect(Relation rel1, Relation rel2) {

           // schema compatibility check
           if (!rel1.getAttrs().equals(rel2.getAttrs()) || ! rel1.getTypes().equals(rel2.getTypes())) {
               throw new IllegalArgumentException("intersect: schema mismatch");
           }

           Relation result = new RelationBuilder()
                    .attributeNames(rel1.getAttrs())
                    .attributeTypes(rel1.getTypes())
                    .build();

           Set<List<Cell>> s2 = new HashSet<>();
           for (int i = 0; i < rel2.getSize(); i++) {
               s2.add(rel2.getRow(i));
           }

           Set<List<Cell>> added = new HashSet<>();
           for (int i = 0; i < rel1.getSize(); i++) {
               List<Cell> row = rel1.getRow(i);
               if (s2.contains(row) && added.add(row)) {
                  result.insert(row);
               }
           }

           return result;
     }

    @Override
    public Relation diff(Relation rel1, Relation rel2) {

           // schema compatibility check
           if (!rel1.getAttrs().equals(rel2.getAttrs()) || !rel1.getTypes().equals(rel2.getTypes())) {
                    throw new IllegalArgumentException("diff: schema mismatch");
           }

           Relation result = new RelationBuilder()
                    .attributeNames(rel1.getAttrs())
                    .attributeTypes(rel1.getTypes())
                    .build();

           Set<List<Cell>> s2 = new HashSet<>();
           for (int i = 0; i < rel2.getSize(); i++) {
                    s2.add(rel2.getRow(i));
           }

           Set<List<Cell>> added = new HashSet<>();
           for (int i = 0; i < rel1.getSize(); i++) {
                    List<Cell> row = rel1.getRow(i);
                    if (!s2.contains(row) && added.add(row)) {
                           result.insert(row);
                    }
           }

           return result;
    }

    @Override
    public Relation rename(Relation rel, List<String> origAttr, List<String> renamedAttr) {
        if (origAttr.size() != renamedAttr.size()) {
            throw new IllegalArgumentException("Attribute lists must have same size");
        }
        for (String attr : origAttr) {
            if (!rel.hasAttr(attr)) {
                throw new IllegalArgumentException("Attribute '" + attr + "' not present in relation");
            }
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
        if (rel1 == null || rel2 == null) {
            throw new IllegalArgumentException("Relations cannot be null");
        } //if

        if (hasCommonAttribute(rel1, rel2)) {
            throw new IllegalArgumentException("rel1 and rel2 have common attributes");
        } //if

        // 1) attribute names
        List<String> newAttrNames = new ArrayList<>();
        newAttrNames.addAll(rel1.getAttrs());
        newAttrNames.addAll(rel2.getAttrs());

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
        if (rel1 == null || rel2 == null) {
            throw new IllegalArgumentException("Relation(s) cannot be null");
        } //if

        List<String> attrs1 = rel1.getAttrs();
        List<String> attrs2 = rel2.getAttrs();
        List<String> common = new ArrayList<>();
        for (String a : attrs1) {
            if (rel2.hasAttr(a)) common.add(a);
        }
    
        // No common attributes 
        if (common.isEmpty()) {
            return cartesianProduct(rel1, rel2);
        }
    
        // all rel1 attrs, then rel2-only attrs
        List<String> resultAttrs = new ArrayList<>(attrs1);
        List<Type> resultTypes = new ArrayList<>(rel1.getTypes());
        List<Integer> appendFromRel2 = new ArrayList<>();
      
        for (int i = 0; i < attrs2.size(); i++) {
            if (!rel1.hasAttr(attrs2.get(i))) {
                resultAttrs.add(attrs2.get(i));
                resultTypes.add(rel2.getTypes().get(i));
                appendFromRel2.add(i);
            } //if
        } //for
    
        Relation result = new RelationBuilder()
                .attributeNames(resultAttrs)
                .attributeTypes(resultTypes)
                .build();
    
        for (int i = 0; i < rel1.getSize(); i++) {
            List<Cell> r1 = rel1.getRow(i);
            
            for (int j = 0; j < rel2.getSize(); j++) {
                List<Cell> r2 = rel2.getRow(j);
                boolean same = true;
                
                for (String a : common) {
                    if (!cellsEqual(r1.get(rel1.getAttrIndex(a)), r2.get(rel2.getAttrIndex(a)))) {
                        same = false;
                        break;
                    } //if
                } //for
                
                if (same) {
                    List<Cell> row = new ArrayList<>(r1);
                    for (int k : appendFromRel2) row.add(r2.get(k));
                    result.insert(row);
                } //if

            } //for
        } //for

        return result;
    } //join

    // helper method for join
    private boolean cellsEqual(Cell c1, Cell c2) {
        if (c1.getType() != c2.getType()) return false;
        
        switch (c1.getType()) {
            case INTEGER:  return c1.getAsInt() == c2.getAsInt();
            case DOUBLE:   return Double.compare(c1.getAsDouble(), c2.getAsDouble()) == 0;
            case STRING:   return c1.getAsString().equals(c2.getAsString());
            default:       return false;
        } //switch
    } //cellsEqual

    // helper method for join
    @Override
    public Relation join(Relation rel1, Relation rel2, Predicate p) {
        if (rel1 == null || rel2 == null || p == null) {
            throw new IllegalArgumentException("Relation and predicate cannot be null");
        } //if

        if (hasCommonAttribute(rel1, rel2)) {
            throw new IllegalArgumentException("rel1 and rel2 have common attributes");
        }

        Relation result = cartesianProduct(rel1, rel2);
        
        return select(result, p);
    }

    // helper method for join 
    private boolean hasCommonAttribute(Relation rel1, Relation rel2) {
        for (String attr : rel1.getAttrs()) {
            if (rel2.hasAttr(attr)) {
                return true;
            }
        }
        return false;
    }

}
