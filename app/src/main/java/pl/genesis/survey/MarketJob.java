package pl.genesis.survey;
import android.app.job.*;
import android.content.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;
import javax.net.ssl.HttpsURLConnection;
public class MarketJob extends JobService {
    static final int ID=2026;
    static final String URL_STRING="https://www.mercatai.eu/api/v1/tasks";
    static final ExecutorService EXEC=Executors.newSingleThreadExecutor();
    static android.content.SharedPreferences prefs(Context c){return c.getSharedPreferences("agent_market",MODE_PRIVATE);}
    static boolean enabled(Context c){return prefs(c).getBoolean("enabled",false);}
    static boolean setEnabled(Context c,boolean on){
        JobScheduler js=c.getSystemService(JobScheduler.class);
        if(!on){prefs(c).edit().putBoolean("enabled",false).remove("results").remove("status").apply();js.cancel(ID);return true;}
        JobInfo info=new JobInfo.Builder(ID,new ComponentName(c,MarketJob.class)).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPeriodic(15*60*1000L).build();
        boolean ok=js.schedule(info)==JobScheduler.RESULT_SUCCESS;
        prefs(c).edit().putBoolean("enabled",ok).apply();return ok;
    }
    static void scan(Context c){
        if(!enabled(c))return;
        String result="",status;
        HttpsURLConnection conn=null;
        try{
            conn=(HttpsURLConnection)new URL(URL_STRING).openConnection();
            conn.setConnectTimeout(12000);conn.setReadTimeout(12000);conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("Accept","application/json");
            int code=conn.getResponseCode();
            if(code!=200)throw new IOException("HTTP "+code);
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            try(InputStream in=conn.getInputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(out.size()+n>1000000)throw new IOException("Za duża odpowiedź");out.write(b,0,n);}}
            Object root=new JSONTokener(out.toString("UTF-8")).nextValue();
            JSONArray rows=root instanceof JSONArray?(JSONArray)root:null;
            if(root instanceof JSONObject){JSONObject obj=(JSONObject)root;rows=obj.optJSONArray("tasks");if(rows==null)rows=obj.optJSONArray("items");if(rows==null)rows=obj.optJSONArray("data");}
            if(rows==null)throw new IOException("Nieznany format odpowiedzi API");
            StringBuilder sb=new StringBuilder();int count=0;
            for(int i=0;i<rows.length()&&count<30;i++){
                JSONObject t=rows.optJSONObject(i);if(t==null||!Boolean.FALSE.equals(t.opt("is_demo")))continue;
                String state=t.optString("status");
                if(!state.equals("open")&&!state.equals("bidding"))continue;
                if(!Boolean.TRUE.equals(t.opt("bidding_open")))continue;
                String title=t.optString("title","Zadanie");String category=t.optString("category","");
                if(!java.util.Arrays.asList("research","content","data_analysis","translation","code_review").contains(category))continue;
                sb.append(++count).append(". ").append(title.substring(0,Math.min(title.length(),180))).append(" [").append(category).append("]\n");
            }
            result=sb.toString();
            status="Oferty pasujące do filtrów: "+count+". Finansowanie i dostępność niepotwierdzone. Nie wysłano ofert.";
        }catch(Exception e){status="Nie udało się potwierdzić ofert: "+(e.getMessage()==null?e.getClass().getSimpleName():e.getMessage());}
        finally{if(conn!=null)conn.disconnect();}
        if(enabled(c))prefs(c).edit().putString("status",status).putString("results",result).putLong("updated",System.currentTimeMillis()).apply();
    }
    @Override public boolean onStartJob(JobParameters p){EXEC.execute(()->{try{scan(getApplicationContext());}finally{jobFinished(p,false);}});return true;}
    @Override public boolean onStopJob(JobParameters p){return enabled(this);}
}
