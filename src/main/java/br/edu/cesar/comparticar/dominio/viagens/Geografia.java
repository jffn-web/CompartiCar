package br.edu.cesar.comparticar.dominio.viagens;
import br.edu.cesar.comparticar.dominio.entidades.Ponto;
import static br.edu.cesar.comparticar.dominio.Regras.exigir;
public final class Geografia {
    private Geografia(){}
    public static double metros(Ponto a,Ponto b){
        exigir(a.getLatitude()!=null&&a.getLongitude()!=null&&b.getLatitude()!=null&&b.getLongitude()!=null,"Confirme a localização no mapa para verificar o limite de 3 km.");
        double dlat=Math.toRadians(b.getLatitude()-a.getLatitude()),dlon=Math.toRadians(b.getLongitude()-a.getLongitude());
        double h=Math.pow(Math.sin(dlat/2),2)+Math.cos(Math.toRadians(a.getLatitude()))*Math.cos(Math.toRadians(b.getLatitude()))*Math.pow(Math.sin(dlon/2),2);
        return 6371000*2*Math.asin(Math.sqrt(Math.max(0,Math.min(1,h))));
    }
}
