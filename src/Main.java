import java.io.FileReader;
import java.io.PrintWriter;
import java.util.SortedSet;

import java_cup.runtime.Symbol;

import ast.*;
import mips.*;
import symboltable.*;


import ir.Ir;
import ir.Cfg;
import ir.LivenessDfa;
import ir.IrGenVisitor;
import ir.Ra;

public class Main {
    public static void main(String[] args) {
        String inputFileName  = (args.length > 0) ? args[0] : null;
        String outputFileName = (args.length > 1) ? args[1] : null;

        if (outputFileName == null) return;

        if (inputFileName == null) {
            try (PrintWriter out = new PrintWriter(outputFileName)) {
                out.print("ERROR");
            } catch (Exception ignore) {}
            return;
        }

        try (FileReader fileReader = new FileReader(inputFileName)) {
            Lexer lexer = new Lexer(fileReader);
            Parser parser = new Parser(lexer);

            Symbol res = parser.parse();
            AstDecList root = (AstDecList) res.value;

            SymbolTable map = SymbolTable.getInstance();
            Visitor visit = new Visitor(map);
            visit.visit(root);

            Ir.getInstance().clear();
            IrGenVisitor irGen = new IrGenVisitor(map);
            irGen.generate(root);

            Ra RegisterAllocator = new Ra();
            RegisterAllocator.allocate(LivenessDfa.analyze(Cfg.buildFromIr(Ir.getInstance())));

            MipsVisitor mipsvisit = new MipsVisitor(Ir.getInstance(),irGen);
            mipsvisit.generate();
            MipsGenerator.getInstance().finalizeFile();

        } catch (LexicalError e) {
            writeError(outputFileName, "ERROR");
        } catch (SyntaxError e) {
            writeError(outputFileName, "ERROR(" + e.line + ")");
        } catch (Exception e) {
            writeError(outputFileName, "ERROR");
        }
    }

    private static void writeError(String outputFileName, String msg) {
        try (PrintWriter out = new PrintWriter(outputFileName)) {
            out.print(msg);
        } catch (Exception ignore) {}
    }

}
