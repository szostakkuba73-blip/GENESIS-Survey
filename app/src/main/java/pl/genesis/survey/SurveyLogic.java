package pl.genesis.survey;
import java.util.regex.*;
import java.util.Locale;
import java.math.BigDecimal;
import java.math.RoundingMode;
public final class SurveyLogic {
    public static final String ATTA = "com.requapp.requ", PRIME = "com.primeopinion.appname";
    private static final Pattern MONEY = Pattern.compile("(?iu)(?<![\\d.,-])(\\d{1,5}(?:[.,]\\d{1,2})?)\\s*(?:zł|PLN)(?!\\p{L})|(?:PLN|zł)\\s*(\\d{1,5}(?:[.,]\\d{1,2})?)(?![\\d.,])");
    private static final Pattern TIME = Pattern.compile("(?iu)(?<![\\d.,-])(\\d{1,3})\\s*(?:minut(?:a|y)?|minutes?|min\\.?)(?!\\p{L})");
    public static String name(String p) { return ATTA.equals(p)?"AttaPoll":PRIME.equals(p)?"Prime Opinion":null; }
    public static boolean looksLikeSurvey(String s) { return s.toLowerCase(Locale.ROOT).matches("(?s).*(ankiet|survey|sondaż|questionnaire|badani).*" ); }
    public static int money(String s) {
        Matcher m=MONEY.matcher(s); if(!m.find()) return -1;
        int a=parseMoney(m.group(1)!=null?m.group(1):m.group(2));
        while(m.find()) if(parseMoney(m.group(1)!=null?m.group(1):m.group(2))!=a) return -1;
        return a;
    }
    public static int minutes(String s) {
        Matcher m=TIME.matcher(s); if(!m.find()) return -1; int n=Integer.parseInt(m.group(1));
        while(m.find()) if(Integer.parseInt(m.group(1))!=n) return -1;
        return n>0?n:-1;
    }
    public static int parseMoney(String s) { try { int x=new BigDecimal(s.trim().replace(',','.')).setScale(2,RoundingMode.UNNECESSARY).movePointRight(2).intValueExact(); return x>=0?x:-1; } catch(Exception e){return -1;} }
    public static double hourly(int cents,int mins) { return cents>=0&&mins>0?60.0*cents/100.0/mins:-1; }
    public static String pln(double amount) { return String.format(Locale.forLanguageTag("pl-PL"),"%.2f zł",amount); }
}
