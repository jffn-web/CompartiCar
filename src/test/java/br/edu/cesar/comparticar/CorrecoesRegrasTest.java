package br.edu.cesar.comparticar;

import org.junit.jupiter.api.Test;
import verificacao.VerificacaoCorrecoes;

class CorrecoesRegrasTest {
    @Test void aceitarIntervalosDiferentesSemRelaxarCompatibilidade() { VerificacaoCorrecoes.horariosDiferentes(); }
    @Test void remarcarGrupoExpiradoComRevalidacao() { VerificacaoCorrecoes.remarcarExpirado(); }
    @Test void impedirDesativacaoComRegistroContestado() { VerificacaoCorrecoes.desativacaoComPendencia(); }
    @Test void preservarFavoritosAnterioresAoNovoFormulario() { VerificacaoCorrecoes.favoritosAntigos(); }
}
