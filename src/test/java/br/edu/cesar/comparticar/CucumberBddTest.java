package br.edu.cesar.comparticar;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
class CucumberBddTest {
    @Test void executarCenarios(){
        int resultado=io.cucumber.core.cli.Main.run(new String[]{
            "--fail-if-no-tests","--glue","br.edu.cesar.comparticar.bdd","--plugin","pretty",
            "--plugin","html:target/cucumber.html","classpath:features"
        },Thread.currentThread().getContextClassLoader());
        assertEquals(0,resultado,"Há cenário BDD com falha ou passo não implementado.");
    }
}
