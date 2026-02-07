package uga.csx370.mydbimpl;

import java.util.List;

import uga.csx370.mydb.Predicate;
import uga.csx370.mydb.RA;
import uga.csx370.mydb.Relation;

public class RAImpl implements RA {

    @Override
    public Relation select(Relation rel, Predicate p) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'select'");
    }

    @Override
    public Relation project(Relation rel, List<String> attrs) {
        // PROJECT implementation
        if (rel == null) {
            throw new IllegalArgumentException("Relation cannot be null");
        }
        if (attrs == null || attrs.isEmpty()) {
            throw new IllegalArgumentException("Attribute list cannot be null or empty");
        }
        
        // Check all attributes exist
        for (String attr : attrs) {
            if (!rel.hasAttr(attr)) {
                throw new IllegalArgumentException("Attribute '" + attr + "' not found in relation");
            }
        }
        
        // Get indices and types of requested attributes
        List<Integer> attrIndices = new ArrayList<>();
        List<Type> newTypes = new ArrayList<>();
        
        for (String attr : attrs) {
            int idx = rel.getAttrIndex(attr);
            attrIndices.add(idx);
            newTypes.add(rel.getTypes().get(idx));
        }
        
        // Create new relation
        RelationBuilder builder = new RelationBuilder()
            .attributeNames(attrs)
            .attributeTypes(newTypes);
        Relation result = builder.build();
        
        // Use set to eliminate duplicates
        Set<String> seenRows = new HashSet<>();
        
        for (int i = 0; i < rel.getSize(); i++) {
            List<Cell> originalRow = rel.getRow(i);
            List<Cell> newRow = new ArrayList<>();
            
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
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'rename'");
    }

    @Override
    public Relation cartesianProduct(Relation rel1, Relation rel2) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'cartesianProduct'");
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
