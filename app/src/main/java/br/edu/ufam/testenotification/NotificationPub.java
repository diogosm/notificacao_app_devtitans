package br.edu.ufam.testenotification;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

public class NotificationPub extends BroadcastReceiver {

    public static String ID = "notification-id";
    public static String NOTIFICATION = "notification";
    private static int notificationId = 0;
    private static final String GROUP_KEY = "GROUP_NOTIFICATIONS";
    @Override
    public void onReceive(Context context, Intent intent) {
        Log.i("debug","Trying rcv notif");

        // Receber os dados do Intent
        String notificationText = intent.getStringExtra("NOTIFICATION_TEXT");
        boolean shouldGroup = intent.getBooleanExtra("GROUP_NOTIFICATIONS", false);

        // Criar canal de notificação
        NotificationChannel channel = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            channel = new NotificationChannel(
                    "br.edu.ufam.testenotification",
                    "testeNotification",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
        }
        NotificationManager nfm = (NotificationManager)
                context.getSystemService(
                        Context.NOTIFICATION_SERVICE
                );
        if(nfm != null){
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                nfm.createNotificationChannel(channel);
                Log.i("debug","criando canal de notif");
            }
        }

        String channelID = "br.edu.ufam.testenotification";
        notificationId++;

        // Criar notificação individual
        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                context, channelID
        );

        builder.setSmallIcon(R.drawable.baseline_info_24)
                .setContentTitle("Notificação #" + notificationId)
                .setContentText(notificationText)
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText(notificationText))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        // Se deve agrupar, adicionar ao grupo
        if(shouldGroup) {
            builder.setGroup(GROUP_KEY);
            Log.i("debug", "Notificação agrupada");
        } else {
            Log.i("debug", "Notificação separada");
        }

        Log.i("debug","notificando...");
        nfm.notify(notificationId, builder.build());

        // Se está agrupando e há mais de uma notificação, criar notificação de resumo
        if(shouldGroup && notificationId > 1) {
            NotificationCompat.Builder summaryBuilder = new NotificationCompat.Builder(
                    context, channelID
            );

            summaryBuilder.setSmallIcon(R.drawable.baseline_info_24)
                    .setContentTitle("Notificações")
                    .setContentText(notificationId + " notificações")
                    .setGroup(GROUP_KEY)
                    .setGroupSummary(true)
                    .setAutoCancel(true)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT);

            nfm.notify(0, summaryBuilder.build());
            Log.i("debug", "Notificação de resumo criada");
        }
    }
}
