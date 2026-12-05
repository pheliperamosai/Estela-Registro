package br.estela.registro;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.*;

/** Recognizes explicit result labels only. Never infers from combat hit numbers. */
public final class ResultReader {
    private static final String DAMAGE="(?:dano(?:\\s+(?:total|causado|infligido))?|total\\s+de\\s+dano|total\\s+damage|damage\\s+dealt)";
    private static final String RATE="(?:(?:taxa|percentual|porcentagem)\\s+(?:de\\s+)?(?:acertos?\\s+(?:na|a)\\s+cabeca|tiros?\\s+(?:na|a)\\s+cabeca|headshots?|capas?)|headshot\\s+(?:rate|percentage)|(?:acertos?|tiros?)\\s+na\\s+cabeca)";
    private static final String GAP="[ \\t:–—-]*(?:\\n[ \\t]*)?";
    private static final Pattern D=Pattern.compile("(?m)^\\s*"+DAMAGE+GAP+"([0-9]{1,9}(?:[., ][0-9]{3})*)[ \\t]*$");
    private static final Pattern R=Pattern.compile("(?m)^\\s*"+RATE+GAP+"([0-9]{1,3}(?:[.,][0-9]{1,2})?)\\s*%[ \\t]*$");
    public static final class Result { public final String damage,rate; public Result(String d,String r){damage=d;rate=r;} @Override public boolean equals(Object o){return o instanceof Result && damage.equals(((Result)o).damage)&&rate.equals(((Result)o).rate);} @Override public int hashCode(){return java.util.Objects.hash(damage,rate);} }
    public static Result parse(String text){
        if(text==null)return null;
        String s=Normalizer.normalize(text,Normalizer.Form.NFD).replaceAll("\\p{M}+","").toLowerCase(Locale.ROOT).replace('\u00a0',' ');
        Matcher d=D.matcher(s),r=R.matcher(s);
        if(!d.find()||!r.find())return null;
        String raw=d.group(1).replaceAll("[., ]", ""), rate=r.group(1).replace(',','.');
        if(d.find()||r.find())return null;
        try{long n=Long.parseLong(raw);double p=Double.parseDouble(rate);if(n>99999999||p>100)return null;return new Result(Long.toString(n),java.math.BigDecimal.valueOf(p).stripTrailingZeros().toPlainString());}catch(NumberFormatException e){return null;}
    }
    /** Two matching consecutive reads; no duplicate while same result stays visible. */
    public static final class Gate {
        private Result pending,last; private int seen,missing; private String profile="";
        public Result accept(Result r,String key){
            if(!key.equals(profile)){profile=key;pending=null;seen=0;}
            if(r==null){pending=null;seen=0;if(++missing>=3)last=null;return null;}
            missing=0;if(r.equals(pending))seen++;else{pending=r;seen=1;}
            if(seen>=2&&!r.equals(last)){last=r;return r;}return null;
        }
        public void resetPending(){pending=null;seen=0;missing=0;}
    }
}
