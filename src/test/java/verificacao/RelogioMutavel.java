package verificacao;
import java.time.*;
public class RelogioMutavel extends Clock {
    private Instant instante=Instant.parse("2026-12-05T12:00:00Z");
    public ZoneId getZone(){return ZoneId.of("America/Recife");}
    public Clock withZone(ZoneId zone){return Clock.fixed(instante,zone);}
    public Instant instant(){return instante;}
    public void avancar(Duration tempo){instante=instante.plus(tempo);}
}
