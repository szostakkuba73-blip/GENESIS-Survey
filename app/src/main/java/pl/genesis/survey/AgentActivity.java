package pl.genesis.survey;
import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.widget.*;
import android.graphics.Color;
import java.util.*;
public class AgentActivity extends Activity {
    private LinearLayout body; private TextView status,results; private Switch monitor;
    private final Handler h=new Handler(Looper.getMainLooper());
    private final Runnable tick=new Runnable(){public void run(){refresh();h.postDelayed(this,3000);}};
    @Override public void onCreate(Bundle b){super.onCreate(b);
        ScrollView s=new ScrollView(this);body=new LinearLayout(this);body.setOrientation(1);body.setPadding(24,72,24,64);body.setBackgroundColor(Color.rgb(244,247,250));s.addView(body);setContentView(s);
        label("GENESIS • Agent 2.0",26);
        label("Automatyczne wyszukiwanie zadań AI (eksperymentalne). Bez opłat, logowania i składania ofert. Po włączeniu aplikacja wysyła żądanie HTTPS do Mercatai; nie wysyła danych ankiet ani profilu. Android może opóźniać sprawdzanie w tle.",15);
        monitor=new Switch(this);monitor.setText("Monitoruj oferty co ok. 15 minut");monitor.setTextColor(Color.BLACK);monitor.setChecked(MarketJob.enabled(this));body.addView(monitor);
        status=label("",15);results=label("",15);
        monitor.setOnCheckedChangeListener((v,on)->{if(!MarketJob.setEnabled(this,on)){v.setChecked(false);Toast.makeText(this,"Nie udało się zaplanować zadania",Toast.LENGTH_LONG).show();}if(on&&MarketJob.enabled(this))scan();refresh();});
        button("Sprawdź teraz",()->{if(MarketJob.enabled(this))scan();else Toast.makeText(this,"Najpierw włącz monitorowanie",Toast.LENGTH_SHORT).show();});
        button("Otwórz Mercatai",()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.mercatai.eu/ai-agents")));}catch(Exception e){Toast.makeText(this,"Brak przeglądarki",Toast.LENGTH_SHORT).show();}});
        label("Automatyczne narzędzia lokalne",22);
        label("Przetwarzanie tekstu bez AI i bez wysyłania danych. Wklej materiał, do którego masz prawa. Wynik nie jest płatnym zleceniem.",15);
        EditText input=new EditText(this);input.setHint("Wklej tekst");input.setMinLines(4);input.setGravity(48);body.addView(input);
        Spinner op=new Spinner(this);op.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Usuń powtarzające się linie","Posortuj linie alfabetycznie","Policz słowa i znaki"}));body.addView(op);
        TextView output=label("",15);output.setTextIsSelectable(true);
        button("Wykonaj zadanie",()->{String text=input.getText().toString();if(text.length()>100000){output.setText("Limit 100 000 znaków");return;}LinkedHashSet<String> unique=new LinkedHashSet<>();ArrayList<String> lines=new ArrayList<>();for(String line:text.split("\\R")){if(!line.trim().isEmpty()){lines.add(line.trim());unique.add(line.trim());}}switch(op.getSelectedItemPosition()){case 0:output.setText(String.join("\n",unique));break;case 1:lines.sort(String.CASE_INSENSITIVE_ORDER);output.setText(String.join("\n",lines));break;default:output.setText("Słowa: "+(text.trim().isEmpty()?0:text.trim().split("\\s+").length)+" | Znaki: "+text.codePointCount(0,text.length()));}});
        button("Kopiuj wynik",()->{ClipboardManager c=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);c.setPrimaryClip(ClipData.newPlainText("Wynik GENESIS",output.getText()));});
        label("Automatyczne przyjmowanie i dostarczanie płatnych zleceń nie jest aktywne. Wymaga zweryfikowanego konta, potwierdzonego finansowania i integracji wykonawczej. Ankiety konsumenckie nadal wykonujesz osobiście.",15);
    }
    private void scan(){MarketJob.EXEC.execute(()->MarketJob.scan(getApplicationContext()));status.setText("Sprawdzanie API…");}
    @Override public void onResume(){super.onResume();h.removeCallbacks(tick);tick.run();}
    @Override public void onPause(){h.removeCallbacks(tick);super.onPause();}
    private void refresh(){android.content.SharedPreferences p=MarketJob.prefs(this);status.setText(!MarketJob.enabled(this)?"Monitorowanie wyłączone":p.getString("status","Brak odpowiedzi API"));results.setText(p.getString("results",""));}
    private TextView label(String t,int size){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(Color.rgb(25,36,52));v.setPadding(0,12,0,12);body.addView(v);return v;}
    private void button(String t,Runnable r){Button b=new Button(this);b.setText(t);b.setAllCaps(false);b.setOnClickListener(v->r.run());body.addView(b);}
}
