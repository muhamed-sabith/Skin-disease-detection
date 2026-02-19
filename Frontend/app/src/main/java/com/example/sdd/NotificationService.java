package com.example.sdd;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.sdd.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class NotificationService extends Service {

	private static final String CHANNEL_ID = "CHANNEL_1";
	private Handler handler;
	private Runnable notFinder;
	private SharedPreferences sharedPreferences;
	String[]id,name,date,time;

	@Override
	public void onCreate() {
		super.onCreate();
		createNotificationChannel();  // Create the notification channel
		sharedPreferences = getSharedPreferences("app_prefs", MODE_PRIVATE);
		handler = new Handler(Looper.getMainLooper());
		startNotFinder();  // Start the notification fetching loop
	}

	@Override
	public int onStartCommand(Intent intent, int flags, int startId) {
		startForegroundService();  // Start the service in the foreground with a notification
		return START_STICKY;
	}

	@Override
	public void onDestroy() {
		handler.removeCallbacks(notFinder);
		stopForeground(true);  // Stop the service from running in the foreground
		super.onDestroy();
	}

	private void startNotFinder() {
		notFinder = new Runnable() {
			@Override
			public void run() {
				fetchNotifications();  // Fetch notifications from the server
				handler.postDelayed(this, 5000);  // Runs every 5 seconds
			}
		};
		handler.post(notFinder);
	}

	private void fetchNotifications() {
		SharedPreferences sh = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());

		String url = sh.getString("url", "") + "/notification";

		RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());
		StringRequest postRequest = new StringRequest(Request.Method.POST, url,
				new Response.Listener<String>() {
					@Override
					public void onResponse(String response) {
						try {
							JSONObject jsonObj = new JSONObject(response);
							if (jsonObj.getString("status").equalsIgnoreCase("ok")) {


								JSONArray js= jsonObj.getJSONArray("data");
								id=new String[js.length()];
								name=new String[js.length()];
								date=new String[js.length()];
								time=new String[js.length()];



								for(int i=0;i<js.length();i++)
								{
									JSONObject u=js.getJSONObject(i);
									id[i]=u.getString("id");
									name[i]=u.getString("name");
									date[i]=u.getString("date");
									time[i]=u.getString("time");

									issueNotification(name[i]+date[i]+time[i]+" Schedule is canceled!!!!!!");
								}





							}
						} catch (Exception e) {
							Log.e("NotificationService", "Error parsing response: " + e.getMessage());
						}
					}
				},
				new Response.ErrorListener() {
					@Override
					public void onErrorResponse(VolleyError error) {
						Log.e("NotificationService", "Error fetching notifications: " + error.toString());
					}
				}) {
			@Override
			protected Map<String, String> getParams() {
				Map<String, String> params = new HashMap<>();
				params.put("lid", sh.getString("lid", ""));
				params.put("lastid", sh.getString("lastid", ""));
				return params;
			}
		};

		postRequest.setRetryPolicy(new DefaultRetryPolicy(
				10000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

		requestQueue.add(postRequest);
	}

	private void issueNotification(String message) {
		Toast.makeText(this, "New Notification: " + message, Toast.LENGTH_SHORT).show();

		Intent resultIntent = new Intent(this, NotificationService.class);
		PendingIntent resultPendingIntent = PendingIntent.getActivity(
				this, 0, resultIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

		NotificationCompat.Builder notification = new NotificationCompat.Builder(this, CHANNEL_ID)
				.setContentTitle("SDD Notification")
				.setContentText(message)  // Use the dynamic message here
				.setContentIntent(resultPendingIntent)
				.setSmallIcon(R.mipmap.ic_launcher)
				.setPriority(NotificationCompat.PRIORITY_HIGH)  // Ensure high priority for visibility
				.setAutoCancel(true);  // Auto cancel on tap

		NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
		notificationManager.notify((int) (System.currentTimeMillis() / 4), notification.build());
	}

	private void createNotificationChannel() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			NotificationChannel channel = new NotificationChannel(
					CHANNEL_ID, "Foreground Service", NotificationManager.IMPORTANCE_HIGH);  // Set importance to HIGH
			channel.setShowBadge(false);

			NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
			notificationManager.createNotificationChannel(channel);
		}
	}

	private void startForegroundService() {
		NotificationCompat.Builder notification = new NotificationCompat.Builder(this, CHANNEL_ID)
				.setContentTitle("SDD Notification")
				.setContentText("Service is running...")
				.setSmallIcon(R.mipmap.ic_launcher)
				.setPriority(NotificationCompat.PRIORITY_DEFAULT);  // Default priority

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
			startForeground(1, notification.build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
		} else {
			startForeground(1, notification.build());
		}
	}

	@Override
	public IBinder onBind(Intent intent) {
		return null;
	}
}
