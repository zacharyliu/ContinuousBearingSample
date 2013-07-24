package com.zacharyliu.continuousbearingsample;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.Menu;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.zacharyliu.stepnavigation.StepNavigationService;
import com.zacharyliu.stepnavigation.StepNavigationService.StepNavigationBinder;
import com.zacharyliu.stepnavigation.StepNavigationService.StepNavigationListener;

public class MainActivity extends Activity implements StepNavigationListener {
	private final String TAG = "MainActivity";
	private GoogleMap mMap;
	private Marker mMarker;
	private StepNavigationService mService;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);

		mMap = ((MapFragment) getFragmentManager().findFragmentById(R.id.map)).getMap();
		mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(40.468184, -74.445385), 19));
		mMarker = mMap.addMarker(new MarkerOptions().position(new LatLng(40.468184, -74.445385)));
		mMap.setMyLocationEnabled(true);
		
		Intent intent = new Intent(this, StepNavigationService.class);
		startService(intent);
		bindService(intent, mConnection, Context.BIND_AUTO_CREATE);
	}
	
	ServiceConnection mConnection = new ServiceConnection() {
		@Override
		public void onServiceConnected(ComponentName name, IBinder service) {
			mService = ((StepNavigationBinder) service).getService();
			mService.register(MainActivity.this);
		}
		@Override
		public void onServiceDisconnected(ComponentName name) {
			mService.unregister(MainActivity.this);
		}
	};
	
	@Override
	public void onLocationUpdate(double latitude, double longitude) {
		onNewLocation(new LatLng(latitude, longitude));
	}
	
	@Override
	protected void onDestroy() {
		unbindService(mConnection);
		if (isFinishing()) {
			Intent intent = new Intent(this, StepNavigationService.class);
			stopService(intent);
		}
		super.onDestroy();
	}
	
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		getMenuInflater().inflate(R.menu.main, menu);
		return true;
	}

	private void onNewLocation(LatLng loc) {
		Log.d(TAG, "Got new location");
		mMarker.setPosition(loc);
		mMap.animateCamera(CameraUpdateFactory.newLatLng(loc));
	}
}
