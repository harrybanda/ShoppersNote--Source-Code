package com.shoppersnote.location;

import java.util.HashMap;
import com.google.android.gms.maps.GoogleMap;
import com.shoppersnote.R;
import android.app.Activity;
import android.os.Bundle;


public class PlaceTypeMenu extends Activity {
	
	GoogleMap googlemap;
	double mLatitude=0;
	double mLongitude=0;
	
	HashMap<String, String> mMarkerPlaceLink = new HashMap<String, String>();

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.place_type_menu);

	}

}