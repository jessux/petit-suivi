package fr.bebe.suivi;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

public class Widget extends AppWidgetProvider {
  static final String[] ACTIONS = {"feedG", "feedD", "bottle", "change", "sleep"};
  static final int[] BUTTONS = {R.id.bG, R.id.bD, R.id.bB, R.id.bC, R.id.bS};

  @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { m.updateAppWidget(ids, views(c)); }

  static RemoteViews views(Context c) {
    SharedPreferences p = c.getSharedPreferences("w", 0);
    RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
    v.setTextViewText(R.id.t1, p.getString("a", "Petit Suivi"));
    v.setTextViewText(R.id.t2, p.getString("b", "Ouvrez l’application pour commencer"));
    for (int i = 0; i < ACTIONS.length; i++) {
      Intent it = new Intent(c, MainActivity.class).setAction(ACTIONS[i]);
      v.setOnClickPendingIntent(BUTTONS[i], PendingIntent.getActivity(c, i, it, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
    }
    v.setOnClickPendingIntent(R.id.info, PendingIntent.getActivity(c, 9, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
    return v;
  }

  static void refresh(Context c, String a, String b) {
    c.getSharedPreferences("w", 0).edit().putString("a", a).putString("b", b).apply();
    AppWidgetManager.getInstance(c).updateAppWidget(new ComponentName(c, Widget.class), views(c));
  }
}