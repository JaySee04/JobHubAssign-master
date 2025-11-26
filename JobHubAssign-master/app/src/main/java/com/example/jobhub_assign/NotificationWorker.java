package com.example.jobhub_assign;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.Random;

public class NotificationWorker extends Worker {
    // Unique ID for the notification channel
    static final String CHANNEL_ID = "career_tips_notifications";

    // Constructor for the Worker class
    public NotificationWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    // Method to send a notification with a random tip from Firestore
    public static void sendNotification(Context context) {
        // Get an instance of Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Fetch all documents from the "tips" collection
        db.collection("tips").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null && !task.getResult().isEmpty()) {
                // Get the list of documents
                List<DocumentSnapshot> documents = task.getResult().getDocuments();

                // Select a random document from the list
                int randomIndex = new Random().nextInt(documents.size());
                DocumentSnapshot randomTip = documents.get(randomIndex);

                // Extract the title and URL of the tip
                String title = randomTip.getString("Tips Title");
                String url = randomTip.getString("TipsURL");
                String contentText = "Today's Tip: " + title;

                // Create an intent to open the URL or the app
                Intent intent;
                if (url != null && !url.isEmpty()) {
                    intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                } else {
                    intent = new Intent(context, MainActivity.class);
                }

                // Create a pending intent to handle notification clicks
                PendingIntent pendingIntent = PendingIntent.getActivity(
                        context,
                        0,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );

                // Build the notification
                NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_search) // Set the notification icon
                        .setContentTitle("Daily Career Tip") // Set the notification title
                        .setContentText(contentText) // Set the notification content
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT) // Set notification priority
                        .setContentIntent(pendingIntent) // Set the action for the notification
                        .setAutoCancel(true); // Dismiss notification on click

                // Show the notification using NotificationManagerCompat
                NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
                notificationManager.notify(1, builder.build());
            }
        }).addOnFailureListener(e -> {
            // Log an error if fetching tips fails
            Log.e("Firestore", "Failed to fetch tips", e);
        });
    }

    @NonNull
    @Override
    public Result doWork() {
        // Trigger the notification process when the Worker runs
        sendNotification(getApplicationContext());
        return Result.success();
    }
}
