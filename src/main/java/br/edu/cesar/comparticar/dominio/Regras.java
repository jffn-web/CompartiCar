package br.edu.cesar.comparticar.dominio;

import java.time.LocalDateTime;

public final class Regras {
    private Regras() { }
    public static void exigir(boolean condicao, String mensagem) {
        if (!condicao) throw new IllegalArgumentException(mensagem);
    }
    public static String texto(String valor, int limite, String campo) {
        String texto = valor == null ? "" : valor.trim();
        exigir(!texto.isEmpty() && texto.length() <= limite,
            campo + " deve ter entre 1 e " + limite + " caracteres.");
        return texto;
    }
    public static void intervalo(LocalDateTime inicio, LocalDateTime fim, LocalDateTime agora) {
        exigir(inicio != null && fim != null, "Informe início e fim.");
        exigir(!inicio.isAfter(fim), "O início não pode ser posterior ao fim.");
        exigir(inicio.isAfter(agora), "A saída precisa estar no futuro.");
    }
    public static boolean sobrepoe(LocalDateTime a, LocalDateTime b, LocalDateTime c, LocalDateTime d) {
        return a.isBefore(d) && c.isBefore(b);
    }
}
