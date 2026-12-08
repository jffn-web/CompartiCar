package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class ItemChecklist extends Entidade {
    private Long checklist;
    private String descricao = "";
    private boolean concluido;
    public Long getChecklist() { return checklist; }
    public void setChecklist(Long checklist) { this.checklist = checklist; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public boolean getConcluido() { return concluido; }
    public void setConcluido(boolean concluido) { this.concluido = concluido; }
}
