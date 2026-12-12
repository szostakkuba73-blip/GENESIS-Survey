package pl.genesis.survey;
import android.app.*;
import android.os.*;
import android.content.*;
import android.provider.Settings;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.graphics.Color;
import org.json.*;
import java.util.*;
import java.text.DateFormat;
public class MainActivity extends Activity {
    private LinearLayout body, summary, offers; private TextView status; private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable tick=new Runnable(){public void run(){refresh();handler.postDelayed(this,60000);}};
    @Override public void onCreate(Bundle b){super.onCreate(b);ScrollView sc=new ScrollView(this);body=new LinearLayout(this);body.setOrientation(1);body.setPadding(dp(18),dp(40),dp(18),dp(32));body.setBackgroundColor(Color.rgb(244,247,250));sc.setFillViewport(true);sc.addView(body);setContentView(sc);
        label(body,"GENESIS Survey",29);label(body,"Ankiety i zadania • wersja 2.0",15);status=label(body,"",15);
        button(body,"Agent automatyczny – zadania AI",()->startActivity(new Intent(this,AgentActivity.class)));
        button(body,"Włącz dostęp do powiadomień",()->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        label(body,"Dostęp jest szeroki w Androidzie, ale aplikacja filtruje tylko AttaPoll i Prime Opinion. Zapisuje lokalnie kwotę, czas i identyfikator, nie treść powiadomień.",14);
        button(body,"Otwórz AttaPoll",()->open(SurveyLogic.ATTA));button(body,"Otwórz Prime Opinion",()->open(SurveyLogic.PRIME));
        summary=section();button(body,"Dodaj faktycznie otrzymany zarobek",()->entry(true));button(body,"Dodaj ofertę ręcznie",()->entry(false));button(body,"Odśwież listę",this::refresh);
        offers=section();button(body,"Usuń zapisane dane",()->new AlertDialog.Builder(this).setTitle("Usunąć oferty i historię zarobków?").setNegativeButton("Anuluj",null).setPositiveButton("Usuń",(d,w)->{Store.save(this,"offers",new JSONArray());Store.save(this,"earnings",new JSONArray());refresh();}).show());
        label(body,"Kwoty w powiadomieniach są szacunkowe. Niektóre ankiety nie podają ceny ani czasu. Aplikacja nie wypełnia ankiet ani nie wypłaca pieniędzy.",14);
    }
    @Override protected void onResume(){super.onResume();handler.removeCallbacks(tick);tick.run();}
    @Override protected void onPause(){handler.removeCallbacks(tick);super.onPause();}
    private int dp(int x){return Math.round(getResources().getDisplayMetrics().density*x);}
    private LinearLayout section(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);body.addView(l);return l;}
    private TextView label(LinearLayout l,String s,int size){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(Color.rgb(25,36,52));v.setPadding(0,dp(6),0,dp(6));l.addView(v);return v;}
    private void button(LinearLayout l,String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setOnClickListener(v->r.run());l.addView(b,new LinearLayout.LayoutParams(-1,-2));}
    private void open(String pkg){Intent i=getPackageManager().getLaunchIntentForPackage(pkg);if(i==null)i=new Intent(Intent.ACTION_VIEW,Uri.parse("https://play.google.com/store/apps/details?id="+pkg));try{startActivity(i);}catch(ActivityNotFoundException e){Toast.makeText(this,"Nie znaleziono aplikacji ani przeglądarki.",Toast.LENGTH_LONG).show();}}
    private void refresh(){if(status==null||summary==null||offers==null)return;NotificationManager nm=getSystemService(NotificationManager.class);boolean enabled=nm.isNotificationListenerAccessGranted(new ComponentName(this,SurveyListener.class));status.setText(enabled?"Dostęp do powiadomień: włączony":"Dostęp do powiadomień: wyłączony");summary.removeAllViews();
        JSONArray a=Store.read(this,"earnings");long total=0,mins=0,today=0;Calendar day=Calendar.getInstance();day.set(Calendar.HOUR_OF_DAY,0);day.set(Calendar.MINUTE,0);day.set(Calendar.SECOND,0);day.set(Calendar.MILLISECOND,0);for(int j=0;j<a.length();j++){JSONObject o=a.optJSONObject(j);if(o==null)continue;int c=o.optInt("cents",0);total+=c;mins+=o.optInt("min",0);if(o.optLong("date")>=day.getTimeInMillis())today+=c;}
        label(summary,"Zarobki wpisane ręcznie",22);label(summary,"Dzisiaj: "+SurveyLogic.pln(today/100.0)+"   Łącznie: "+SurveyLogic.pln(total/100.0),18);label(summary,"Wpisy: "+a.length()+" • średnia: "+(mins>0?SurveyLogic.pln(total*0.6/mins)+"/h":"—"),15);
        if(a.length()>0)button(summary,"Historia zarobków",()->history());
        offers.removeAllViews();label(offers,"Ranking ofert",22);JSONArray items=Store.read(this,"offers");ArrayList<JSONObject> list=new ArrayList<>();for(int j=0;j<items.length();j++){JSONObject o=items.optJSONObject(j);if(o!=null)list.add(o);}list.sort((x,y)->{int cmp=Double.compare(rate(y),rate(x));return cmp!=0?cmp:Long.compare(y.optLong("date"),x.optLong("date"));});
        if(list.isEmpty())label(offers,"Brak zapisanych ofert. Włącz powiadomienia w aplikacjach lub dodaj ofertę ręcznie.",15);
        for(int j=0;j<Math.min(list.size(),50);j++){JSONObject o=list.get(j);String pkg=o.optString("pkg");int c=o.optInt("cents",-1),m=o.optInt("min",-1);label(offers,(j+1)+". "+SurveyLogic.name(pkg)+" • "+(c>=0?SurveyLogic.pln(c/100.0):"kwota nieznana")+" • "+(m>0?m+" min":"czas nieznany"),17);label(offers,(rate(o)>=0?SurveyLogic.pln(rate(o))+"/h (szacunek)":"Brak danych do obliczenia")+"\n"+DateFormat.getDateTimeInstance(DateFormat.SHORT,DateFormat.SHORT).format(new Date(o.optLong("date")))+" • dostępność niepotwierdzona",13);LinearLayout row=new LinearLayout(this);offers.addView(row);button(row,"Otwórz",()->open(pkg));button(row,"Usuń",()->{Store.remove(this,"offers",o.optString("id"));refresh();});for(int k=0;k<row.getChildCount();k++)row.getChildAt(k).setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));}
    }
    private double rate(JSONObject o){return SurveyLogic.hourly(o.optInt("cents",-1),o.optInt("min",-1));}
    private void history(){JSONArray a=Store.read(this,"earnings");String[] entries=new String[a.length()];for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);entries[i]=SurveyLogic.name(o.optString("pkg"))+" • "+SurveyLogic.pln(o.optInt("cents")/100.0)+" • "+o.optInt("min")+" min";}new AlertDialog.Builder(this).setTitle("Historia – wybierz wpis, aby go usunąć").setItems(entries,(d,i)->new AlertDialog.Builder(this).setMessage("Usunąć wpis?").setNegativeButton("Nie",null).setPositiveButton("Tak",(x,y)->{Store.remove(this,"earnings",a.optJSONObject(i).optString("id"));refresh();}).show()).setPositiveButton("Zamknij",null).show();}
    private void entry(boolean earned){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(20),dp(8),dp(20),0);Spinner p=new Spinner(this);p.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"AttaPoll","Prime Opinion"}));l.addView(p);EditText money=new EditText(this);money.setHint("Kwota w zł, np. 2,50");money.setInputType(8194);l.addView(money);EditText mins=new EditText(this);mins.setHint("Czas w minutach");mins.setInputType(2);l.addView(mins);AlertDialog dialog=new AlertDialog.Builder(this).setTitle(earned?"Zapisz otrzymany zarobek":"Dodaj ofertę").setView(l).setNegativeButton("Anuluj",null).setPositiveButton("Zapisz",null).create();dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(w->{int c=SurveyLogic.parseMoney(money.getText().toString()),m;try{m=Integer.parseInt(mins.getText().toString());}catch(Exception e){m=-1;}if(c<0){money.setError("Podaj prawidłową kwotę");return;}if(m<=0||m>1440){mins.setError("Podaj od 1 do 1440 minut");return;}Store.add(this,earned?"earnings":"offers",Store.item(UUID.randomUUID().toString(),p.getSelectedItemPosition()==0?SurveyLogic.ATTA:SurveyLogic.PRIME,c,m,System.currentTimeMillis()));dialog.dismiss();refresh();}));dialog.show();}
}
