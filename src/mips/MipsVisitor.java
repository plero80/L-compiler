package mips;

import ir.*;
import types.TypeClass;
import types.TypeClassVarDec;
import types.TypeList;


public class MipsVisitor {


    private final MipsGenerator mg = MipsGenerator.getInstance();
    private final MipsGloballabels mgl = MipsGloballabels.getInstance();
    private final MipsClassOffsets mco = MipsClassOffsets.getInstance();
    private final IrGenVisitor irv;
    private final Ir cmds;

    public MipsVisitor(Ir cmds,IrGenVisitor irv){
        this.cmds = cmds;
        this.irv = irv;
    }


    public void generate(){
        // Print constant strings to .data
		mg.init_string();


        IrCommand cmd = cmds.head;
        visit(cmd);


        for(IrCommandList cl = cmds.tail; cl != null ; cl = cl.tail){
            visit(cl.head);
        }
    }

    public void visit(IrCommand cmd){

        if(cmd instanceof IrCommandAllocate){
            visit((IrCommandAllocate) cmd);
        }
        else if(cmd instanceof IrCommandConstInt){
            visit((IrCommandConstInt) cmd);
        }
        else if(cmd instanceof IrCommandLabel){
            visit((IrCommandLabel) cmd);
        }
        else if(cmd instanceof IrCommandJumpLabel){
            visit((IrCommandJumpLabel) cmd);
        }
        else if(cmd instanceof IrCommandStore){
            visit((IrCommandStore) cmd);
        }
        else if(cmd instanceof IrCommandLoad){
            visit((IrCommandLoad) cmd);
        }
        else if(cmd instanceof IrCommandBinopAddIntegers){
            visit((IrCommandBinopAddIntegers) cmd);
        }
        else if(cmd instanceof IrCommandBinopSubIntegers){
            visit((IrCommandBinopSubIntegers) cmd);
        }
        else if(cmd instanceof IrCommandBinopMulIntegers){
            visit((IrCommandBinopMulIntegers) cmd);
        }
        else if(cmd instanceof IrCommandBinopDivIntegers){
            visit((IrCommandBinopDivIntegers) cmd);
        }
        else if(cmd instanceof IrCommandBinopEqIntegers){
            visit((IrCommandBinopEqIntegers) cmd);
        }
        else if(cmd instanceof IrCommandBinopLtIntegers){
            visit((IrCommandBinopLtIntegers) cmd);
        }
        else if(cmd instanceof IrCommandBinopGtIntegers){
            visit((IrCommandBinopGtIntegers) cmd);
        }
        else if(cmd instanceof IrCommandJumpIfEqToZero){
            visit((IrCommandJumpIfEqToZero) cmd);
        }
        else if(cmd instanceof IrCommandBinopEqStrings){
            visit((IrCommandBinopEqStrings) cmd);
        }
        else if(cmd instanceof IrCommandBinopAddStrings){
            visit((IrCommandBinopAddStrings) cmd);
        }
        else if(cmd instanceof IrCommandJal){
            visit((IrCommandJal) cmd);
        }
        else if(cmd instanceof IrCommandJr){
            visit((IrCommandJr) cmd);
        }
        else if(cmd instanceof IrCommandPrologue){
            visit((IrCommandPrologue) cmd);
        }
        else if(cmd instanceof IrCommandEpilogue){
            visit((IrCommandEpilogue) cmd);
        }
        else if(cmd instanceof IrCommandReturn){
            visit((IrCommandReturn) cmd);
        }
        else if(cmd instanceof IrCommandAdduSp){
            visit((IrCommandAdduSp) cmd);
        }
        else if(cmd instanceof IrCommandRestoreReturnVal){
            visit((IrCommandRestoreReturnVal) cmd);
        }
        else if(cmd instanceof IrCommandStoreStack){
            visit((IrCommandStoreStack) cmd);
        }
        else if(cmd instanceof IrCommandRuntime){
            visit((IrCommandRuntime) cmd);
        }
        else if(cmd instanceof IrCommandConstString){
            visit((IrCommandConstString) cmd);
        }
        else if(cmd instanceof IrCommandNewClass){
            visit((IrCommandNewClass) cmd);
        }
        else if(cmd instanceof IrCommandVirtualCall){
            visit((IrCommandVirtualCall) cmd);
        }
        else if(cmd instanceof IrCommandNewArray){
            visit((IrCommandNewArray) cmd);
        }
        else if(cmd instanceof IrCommandArrayAccess){
            visit((IrCommandArrayAccess) cmd);
        }
        else if(cmd instanceof IrCommandArrayElemAddress){
            visit((IrCommandArrayElemAddress) cmd);
        }
        else if(cmd instanceof IrCommandStoreField){
            visit((IrCommandStoreField) cmd);
        }
        else if(cmd instanceof IrCommandLoadRegister){
            visit((IrCommandLoadRegister) cmd);
        }
        else if(cmd instanceof IrCommandLoadSR){
            visit((IrCommandLoadSR) cmd);
        }
        else if(cmd instanceof IrCommandBoundCheck){
            visit((IrCommandBoundCheck) cmd);
        }
        else if(cmd instanceof IrCommandCheckNil){
            visit((IrCommandCheckNil) cmd);
        }
        else if(cmd instanceof IrCommandPrintString){
            visit((IrCommandPrintString) cmd);
        }
        else if(cmd instanceof IrCommandPrintInt){
            visit((IrCommandPrintInt) cmd);
        }
        else {
            throw new RuntimeException("MipsVisitor: unsupported IR command " + cmd.getClass().getName());
        }
    }

    


    // PrintInt and PrintString
    public void visit(IrCommandPrintString cmd){
        mg.printString(cmd.t);
    }
    public void visit(IrCommandPrintInt cmd){
        mg.printInt(cmd.t);;
    }


    // Calling runtime checks
    public void visit(IrCommandBoundCheck cmd){
        mg.bound_check(cmd.t.getSerialNumber());
    }

    public void visit(IrCommandCheckNil cmd){
        mg.nil_check(cmd.t.getSerialNumber());
    }


    // class functions

    public void visit(IrCommandNewClass cmd){
        mg.new_object(cmd.dst, cmd.size, cmd.className.name);
    }

    public void visit(IrCommandStoreField cmd){
        mg.store(cmd.offset + "($t" + cmd.lhs.getSerialNumber() + ")", cmd.rhs);
    }

    public void visit(IrCommandLoadRegister cmd){
        mg.load(cmd.dst, cmd.offset + "($t" + cmd.obj.getSerialNumber() + ")");
    }

    public void visit(IrCommandVirtualCall cmd){
        mg.jump_to_method(cmd.obj, mco.getOffset(cmd.clsName, cmd.funcName));
    }
    // Array functions 

    // Create new array
    public void visit(IrCommandNewArray cmd){
        mg.new_array(cmd.dst, cmd.t);
    }

    // Access to array element
    public void visit(IrCommandArrayAccess cmd){
        mg.array_access(cmd.dst, cmd.ptr, cmd.acc);
    }

    public void visit(IrCommandArrayElemAddress cmd){
        mg.get_array_offset(cmd.t1, cmd.t2, cmd.t3);
    }
    

    //Runtime code
    public void visit(IrCommandRuntime cmd){
        mg.bound_check_function();
        mg.division_with_zero_function();
        mg.string_equal_function();
        mg.string_length();
        mg.string_add_function();
        mg.nil_check_function();
        mg.array_access_check_function();
        mg.array_allocate_check();
    }

    //SP and FP adds
    public void visit(IrCommandAdduSp cmd){
        mg.sp_addi(cmd.size);
    }

    
    // For saving arguments before call
    public void visit(IrCommandStoreStack cmd){
        mg.store_stack(cmd.src);
    }

    // Prologue
    public void visit(IrCommandPrologue cmd){
        mg.prologue(cmd.numLocal);
    }


    // Epilogue
    public void visit(IrCommandEpilogue cmd){
        mg.epilogue();
    }

    // Save static memory (globals, etc.)
    public void visit(IrCommandAllocate cmd){
        if(cmd.varName==null){
            mg.allocate_no_label(cmd.valName);
        }
        else{
            mg.allocate(cmd.varName);
        }
        
    }


    // Assign constant int or string
    public void visit(IrCommandConstInt cmd){
        mg.li(cmd.t,cmd.value);
    }

    public void visit(IrCommandConstString cmd){
        mg.la(cmd.t,cmd.str_const);
    }

    // Creating label
    public void visit(IrCommandLabel cmd){
        if(cmd.labelName.equals("text"))
        {
            mg.output_text();
        }
        else
            mg.label(cmd.labelName);
    }


    // Return 

    public void visit(IrCommandReturn cmd){
        mg.return_val(cmd.t);
    }

    public void visit(IrCommandRestoreReturnVal cmd){
        mg.restore_val(cmd.t);
    }

    // Jumps
    public void visit(IrCommandJumpLabel cmd){
        mg.jump(cmd.labelName);
    }


    public void visit(IrCommandJal cmd){
        mg.jal(cmd.labelName);
    }


    public void visit(IrCommandJr cmd){
        mg.jr();
    }

    
    // Memory access
    public void visit(IrCommandStore cmd){
        mg.store(cmd.varName ,cmd.src);
    }


    public void visit(IrCommandLoad cmd){
        mg.load(cmd.dst, cmd.varName);
    }

    public void visit(IrCommandLoadSR cmd){
        mg.loadsr(cmd.sreg, cmd.varName);
    }

    // Operations
    // Integer
    public void visit(IrCommandBinopAddIntegers cmd){
        mg.add(cmd.dst, cmd.t1, cmd.t2);
    }
    public void visit(IrCommandBinopSubIntegers cmd){
        mg.sub(cmd.dst, cmd.t1, cmd.t2);
    }
    public void visit(IrCommandBinopMulIntegers cmd){
        mg.mul(cmd.dst, cmd.t1, cmd.t2);
    }
    public void visit(IrCommandBinopDivIntegers cmd){
        mg.div(cmd.dst, cmd.t1, cmd.t2);
    }

    // String
    public void visit(IrCommandBinopAddStrings cmd){
        mg.add_string(cmd.dst, cmd.t1, cmd.t2);
    }


    // Compare

    // Integers
    public void visit(IrCommandBinopEqIntegers cmd){
        mg.eq_int(cmd.dst, cmd.t1, cmd.t2);
    }
    // Integer comparisons
    public void visit(IrCommandBinopLtIntegers cmd){
        mg.lt_int(cmd.dst, cmd.t1, cmd.t2);
    }

    public void visit(IrCommandBinopGtIntegers cmd){
        mg.gt_int(cmd.dst, cmd.t1, cmd.t2);
    }

    // Branch if temp == 0
    public void visit(IrCommandJumpIfEqToZero cmd){
        mg.beqz(cmd.t, cmd.labelName);
    }

    // Strings
    public void visit(IrCommandBinopEqStrings cmd){
        mg.string_equal(cmd.dst, cmd.t1, cmd.t2);
    }
}