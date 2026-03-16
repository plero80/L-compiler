package mips;
    
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Map;
import java.util.Queue;
import java.util.ArrayDeque;

import ir.*;


public class MipsGloballabels {
        
    private final Map<String,String> runtime_labels;
    private final Queue<IrCommandConstString> str_consts;

    public MipsGloballabels(){
        runtime_labels = new HashMap<>();
        str_consts = new ArrayDeque<>();
    }

    
    // Hash functions
    public String getLabel(String label){
        return runtime_labels.get(label);
    }


    public void add(String label,String generated_label){
        runtime_labels.put(label,generated_label);
    }


    // Queue functions 
    public void add_queue(IrCommandConstString str){
        str_consts.add(str);   // or offer(str)
    }

    public IrCommandConstString poll_queue(){
        return str_consts.poll();
    }

    public IrCommandConstString peek_queue(){
        return str_consts.peek();
    }

    public boolean isQueueEmpty(){
        return str_consts.isEmpty();
    }

    // Get instance
    private static MipsGloballabels instance = null;
    
        public static MipsGloballabels getInstance()
        {
            if (instance == null)
            {
                instance = new MipsGloballabels();
            }
            return instance;
        }
}
