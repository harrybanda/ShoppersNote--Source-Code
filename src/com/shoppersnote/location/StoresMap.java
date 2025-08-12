package com.shoppersnote.location;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import org.json.JSONObject;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.GoogleMap.OnInfoWindowClickListener;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.shoppersnote.R;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.v7.app.ActionBar;
import android.support.v7.app.ActionBarActivity;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;


public class StoresMap extends ActionBarActivity implements OnItemSelectedListener {

	GoogleMap googlemap;

	Spinner  SprPlaceType;
	String[] PlaceType=null;
	String[] PlaceTypeName=null;
	
	double mLatitude=0;
	double mLongitude=0;

	HashMap<String, String> mMarkerPlaceLink = new HashMap<String, String>();

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.stores_map);

        ActionBar actionBar = getSupportActionBar();
		LayoutInflater li = LayoutInflater.from(this);
		View customView = li.inflate(R.layout.actionbar_shopping_place, null);
		actionBar.setCustomView(customView);
		
		actionBar.setDisplayShowCustomEnabled(true);
		actionBar.setDisplayShowHomeEnabled(false);
		actionBar.setDisplayShowTitleEnabled(false);
		ActionBar bar = getSupportActionBar();
		bar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#fa6f57")));
		
		//spinner data
        PlaceType = getResources().getStringArray(R.array.place_type);
		PlaceTypeName = getResources().getStringArray(R.array.place_type_name);
		ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,R.layout.spinner_row, PlaceTypeName);
		SprPlaceType = (Spinner) findViewById(R.id.place_spinner);
		SprPlaceType.setOnItemSelectedListener(this);
		adapter.setDropDownViewResource(R.layout.spinner_list_items);
		SprPlaceType.setAdapter(adapter);

		//Google Play availability status
        int status = GooglePlayServicesUtil.isGooglePlayServicesAvailable(getBaseContext());
        
        if(status!=ConnectionResult.SUCCESS){//Google Play Services are not available
        	int requestCode = 10;
            Dialog dialog = GooglePlayServicesUtil.
            getErrorDialog(status, this, requestCode);
            dialog.show();

            }else { // Google Play Services are available

	    	SupportMapFragment fragment = (SupportMapFragment) 
	    	getSupportFragmentManager().findFragmentById(R.id.map);
	    	googlemap = fragment.getMap();
	    	
	    	googlemap.setMyLocationEnabled(true);
	    	googlemap.getUiSettings().setCompassEnabled(true);
	    	googlemap.getUiSettings().setZoomControlsEnabled(true);
	    	googlemap.getUiSettings().setMyLocationButtonEnabled(true);
	    	
	    	if(!isNetworkAvailable(this)) {
	    		 Toast.makeText(this,"No Internet connection",Toast.LENGTH_LONG).show();
	    		  finish();
	    		}
	    
	    	LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
	    	
	    	if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)){
	    		
	    		}else{
	    			EnableGPS();
	    	}
	    	
            LocationListener locationListener = new MyLocationListener();
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 35000, 10,locationListener);
            googlemap.setOnInfoWindowClickListener(new OnInfoWindowClickListener() {
				
	@Override
	public void onInfoWindowClick(Marker arg0) {
		Intent intent = new Intent(getBaseContext(), PlaceDetailsActivity.class);
		String reference = mMarkerPlaceLink.get(arg0.getId());
		intent.putExtra("reference", reference);
		startActivity(intent);
		}
	});
  }
     
}
	//A method to download JSON data from URL
    private String downloadUrl(String strUrl) throws IOException{
        String data = "";
        InputStream iStream = null;
        HttpURLConnection urlConnection = null;
        
        try{
            URL url = new URL(strUrl);                
            
            // Creating an HTTP connection to communicate with URL
            urlConnection = (HttpURLConnection) url.openConnection();                
            urlConnection.connect();                
            iStream = urlConnection.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(iStream));
            StringBuffer sb  = new StringBuffer();
            String line = "";
            while( ( line = br.readLine())  != null){
            sb.append(line);
            }

            data = sb.toString();
            br.close();

            }catch(Exception e){
                Log.d("Exception while downloading url", e.toString());
            }finally{
                iStream.close();
                urlConnection.disconnect();
            }
        return data;
    }   
    
    //Check for Internet connection
    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager conMan = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if(conMan.getActiveNetworkInfo() != null && conMan.getActiveNetworkInfo().isConnected())
            return true;
        else
            return false;
    }
    

      //GPS method
      private void EnableGPS(){
       	
       	final Dialog dialog = new Dialog(this, R.style.CustomDialog);
          dialog.setContentView(R.layout.enable_gps_dialog);
        
          Button btnEnable=(Button)dialog.findViewById(R.id.enable_gps);
          Button btnCancel=(Button)dialog.findViewById(R.id.cancel);
          TextView text = (TextView) dialog.findViewById(R.id.enable_gps_text);
          text.getText();
          dialog.show();
          
          
         btnEnable.setOnClickListener(new OnClickListener() {
       	public void onClick(View v){
       	   Intent callGPSSettingIntent = new Intent(
       	   android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS);
       	   startActivity(callGPSSettingIntent);
           dialog.dismiss();
       	}

       });
       
           btnCancel.setOnClickListener(new OnClickListener() {
       	 public void onClick(View v){
           dialog.dismiss();
           }
       });
    }

 
    // A class, to download Google Places
	public class PlacesTask extends AsyncTask<String, Integer, String>{

		String data = null;
		
		@Override
		protected String doInBackground(String... url) {
			try{
				data = downloadUrl(url[0]);
			}catch(Exception e){
				 Log.d("Background Task",e.toString());
			}
			return data;
		}

		@Override
		protected void onPostExecute(String result){			
			ParserTask parserTask = new ParserTask();
			parserTask.execute(result);
		}
		
	}
	
	//A class to parse the Google Places in JSON format
	public class ParserTask extends AsyncTask<String, Integer, List<HashMap<String,String>>>{

		JSONObject jObject;

		@Override
		protected List<HashMap<String,String>> doInBackground(String... jsonData) {
		
			List<HashMap<String, String>> places = null;			
			PlaceJSONParser placeJsonParser = new PlaceJSONParser();
        
	        try{
	        	jObject = new JSONObject(jsonData[0]);
	        	
	            places = placeJsonParser.parse(jObject);
	            
	        }catch(Exception e){
	                Log.d("Exception",e.toString());
	        }
	        return places;
		}

		@Override
	    protected void onPostExecute(List<HashMap<String,String>> list){			
					
			// Clears all the existing markers 
			googlemap.clear();
		
			for(int i=0;i<list.size();i++){
		
		    // Creating a marker
			MarkerOptions markerOptions = new MarkerOptions();
			// Getting a place from the places list
			HashMap<String, String> hmPlace = list.get(i);

			double lat = Double.parseDouble(hmPlace.get("lat"));	            
			double lng = Double.parseDouble(hmPlace.get("lng"));

			String name = hmPlace.get("place_name");
		    String vicinity = hmPlace.get("vicinity");
			            
			LatLng latLng = new LatLng(lat, lng);
			
			markerOptions.position(latLng);
			markerOptions.title(name + " : " + vicinity);	            
			
			//place maker on touched position
			Marker m = googlemap.addMarker(markerOptions);

			// Linking Marker id and place reference
		     mMarkerPlaceLink.put(m.getId(), hmPlace.get("reference"));	 
		              
		}						
	}			
}

	private final class MyLocationListener implements LocationListener {
		  
	@Override
	public void onLocationChanged(Location location) {
    // called when the listener is notified with a location update from the GPS
		mLatitude = location.getLatitude();
		mLongitude = location.getLongitude();
		LatLng latLng = new LatLng(mLatitude, mLongitude);
		googlemap.moveCamera(CameraUpdateFactory.newLatLng(latLng));
		googlemap.animateCamera(CameraUpdateFactory.zoomTo(12));
    }
		  
	@Override
    public void onProviderDisabled(String provider) {
    // called when the GPS provider is turned off
   }

    @Override
    public void onProviderEnabled(String provider) {
   // called when the GPS provider is turned on
		
	}
    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {
     // called when the status of the GPS provider changes
		        
    }
  }
	
	//Spinner selection
	@Override
	public void onItemSelected(AdapterView<?> arg0, View arg1, int arg2,long arg3) {
		
		int selectedPosition = SprPlaceType.getSelectedItemPosition();
		String type = PlaceType[selectedPosition];
		
		StringBuilder sb = new StringBuilder
		("https://maps.googleapis.com/maps/api/place/nearbysearch/json?");
		sb.append("location="+mLatitude+","+mLongitude);
		sb.append("&radius=5000");
		sb.append("&types="+type);
		sb.append("&sensor=true");
		sb.append("&key=AIzaSyCVGSR5pv8GcElVtE0KYQaC-kOBe76uvm4");
		
	    PlacesTask placesTask = new PlacesTask();		        			        
	    placesTask.execute(sb.toString());	
	}
	@Override
	public void onNothingSelected(AdapterView<?> arg0) {

	}
}