import javax.tools.ToolProvider;
import java.nio.file.*;
public class CompileCore {
  public static void main(String[] args) throws Exception {
    var compiler = ToolProvider.getSystemJavaCompiler();
    if(compiler==null) throw new IllegalStateException("JDK compiler missing");
    Files.createDirectories(Path.of(args[0]));
    int result=compiler.run(null,null,null,"-d",args[0],"app/src/main/java/de/parip69/fotoguard/ExactContent.java","tests/ExactContentTest.java");
    if(result!=0) throw new IllegalStateException("Compilation failed: "+result);
  }
}
