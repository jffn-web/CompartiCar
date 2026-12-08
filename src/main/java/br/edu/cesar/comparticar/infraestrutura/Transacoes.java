package br.edu.cesar.comparticar.infraestrutura;

import br.edu.cesar.comparticar.infraestrutura.persistencia.TravaJpa;
import jakarta.persistence.*;
import java.util.function.Supplier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class Transacoes {
    @PersistenceContext private EntityManager em;
    @Transactional public void preparar() {
        if(em.find(TravaJpa.class,1L)==null){TravaJpa trava=new TravaJpa();trava.id=1L;em.persist(trava);}
    }
    @Transactional public <T> T alterar(Supplier<T> trabalho) {
        // Uma única fila de escrita simplifica a proteção de vagas e saldos nesta aplicação acadêmica.
        em.find(TravaJpa.class,1L,LockModeType.PESSIMISTIC_WRITE);
        return trabalho.get();
    }
    @Transactional(readOnly=true) public <T> T ler(Supplier<T> trabalho) { return trabalho.get(); }
}
