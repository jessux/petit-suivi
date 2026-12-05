package fr.bebe.suivi;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.widget.Toast;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import org.json.JSONArray;
import org.json.JSONObject;

/** On launch: if the latest GitHub release is newer, download its APK and hand it to the system installer. */
class Updater {
  static final String API = "https://api.github.com/repos/jessux/petit-suivi/releases/latest";
  static final String STATUS = "installStatus";

  static void check(final Activity a) {
    new Thread(new Runnable() { public void run() {
      try {
        JSONObject rel = new JSONObject(get(API));
        final String latest = rel.getString("tag_name").replaceFirst("^v", "");
        String current = a.getPackageManager().getPackageInfo(a.getPackageName(), 0).versionName;
        if (!newer(latest, current)) return;
        String url = null;
        JSONArray assets = rel.getJSONArray("assets");
        for (int i = 0; i < assets.length(); i++)
          if (assets.getJSONObject(i).getString("name").endsWith(".apk")) url = assets.getJSONObject(i).getString("browser_download_url");
        if (url == null) return;
        toast(a, "Mise à jour " + latest + " en cours de téléchargement…");
        install(a, url);
      } catch (Exception e) { /* offline or GitHub down: try again next launch */ }
    }}).start();
  }

  static boolean newer(String latest, String current) {
    String[] l = latest.split("\\."), c = current.split("\\.");
    for (int i = 0; i < Math.max(l.length, c.length); i++) {
      int x = i < l.length ? num(l[i]) : 0, y = i < c.length ? num(c[i]) : 0;
      if (x != y) return x > y;
    }
    return false;
  }
  static int num(String s) { try { return Integer.parseInt(s.replaceAll("\\D", "")); } catch (Exception e) { return 0; } }

  static String get(String url) throws Exception {
    HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
    c.setRequestProperty("Accept", "application/vnd.github+json");
    try (Scanner s = new Scanner(c.getInputStream(), "UTF-8").useDelimiter("\\A")) { return s.next(); }
  }

  static void install(Activity a, String url) throws Exception {
    PackageInstaller pi = a.getPackageManager().getPackageInstaller();
    int id = pi.createSession(new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL));
    try (PackageInstaller.Session s = pi.openSession(id)) {
      try (InputStream in = new URL(url).openStream(); OutputStream out = s.openWrite("app.apk", 0, -1)) {
        byte[] buf = new byte[65536];
        for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
        s.fsync(out);
      }
      // The installer reports back to MainActivity, which shows the "Mettre à jour ?" system screen.
      Intent cb = new Intent(a, MainActivity.class).setAction(STATUS);
      s.commit(PendingIntent.getActivity(a, 42, cb, PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT).getIntentSender());
    }
  }

  /** Called from MainActivity.onNewIntent with the installer's status. */
  static void onStatus(Activity a, Intent i) {
    int st = i.getIntExtra(PackageInstaller.EXTRA_STATUS, -999);
    if (st == PackageInstaller.STATUS_PENDING_USER_ACTION) a.startActivity((Intent) i.getParcelableExtra(Intent.EXTRA_INTENT));
    else if (st != PackageInstaller.STATUS_SUCCESS) toast(a, "Mise à jour impossible : " + i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE));
  }

  static void toast(final Activity a, final String m) {
    a.runOnUiThread(new Runnable() { public void run() { Toast.makeText(a, m, Toast.LENGTH_LONG).show(); } });
  }
}
