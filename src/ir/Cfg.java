package ir;

import java.util.*;

public final class Cfg
{
    public final List<IrCommand> commands;                 
    public final List<List<Integer>> succ;                 
    public final List<List<Integer>> pred;                 
    public final Map<String, Integer> labelToIndex;        

    private Cfg(List<IrCommand> commands,
                List<List<Integer>> succ,
                List<List<Integer>> pred,
                Map<String, Integer> labelToIndex)
    {
        this.commands = commands;
        this.succ = succ;
        this.pred = pred;
        this.labelToIndex = labelToIndex;
    }

    public static Cfg buildFromIr(Ir ir)
    {
        List<IrCommand> cmds = ir.toList();
        return buildFromCommands(cmds);
    }

    public static Cfg buildFromCommands(List<IrCommand> cmds)
    {
        int n = (cmds == null) ? 0 : cmds.size();

        
        Map<String, Integer> labelMap = new HashMap<>();
        for (int i = 0; i < n; i++)
        {
            IrCommand c = cmds.get(i);
            if (c instanceof IrCommandLabel)
            {
                String name = ((IrCommandLabel) c).labelName;
                labelMap.put(name, i);
            }
        }

        
        List<List<Integer>> succ = new ArrayList<>(n);
        List<List<Integer>> pred = new ArrayList<>(n);
        for (int i = 0; i < n; i++)
        {
            succ.add(new ArrayList<>());
            pred.add(new ArrayList<>());
        }

        
        class Edge {
            void add(int from, int to) {
                if (to < 0 || to >= n) return;
                if (!succ.get(from).contains(to)){
                    succ.get(from).add(to);
                    pred.get(to).add(from);
                }
                
            }
        }
        Edge edge = new Edge();

        
        for (int i = 0; i < n; i++)
        {
            IrCommand c = cmds.get(i);

            
            if (c instanceof IrCommandJumpLabel)
            {
                String target = ((IrCommandJumpLabel) c).labelName;
                Integer j = labelMap.get(target);
                if (j != null) edge.add(i, j);
                continue;
            }

            
            if (c instanceof IrCommandJumpIfEqToZero)
            {
                String target = ((IrCommandJumpIfEqToZero) c).labelName;
                Integer j = labelMap.get(target);

                
                edge.add(i, i + 1);

                
                if (j != null) edge.add(i, j);

                continue;
            }

            if(!(c instanceof IrCommandReturn)){
                edge.add(i, i + 1);
            }
            
        }

        return new Cfg(cmds, succ, pred, labelMap);
    }
}
