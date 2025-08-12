//psalms 90:17
package com.shoppersnote;
import com.shoppersnote.location.PlaceTypeMenu;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class MainMenu extends Activity {

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main_menu);
	}

	public void shoppinglist (View v){
		Intent intent = new Intent(MainMenu.this,MyShoppingList.class);
		startActivity(intent);
	}

	public void stores (View v){
		Intent intent = new Intent(MainMenu.this,PlaceTypeMenu.class);
		startActivity(intent);
	}
	
	public void about (View v){
		Intent intent = new Intent(MainMenu.this,About.class);
		startActivity(intent);
	}
	
}