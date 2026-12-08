package br.edu.cesar.comparticar;
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;
class ArquiteturaTest {
    @Test void nucleoNaoDependeDeSpringOuJpa() throws Exception {
        for(String camada:new String[]{"dominio","aplicacao"})try(var arquivos=Files.walk(Path.of("src/main/java/br/edu/cesar/comparticar",camada))){
            for(Path arquivo:arquivos.filter(p->p.toString().endsWith(".java")).toList()){
                String texto=Files.readString(arquivo);
                assertFalse(texto.contains("import org.springframework") || texto.contains("import jakarta.persistence") || texto.contains("import br.edu.cesar.comparticar.infraestrutura"),arquivo.toString());
            }
        }
    }
}
