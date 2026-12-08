import com.google.inject.Injector;
import java.nio.file.*;
import org.contextmapper.dsl.ContextMappingDSLStandaloneSetup;
import org.eclipse.emf.common.util.URI;
import org.eclipse.xtext.resource.XtextResourceSet;
import org.eclipse.xtext.validation.*;
import org.eclipse.xtext.util.CancelIndicator;
import org.eclipse.xtext.diagnostics.Severity;

/** Parser e validador oficiais do Context Mapper; não faz parte da aplicação web. */
public class ValidarCml {
 public static void main(String[] args)throws Exception{
  Path caminho=Path.of(args.length==0?"docs/modelo.cml":args[0]).toAbsolutePath();
  Injector inj=new ContextMappingDSLStandaloneSetup().createInjectorAndDoEMFRegistration();
  var recursos=inj.getInstance(XtextResourceSet.class);var recurso=recursos.getResource(URI.createFileURI(caminho.toString()),true);
  var problemas=inj.getInstance(IResourceValidator.class).validate(recurso,CheckMode.ALL,CancelIndicator.NullImpl);
  System.out.println("Context Mapper DSL 6.12.0 - parser e validação semântica");
  System.out.println("Modelo: "+caminho.getFileName());
  System.out.println("SHA-256: "+java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(caminho))));
  for(var p:problemas)System.out.println(p.getSeverity()+" linha "+p.getLineNumber()+": "+p.getMessage());
  long erros=problemas.stream().filter(p->p.getSeverity()==Severity.ERROR).count(),avisos=problemas.stream().filter(p->p.getSeverity()==Severity.WARNING).count();
  System.out.println("Resultado: "+erros+" erro(s), "+avisos+" aviso(s).");if(erros>0)System.exit(1);
 }
}
