package pl.genesis.survey;
import android.content.*;
import org.json.*;
import java.util.*;
final class Store {
    private static android.content.SharedPreferences prefs(Context c){ return c.getSharedPreferences("survey_local",Context.MODE_PRIVATE); }
    static synchronized JSONArray read(Context c,String key){try{return new JSONArray(prefs(c).getString(key,"[]"));}catch(Exception e){return new JSONArray();}}
    static synchronized void save(Context c,String key,JSONArray a){prefs(c).edit().putString(key,a.toString()).apply();}
    static synchronized void add(Context c,String key,JSONObject o){JSONArray a=read(c,key); JSONArray b=new JSONArray(); b.put(o); for(int i=0;i<("earnings".equals(key)?a.length():Math.min(a.length(),499));i++){JSONObject old=a.optJSONObject(i);if(old!=null)b.put(old);}save(c,key,b);}
    static synchronized void upsert(Context c,JSONObject o){JSONArray a=read(c,"offers");JSONArray b=new JSONArray();b.put(o);for(int i=0;i<a.length()&&b.length()<500;i++){JSONObject old=a.optJSONObject(i);if(old!=null&&!old.optString("id").equals(o.optString("id")))b.put(old);}save(c,"offers",b);}
    static synchronized void remove(Context c,String key,String id){JSONArray a=read(c,key),b=new JSONArray();for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&!o.optString("id").equals(id))b.put(o);}save(c,key,b);}
    static JSONObject item(String id,String pkg,int cents,int min,long date){JSONObject o=new JSONObject();try{o.put("id",id);o.put("pkg",pkg);o.put("cents",cents);o.put("min",min);o.put("date",date);}catch(JSONException e){throw new IllegalStateException(e);}return o;}
}
