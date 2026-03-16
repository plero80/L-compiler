package mips;

import java.util.HashMap;
import java.util.Map;

public class MipsClassOffsets {

    private final Map<String, Map<String, Integer>> field_offsets;

    private MipsClassOffsets() {
        this.field_offsets = new HashMap<>();
    }

    public void put(String clsName, String fieldName, int offset) {
        Map<String, Integer> cls_fields = field_offsets.get(clsName);

        if (cls_fields == null) {
            cls_fields = new HashMap<>();
            field_offsets.put(clsName, cls_fields);
        }

        cls_fields.put(fieldName, offset);
    }

    public int getOffset(String clsName, String fieldName) {
        Map<String, Integer> cls_fields = field_offsets.get(clsName);
        if (cls_fields == null || !cls_fields.containsKey(fieldName)) {
            throw new IllegalArgumentException(
                "No offset found for class '" + clsName + "', field '" + fieldName + "'"
            );
        }
        return cls_fields.get(fieldName);
    }

    private static MipsClassOffsets instance = null;

    public static MipsClassOffsets getInstance() {
        if (instance == null) {
            instance = new MipsClassOffsets();
        }
        return instance;
    }
}