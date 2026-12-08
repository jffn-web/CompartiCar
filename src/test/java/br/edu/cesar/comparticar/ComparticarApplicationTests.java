package br.edu.cesar.comparticar;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:contexto;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","comparticar.demo=false"})
class ComparticarApplicationTests {

	@Test
	void contextLoads() {
	}

}
