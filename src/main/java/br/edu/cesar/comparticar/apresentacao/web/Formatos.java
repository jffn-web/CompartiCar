package br.edu.cesar.comparticar.apresentacao.web;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.text.NumberFormat;
import java.util.Locale;
public class Formatos {
    public String dinheiro(long centavos){return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(BigDecimal.valueOf(centavos,2));}
    public String nota(double media){return String.format(Locale.forLanguageTag("pt-BR"),"%.1f",media);}
    public String data(LocalDateTime data){return data==null?"—":data.format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));}
}
