package symboltable;
import java.util.*;


public class SymbolFunc {

    private int count_local_offset;
    private int count_param_offset;


    public SymbolFunc(){
        this.count_local_offset = -44;
        this.count_param_offset = 8;
    }

    public int getOffsetLocal(){
        int offset = count_local_offset;
        count_local_offset -= 4;
        return offset;
    }

    public int getOffsetParam(){
       int offset = count_param_offset;
        count_param_offset += 4;
        return offset;
    }

    public int getFrameOffset(){
        return -1*this.count_local_offset - 44;
    }

}