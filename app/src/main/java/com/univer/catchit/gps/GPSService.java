package com.univer.catchit.gps;


import android.Manifest;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;

import androidx.core.app.ActivityCompat;

import com.google.gson.Gson;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.network.CallRetrofit;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.InfoOfAppUtil;
import com.univer.catchit.utils.PrefUtil;


import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.greenrobot.eventbus.EventBus;

import java.nio.charset.StandardCharsets;

public class GPSService extends Service implements Runnable , CallRetrofit.NetworkCallback{

	private static final String TAG = "GPSService";

	public final static String GPS_START_ACTION = "com.airfactory.gpsstart";
	public final static String GPS_STOP_ACTION = "com.airfactory.gpsstop";

	public final static int SERVER_SEND_TERM_TIME = 30000;
	private final int MINTIME = 1000 * 10 ;
	private final int MINDISTANCE = 10 ;

	public LocationManager locationManager = null;
	public static Location lastLoc;
	public GpsListener listener;
	public CallRetrofit callRetrofit;
	@Override
	public IBinder onBind(Intent intent) {
		return null;
	}

	@Override
	public void onCreate() {
		super.onCreate();
		callRetrofit = new CallRetrofit(this, this);
//		if(mqttClient == null || !mqttClient.isConnected()) {
//			Debug.showDebug("------------------------------MQTT 연결 >>");
//			try {
//				mqttClient = new MqttClient(RetrofitClient.MQTT_SERVER_IP, "TABARD_DRIVER_PUBLISH" + TabaraManager.getAccessToken(), null);
//				mqttClient.connect();
//			} catch (Exception err) {
//				Debug.showDebug("------------------------------MQTT ERROR >>"+err.toString());
//			}
//		}
	}

	@Override
	@Deprecated
	public void onStart(Intent intent, int startId) {
		this.onStartCommand(intent, 0, startId);
	}

	@Override
	public int onStartCommand(Intent intent, int flags, int startId) {
		goAction(intent);
		return START_STICKY;
	}

	public void goAction(Intent intent) {
		String action = null;
		if (intent == null)
			return;
		action = intent.getAction();

		if (action == null || action.equals(""))
			return;
		if (action.equals(GPS_START_ACTION)) {
			startGps();
		} else if (action.equals(GPS_STOP_ACTION)) {
			stopGps();
		}
	}

	public void stopGps() {
		if (locationManager != null) {
			if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
					&& ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
				return;
			}
			locationManager.removeUpdates(listener);
		}

		if (locationManager != null)
			locationManager = null;
		if (listener != null)
			listener = null;
		stopForeground(true);
		stopSelf();
	}

	public void startGps() {
		if (locationManager == null)
			locationManager = (LocationManager) getApplicationContext().getSystemService(Context.LOCATION_SERVICE);

		if (listener == null)
			listener = new GpsListener();


		Criteria criteria = new Criteria();
		criteria.setAccuracy(Criteria.NO_REQUIREMENT);
		criteria.setPowerRequirement(Criteria.NO_REQUIREMENT);
		String provider = locationManager.getBestProvider(criteria, true);

		updateCurrentLocation();

		if (provider == null || provider.equals("")) {
			return;
		}
	}

	public void updateCurrentLocation() {
		if (locationManager == null)
			locationManager = (LocationManager) getApplicationContext().getSystemService(Context.LOCATION_SERVICE);

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
			if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
					&& ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
				Intent intentBroadcast = new Intent(GPSReceiver.ACTION_ERROR_PERMISSION_GPS);
				sendBroadcast(intentBroadcast);
				return;
			}
		}

		if (locationManager.getAllProviders().contains(LocationManager.NETWORK_PROVIDER) && locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
			locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, MINTIME, MINDISTANCE, listener);
		}

		if (locationManager.getAllProviders().contains(LocationManager.GPS_PROVIDER) && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
			locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, MINTIME, MINDISTANCE, listener);
		}




		if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
			lastLoc = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
		} else if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
			lastLoc = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
		}

		if(lastLoc!=null){
			EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.GPS_CHANGE,lastLoc));
			//saveLocationTracking();
		}
//
//		if (lastLoc == null) {
//			lastLoc = new Location("tempProvider");
//			String tempLat = PrefUtil.getInstance().getStringPreference(Definitions.PREFKEY.PREF_TMP_LAT);
//			String tempLng = PrefUtil.getInstance().getStringPreference(Definitions.PREFKEY.PREF_TMP_LNG);
//			if (!TextUtil.isNull(tempLat) && !TextUtil.isNull(tempLng)) {
//				lastLoc.setLatitude(Double.parseDouble(tempLat));
//				lastLoc.setLongitude(Double.parseDouble(tempLng));
//			}
//		}

//		if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true) {
//			locationProvider = LocationManager.NETWORK_PROVIDER;
//			locationManager.requestLocationUpdates(locationProvider, MINTIME, MINDISTANCE, listener);
//		} else if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) == true) {
//			locationProvider = LocationManager.GPS_PROVIDER;
//			locationManager.requestLocationUpdates(locationProvider, MINTIME, MINDISTANCE, listener);
//		} else {
//			Intent intentBroadcast = new Intent(GPSReceiver.ACTION_ERROR_OFF_GPS);
//			sendBroadcast(intentBroadcast);
//			return;
//		}
//
//		lastLoc = locationManager.getLastKnownLocation(locationProvider);

//        Intent intentBroadcast = new Intent(GPSReceiver.ACTION_ERROR_OFF_GPS);
//        sendBroadcast(intentBroadcast);

	}

	@Override
	public void onNetworkStart(int networkCode) {

	}

	@Override
	public void onNetworkEnd(int networkCode, NetworkJson resultJson) {

	}

	@Override
	public void onNetworkFail(int networkCode, NetworkJson resultJson) {

	}

	public class GpsListener implements LocationListener {

		@Override
		public void onLocationChanged(Location location) {
			if (location == null) return;
			if (location.getLatitude() == 0.0 || location.getLongitude() == 0.0) return;

			lastLoc = location;
			PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.LAST_LAT, ""+lastLoc.getLatitude());
			PrefUtil.getInstance().putPreference(DefineUtil.PREFKEY.LAST_LON, ""+lastLoc.getLongitude());


			EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.GPS_CHANGE,location));
			//saveLocationTracking();


		}

		@Override
		public void onProviderDisabled(String provider) {
			//앱이 실행중이면 send broadcast , 백그라운드상태면 gps 노티
			if (InfoOfAppUtil.isAppForegroundRunning(GPSService.this, getPackageName())) {
				sendBroadcast(new Intent(DefineUtil.INTENT_ACTION.GPS_OFF));
			} else {
				//gpsNotification();
			}
		}

		@Override
		public void onProviderEnabled(String provider) {
			if (ActivityCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
					&& ActivityCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
				return;
			}
			locationManager.removeUpdates(listener);
			updateCurrentLocation();
			//stopNotification();
			sendBroadcast(new Intent(DefineUtil.INTENT_ACTION.GPS_ON));
		}

		@Override
		public void onStatusChanged(String provider, int status, Bundle extras) {
		}
	}

	public void gpsNotification() {
//		Intent intent = new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS);
//		intent.addCategory(Intent.CATEGORY_DEFAULT);
//		PendingIntent pIntent = PendingIntent.getActivity(this, 0, intent, 0);
//		NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(this);
//		Notification noti = mBuilder
//				.setSmallIcon(R.drawable.ic_statusbar)
//				.setContentTitle("GPS를 켜주세요!")
//				.setContentText(getString(R.string.str_gps_on_message))
//				.setContentIntent(pIntent)
//				.setStyle(new NotificationCompat.BigTextStyle(mBuilder).bigText(getString(R.string.str_gps_on_message)))
//				.build();
//
//		noti.flags |= Notification.FLAG_NO_CLEAR;
//		NotificationManager mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
//		mNotificationManager.notify(NOTIFICATION_ID.GPS_ON, noti);
	}

	@Override
	public void run() {

	}





}
