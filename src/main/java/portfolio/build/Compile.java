package portfolio.build;

import java.io.File;
import org.teavm.tooling.ConsoleTeaVMToolLog;
import org.teavm.tooling.TeaVMProblemRenderer;
import org.teavm.tooling.TeaVMTargetType;
import org.teavm.tooling.TeaVMTool;
import org.teavm.tooling.TeaVMToolException;
import org.teavm.tooling.TeaVMToolLog;
import org.teavm.vm.TeaVMOptimizationLevel;

/** Compiles portfolio.Portfolio, and all it uses, into portfolio.js for the browser. */
public final class Compile {
    private Compile() {
    }

    /** Takes the folder to write into. */
    public static void main(String[] args) throws TeaVMToolException {
        File site = new File(args[0]);
        TeaVMToolLog log = new ConsoleTeaVMToolLog(false);
        TeaVMTool tool = new TeaVMTool();
        tool.setClassLoader(Compile.class.getClassLoader());
        tool.setMainClass("portfolio.Portfolio");
        tool.setTargetType(TeaVMTargetType.JAVASCRIPT);
        tool.setTargetDirectory(site);
        tool.setTargetFileName("portfolio.js");
        tool.setOptimizationLevel(TeaVMOptimizationLevel.ADVANCED);
        tool.setObfuscated(true);
        tool.generate();
        TeaVMProblemRenderer.describeProblems(tool.getDependencyInfo().getCallGraph(), tool.getProblemProvider(), log);
        if (!tool.getProblemProvider().getSevereProblems().isEmpty()) {
            System.err.println("The code uses something that can't run in a browser. See above.");
            System.exit(1);
        }
        System.out.println("Wrote " + new File(site, "portfolio.js").getAbsolutePath());
    }
}
