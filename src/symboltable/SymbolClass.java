package symboltable;
import java.util.*;


public class SymbolClass {

    private int count_field_offset;
    private int count_method_offset;


    public SymbolClass(){
        this.count_field_offset = 4;
        this.count_method_offset = 0;
    }

    public int getOffsetField(){
        int offset = count_field_offset;
        count_field_offset += 4;
        return offset;
    }

    public int getOffsetMethod(){
        int offset = count_method_offset;
        count_method_offset += 4;
        return offset;
    }


}