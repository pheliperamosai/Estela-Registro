import br.estela.registro.ResultReader;
public class TestOCR {
    static int checks;
    static void check(boolean yes){checks++;if(!yes)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        var a=ResultReader.parse("Dano total: 1.390\nTaxa de acertos na cabeça: 60,00%");
        check(a!=null&&a.damage.equals("1390")&&a.rate.equals("60"));
        check(a.equals(ResultReader.parse("DANO\n1390\nACERTOS NA CABEÇA\n60.0%")));
        check(ResultReader.parse("Dano 1390\nTaxa de acerto na cabeça 1667%") == null);
        check(ResultReader.parse("1390\n60%") == null);
        check(ResultReader.parse("Dano 1390\nTaxa de acerto na cabeça 60") == null);
        check(ResultReader.parse("Dano 1390\nDano 1400\nTaxa de acerto na cabeça 60%") == null);
        check(ResultReader.parse("Dano 1390\nTaxa de acerto na cabeça 60%\nTaxa de acerto na cabeça 50%") == null);
        check(ResultReader.parse("Damage dealt: 1,214\nHeadshot rate: 75.00%") != null);
        check(ResultReader.parse("Dano 0\nTaxa de acerto na cabeça 0%") != null);
        check(ResultReader.parse("Dano 100000000\nTaxa de acerto na cabeça 100%") == null);
        var g=new ResultReader.Gate();
        check(g.accept(a,"0:0")==null);check(a.equals(g.accept(a,"0:0")));check(g.accept(a,"0:0")==null);
        check(g.accept(null,"0:0")==null);check(g.accept(a,"0:0")==null);check(g.accept(a,"0:0")==null);
        check(g.accept(null,"0:0")==null);check(g.accept(null,"0:0")==null);check(g.accept(null,"0:0")==null);
        check(g.accept(a,"1:0")==null);check(a.equals(g.accept(a,"1:0")));
        var b=ResultReader.parse("Dano 1214\nTaxa de acerto na cabeça 75%");
        check(g.accept(b,"1:0")==null);check(g.accept(b,"2:0")==null);check(b.equals(g.accept(b,"2:0")));
        g.resetPending();check(g.accept(a,"2:0")==null);check(a.equals(g.accept(a,"2:0")));
        System.out.println("PASS: "+checks+" OCR parser/gate checks (synthetic text only)");
    }
}
