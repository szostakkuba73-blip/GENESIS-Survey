package pl.genesis.survey;
import android.app.Notification;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
public class SurveyListener extends NotificationListenerService {
    @Override public void onListenerConnected(){super.onListenerConnected(); StatusBarNotification[] all=getActiveNotifications();if(all!=null)for(StatusBarNotification n:all)onNotificationPosted(n);}
    @Override public void onNotificationPosted(StatusBarNotification n){
        if(n==null || SurveyLogic.name(n.getPackageName())==null || (n.getNotification().flags & Notification.FLAG_GROUP_SUMMARY)!=0)return;
        Bundle e=n.getNotification().extras;if(e==null)return;
        String s=str(e.getCharSequence(Notification.EXTRA_TITLE))+" "+str(e.getCharSequence(Notification.EXTRA_TEXT))+" "+str(e.getCharSequence(Notification.EXTRA_BIG_TEXT));
        if(!SurveyLogic.looksLikeSurvey(s))return;
        Store.upsert(this,Store.item(n.getKey(),n.getPackageName(),SurveyLogic.money(s),SurveyLogic.minutes(s),n.getPostTime()));
    }
    private String str(CharSequence s){return s==null?"":s.toString();}
}
