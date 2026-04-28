package ir;

import temp.Temp;

import java.util.*;

/**
 * Backward liveness analysis.
 */
public final class LivenessDfa
{
    private LivenessDfa() {}

    public static final class State
    {
        public final HashSet<Temp> liveTemps;

        public State(HashSet<Temp> liveTemps)
        {
            this.liveTemps = liveTemps;
        }

        public static State empty()
        {
            return new State(new HashSet<>());
        }

        @Override
        public boolean equals(Object o)
        {
            if (!(o instanceof State)) return false;
            State other = (State) o;
            return liveTemps.equals(other.liveTemps);
        }

        @Override
        public int hashCode()
        {
            return liveTemps.hashCode();
        }

        @Override
        public String toString()
        {
            return liveTemps.toString();
        }
    }

    /** Holds the full liveness result for every command index. */
    public static final class Result
    {
        public final State[] in;
        public final State[] out;

        public Result(State[] in, State[] out)
        {
            this.in = in;
            this.out = out;
        }
    }

    public static Result analyze(Cfg cfg)
    {
        List<IrCommand> cmds = cfg.commands;
        int n = (cmds == null) ? 0 : cmds.size();

        State[] in  = new State[n];
        State[] out = new State[n];

        for (int i = 0; i < n; i++)
        {
            in[i]  = State.empty();
            out[i] = State.empty();
        }

        if (n == 0)
        {
            return new Result(in, out);
        }

        ArrayDeque<Integer> work = new ArrayDeque<>();
        for (int i = 0; i < n; i++) work.add(i);

        while (!work.isEmpty())
        {
            int i = work.removeFirst();

            // BACKWARD: OUT[i] = union of IN of successors
            State newOut = meetUnion(cfg.succ.get(i), in);

            // BACKWARD transfer: IN[i] = USE U (OUT - DEF)
            State newIn = transfer(cmds.get(i), newOut);

            boolean changed = !newIn.equals(in[i]) || !newOut.equals(out[i]);
            if (changed)
            {
                in[i] = newIn;
                out[i] = newOut;

                // Analysis is backward, propagate to predecessors
                List<Integer> preds = cfg.pred.get(i);
                if (preds != null)
                {
                    for (int p : preds) work.addLast(p);
                }
            }
        }

        return new Result(in, out);
    }

    private static State meetUnion(List<Integer> succs, State[] in)
    {
        HashSet<Temp> temps = new HashSet<>();
        if (succs != null)
        {
            for (int s : succs)
            {
                temps.addAll(in[s].liveTemps);
            }
        }
        return new State(temps);
    }

    /**
     * Liveness transfer:
     *   IN = USE U (OUT - DEF)
     *
     * We implement this by copying OUT and then:
     *   - remove defs (kills)
     *   - add uses
     */
    private static State transfer(IrCommand cmd, State out)
    {
        HashSet<Temp> temps = new HashSet<>(out.liveTemps);

        // ===== Commands with no temp effect =====
        if (cmd instanceof IrCommandAllocate) return new State(temps);
        if (cmd instanceof IrCommandJumpLabel) return new State(temps);
        if (cmd instanceof IrCommandLabel) return new State(temps);
        if (cmd instanceof IrCommandAdduSp) return new State(temps);


        // ===== Loads / moves =====
        if (cmd instanceof IrCommandLoad)
        {
            IrCommandLoad l = (IrCommandLoad) cmd;
            // dst := [var]
            temps.remove(l.dst); // DEF dst
            return new State(temps);
        }

        if (cmd instanceof IrCommandLoadRegister)
        {
            IrCommandLoadRegister l = (IrCommandLoadRegister) cmd;
            // dst := [obj + ...]
            temps.remove(l.dst); // DEF dst
            temps.add(l.obj);    // USE obj
            return new State(temps);
        }

        if (cmd instanceof IrCommandRestoreReturnVal)
        {
            IrCommandRestoreReturnVal r = (IrCommandRestoreReturnVal) cmd;
            // t := retval
            temps.remove(r.t); // DEF t
            return new State(temps);
        }

        if (cmd instanceof IrCommandNewClass)
        {
            IrCommandNewClass c = (IrCommandNewClass) cmd;
            // dst := new class
            temps.remove(c.dst); // DEF dst
            return new State(temps);
        }

        if (cmd instanceof IrCommandNewArray)
        {
            IrCommandNewArray a = (IrCommandNewArray) cmd;
            // dst := new array(obj)
            temps.remove(a.dst); // DEF dst
            temps.add(a.t);    // USE size / source temp
            return new State(temps);
        }

        // ===== Calls =====
        if (cmd instanceof IrCommandVirtualCall)
        {
            IrCommandVirtualCall v = (IrCommandVirtualCall) cmd;
            // at minimum, object is used
            temps.add(v.obj);
            return new State(temps);
        }

        // ===== Return =====
        if (cmd instanceof IrCommandReturn)
        {
            IrCommandReturn r = (IrCommandReturn) cmd;
            if (r.t != null) temps.add(r.t); // USE return value
            return new State(temps);
        }

        // ===== Stores =====
        if (cmd instanceof IrCommandStore)
        {
            IrCommandStore s = (IrCommandStore) cmd;
            temps.add(s.src); // USE src
            return new State(temps);
        }

        if (cmd instanceof IrCommandStoreStack)
        {
            IrCommandStoreStack s = (IrCommandStoreStack) cmd;
            temps.add(s.src); // USE src
            return new State(temps);
        }

        if (cmd instanceof IrCommandStoreField)
        {
            IrCommandStoreField s = (IrCommandStoreField) cmd;
            temps.add(s.lhs); // USE address/base
            temps.add(s.rhs); // USE value
            return new State(temps);
        }

        // ===== Runtime checks =====
        if (cmd instanceof IrCommandBoundCheck)
        {
            IrCommandBoundCheck c = (IrCommandBoundCheck) cmd;
            temps.add(c.t);
            return new State(temps);
        }

        if (cmd instanceof IrCommandCheckNil)
        {
            IrCommandCheckNil c = (IrCommandCheckNil) cmd;
            temps.add(c.t);
            return new State(temps);
        }

        // ===== Constants =====
        if (cmd instanceof IrCommandConstInt)
        {
            IrCommandConstInt c = (IrCommandConstInt) cmd;
            temps.remove(c.t); // DEF t
            return new State(temps);
        }

        if (cmd instanceof IrCommandConstString)
        {
            IrCommandConstString c = (IrCommandConstString) cmd;
            temps.remove(c.t); // DEF t
            return new State(temps);
        }

        // ===== Binary ops =====
        if (cmd instanceof IrCommandBinopAddIntegers)
        {
            IrCommandBinopAddIntegers b = (IrCommandBinopAddIntegers) cmd;
            setBy2Args(temps, b.dst, b.t1, b.t2);
            return new State(temps);
        }

        if (cmd instanceof IrCommandBinopSubIntegers)
        {
            IrCommandBinopSubIntegers b = (IrCommandBinopSubIntegers) cmd;
            setBy2Args(temps, b.dst, b.t1, b.t2);
            return new State(temps);
        }

        if (cmd instanceof IrCommandBinopMulIntegers)
        {
            IrCommandBinopMulIntegers b = (IrCommandBinopMulIntegers) cmd;
            setBy2Args(temps, b.dst, b.t1, b.t2);
            return new State(temps);
        }

        if (cmd instanceof IrCommandBinopDivIntegers)
        {
            IrCommandBinopDivIntegers b = (IrCommandBinopDivIntegers) cmd;
            setBy2Args(temps, b.dst, b.t1, b.t2);
            return new State(temps);
        }

        if (cmd instanceof IrCommandBinopEqIntegers)
        {
            IrCommandBinopEqIntegers b = (IrCommandBinopEqIntegers) cmd;
            setBy2Args(temps, b.dst, b.t1, b.t2);
            return new State(temps);
        }

        if (cmd instanceof IrCommandBinopLtIntegers)
        {
            IrCommandBinopLtIntegers b = (IrCommandBinopLtIntegers) cmd;
            setBy2Args(temps, b.dst, b.t1, b.t2);
            return new State(temps);
        }

        if (cmd instanceof IrCommandBinopGtIntegers)
        {
            IrCommandBinopGtIntegers b = (IrCommandBinopGtIntegers) cmd;
            setBy2Args(temps, b.dst, b.t1, b.t2);
            return new State(temps);
        }

        // ===== Arrays =====
        if (cmd instanceof IrCommandArrayAccess)
        {
            IrCommandArrayAccess a = (IrCommandArrayAccess) cmd;
            // dst := ptr[acc]
            setBy2Args(temps, a.dst, a.ptr, a.acc);
            return new State(temps);
        }

        if (cmd instanceof IrCommandArrayElemAddress)
        {
            IrCommandArrayElemAddress a = (IrCommandArrayElemAddress) cmd;
            setBy2Args(temps, a.t1, a.t2, a.t3);
            return new State(temps);
        }

        // ===== Branches =====
        if (cmd instanceof IrCommandJumpIfEqToZero)
        {
            IrCommandJumpIfEqToZero c = (IrCommandJumpIfEqToZero) cmd;
            temps.add(c.t); // USE condition temp
            return new State(temps);
        }

        // ===== Printing =====
        if (cmd instanceof IrCommandPrintInt)
        {
            IrCommandPrintInt p = (IrCommandPrintInt) cmd;
            temps.add(p.t); // USE printed temp
            return new State(temps);
        }

        if (cmd instanceof IrCommandPrintString)
        {
            IrCommandPrintString p = (IrCommandPrintString) cmd;
            temps.add(p.t); // USE printed temp
            return new State(temps);
        }

        // ===== String binary ops =====
        if (cmd instanceof IrCommandBinopEqStrings)
        {
            IrCommandBinopEqStrings b = (IrCommandBinopEqStrings) cmd;
            setBy2Args(temps, b.dst, b.t1, b.t2);
            return new State(temps);
        }

        if (cmd instanceof IrCommandBinopAddStrings)
        {
            IrCommandBinopAddStrings b = (IrCommandBinopAddStrings) cmd;
            setBy2Args(temps, b.dst, b.t1, b.t2);
            return new State(temps);
        }

        // ===== Field set =====
        if (cmd instanceof IrCommandFieldSet)
        {
            IrCommandFieldSet f = (IrCommandFieldSet) cmd;
            temps.add(f.obj); // USE object
            temps.add(f.val); // USE value
            return new State(temps);
        }

        // ===== Array bounds check =====
        if (cmd instanceof IrCommandCheckArrayAccess)
        {
            IrCommandCheckArrayAccess c = (IrCommandCheckArrayAccess) cmd;
            temps.add(c.t); // USE array pointer
            return new State(temps);
        }

        // Default conservative behavior: no extra uses/defs
        return new State(temps);
    }

    /**
     * Implements:
     *   dst := f(t1, t2)
     * so:
     *   kill dst, use t1,t2
     */
    private static void setBy2Args(HashSet<Temp> temps, Temp dst, Temp t1, Temp t2)
    {
        temps.remove(dst); // DEF
        temps.add(t1);     // USE
        temps.add(t2);     // USE
    }
}