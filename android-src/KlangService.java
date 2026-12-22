package __PACKAGE__;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;

/**
 * Vordergrunddienst, solange Klang laeuft (seit v1.6).
 *
 * Der Klang entsteht im WebView der App. Geht das Display aus oder wechselt
 * man in eine andere App, darf Android den Prozess sonst einfrieren (ab
 * Android 14 nach wenigen Sekunden) oder beenden. Ein Dienst vom Typ
 * mediaPlayback mit einer ruhigen Benachrichtigung verhindert das. Er tut
 * selbst nichts, er haelt nur die App am Leben.
 *
 * Gestartet und beendet wird er aus der Web-App ueber
 * KrAndroid.setBackground(on), gekoppelt an den Zustand des AudioContext.
 * Die Quelle liegt in klangraum\android-src und wird von build.ps1 ins
 * generierte Projekt kopiert (Manifest-Eintraege setzt ebenfalls build.ps1).
 */
public class KlangService extends Service {
    private static final String CHANNEL = "klang";
    private static final int ID = 1;
    private static volatile boolean running = false;
    private static volatile boolean wanted = false;

    public static boolean isRunning() {
        return running;
    }

    static void set(Context context, boolean on) {
        Context app = context.getApplicationContext();
        Intent intent = new Intent(app, KlangService.class);
        wanted = on;
        if (!on) {
            // Noch nicht bei startForeground angekommen: dann beendet onStartCommand den Dienst selbst.
            // Ein stopService dazwischen laesst Android die App abstuerzen.
            if (running) app.stopService(intent);
            return;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            app.startForegroundService(intent);
        } else {
            app.startService(intent);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Notification n = buildNotification();
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(ID, n);
        }
        running = true;
        if (!wanted) stopSelf();
        return START_NOT_STICKY;
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        stopSelf();
    }

    @Override
    public void onDestroy() {
        running = false;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private Notification buildNotification() {
        Intent open = getPackageManager().getLaunchIntentForPackage(getPackageName());
        int piFlags = Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0;
        PendingIntent pi = open == null ? null : PendingIntent.getActivity(this, 0, open, piFlags);
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel ch = new NotificationChannel(CHANNEL, "Wiedergabe", NotificationManager.IMPORTANCE_LOW);
            ch.setShowBadge(false);
            nm.createNotificationChannel(ch);
            b = new Notification.Builder(this, CHANNEL);
        } else {
            b = new Notification.Builder(this);
        }
        b.setContentTitle("Klangraum")
            .setContentText("Klang läuft")
            .setSmallIcon(getApplicationInfo().icon)
            .setOngoing(true);
        if (pi != null) b.setContentIntent(pi);
        return b.build();
    }
}
