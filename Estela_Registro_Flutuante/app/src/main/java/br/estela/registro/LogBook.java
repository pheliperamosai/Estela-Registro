package br.estela.registro;
import java.util.*;
import java.time.Instant;

// Pure Java: no game or Android dependencies.
public final class LogBook {
    public static final String HEADER="data_utc,perfil,mira,tipo,dano,percentual_capa";
    public static final String[] FPS={"Normal","Alto","Alto + quadros"};
    public static final String[] AIM={"Sem mira","2x","4x","Ponto vermelho","AWM"};
    private final ArrayList<String> rows=new ArrayList<>();
    public LogBook(String csv){ if(csv!=null) for(String row:csv.split("\\r?\\n")) if(!row.isEmpty()&&!row.equals(HEADER)) rows.add(row); }
    public void add(int fps,int aim,String kind,String damage,String rate){
        if(fps<0||fps>=FPS.length||aim<0||aim>=AIM.length) throw new IllegalArgumentException("Perfil invalido");
        if(!Arrays.asList("capa","corpo","erro","lote").contains(kind)) throw new IllegalArgumentException("Tipo invalido");
        if(kind.equals("lote")){
            damage=damage.trim(); rate=rate.trim().replace(',','.');
            if(damage.isEmpty()&&rate.isEmpty()) throw new IllegalArgumentException("Informe dano ou porcentagem");
            if(!damage.isEmpty()&&(!damage.matches("[0-9]+")||Long.parseLong(damage)<0)) throw new IllegalArgumentException("Dano invalido");
            if(!rate.isEmpty()&&(!rate.matches("[0-9]+(\\.[0-9]+)?")||Double.parseDouble(rate)>100)) throw new IllegalArgumentException("Porcentagem entre 0 e 100");
        }else{damage=""; rate="";}
        rows.add(Instant.now()+","+FPS[fps]+","+AIM[aim]+","+kind+","+damage+","+rate);
    }
    public boolean undo(){ if(rows.isEmpty())return false; rows.remove(rows.size()-1); return true; }
    public int[] counts(int fps,int aim){ int[] c=new int[4]; for(String row:rows){ String[] v=row.split(",",-1); if(v.length!=6||!v[1].equals(FPS[fps])||!v[2].equals(AIM[aim]))continue; switch(v[3]){case "capa":c[0]++;break;case "corpo":c[1]++;break;case "erro":c[2]++;break;case "lote":c[3]++;break;} }return c; }
    public int size(){return rows.size();}
    public String csv(){return HEADER+"\n"+String.join("\n",rows)+(rows.isEmpty()?"":"\n");}
}
