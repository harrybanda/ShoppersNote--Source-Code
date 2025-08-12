package com.shoppersnote;

import java.util.ArrayList;
import java.util.List;
import com.shoppersnote.SimplistItem.Sort;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ContentUris;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.provider.BaseColumns;
import android.support.v7.app.ActionBar;
import android.support.v7.app.ActionBarActivity;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ResourceCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.AdapterView.OnItemSelectedListener;

public class MyShoppingList extends ActionBarActivity {

    Spinner listSpinner;
	ListView list;
	EditText addNewEditText;
	Button btnAddNew,btnCancel;
	View selectedItemView;
	EditText dialogItemEditText,dialogAddEditText;
	Dialog dialog,dialogdsc;
	TextView emptyText;

	private Boolean doSetSelectedList;
	private SortComplex sortPreference;
	private int preferenceVersion = 1;
	public static final String AUTHORITY = "com.shoppersnote";
	public static final String PrefsFile = "Prefs";
	

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.my_shopping_list);
		
        //ActionBar
        ActionBar actionBar = getSupportActionBar();
        
        //ActionBar properties
		LayoutInflater li = LayoutInflater.from(this);
		View customView = li.inflate(R.layout.actionbar_shopping_list, null);
		actionBar.setCustomView(customView);
		actionBar.setDisplayShowCustomEnabled(true);
		actionBar.setDisplayShowHomeEnabled(false);
		actionBar.setDisplayShowTitleEnabled(false);
		ActionBar bar = getSupportActionBar();
		bar.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#fa6f57")));
		
		list = (ListView) findViewById(R.id.List);
		
		//Empty ListView text
		emptyText =(TextView)findViewById(R.id.emptyElement);
		list.setEmptyView(emptyText);
		
		listSpinner = (Spinner) findViewById(R.id.list_spinner);
		addNewEditText = (EditText) findViewById(R.id.AddNewEditText);
		btnAddNew = (Button) findViewById(R.id.AddNewButton);

		SharedPreferences settings = getSharedPreferences(PrefsFile, 0);
		preferenceVersion = settings.getInt("version", 1);
		if (preferenceVersion == 1) {
			String sort = settings.getString("sort",Sort.status_name.toString());
			for (Sort aSort : Sort.values()) {
				if (aSort.toString().equals(sort)) {
					sortPreference = new SortComplex(aSort);
					break;
				}
			}
			preferenceVersion = 2;
		} else {
			SortMode sortMode = SortMode.valueOf(settings.getString("sort",SortMode.Alphabetical.toString()));
			CheckMode checkMode = CheckMode.valueOf(settings.getString("check_mode", CheckMode.Integrated.toString()));
			sortPreference = new SortComplex(sortMode, checkMode);
		}

		loadLists();
		setUpCallbacks();
	}
	
	
	//ActionBar button to add a new list to spinner
	public void add (View v){
		
		final Dialog dialog = new Dialog(this, R.style.CustomDialog);
        dialog.setContentView(R.layout.add_list_dialog);    
        final EditText dialogAddEditText = (EditText) 
        dialog.findViewById(R.id.add_list_editText);
        Button btnAdd=(Button)dialog.findViewById(R.id.add_list);
        Button btnCancel=(Button)dialog.findViewById(R.id.cancel);
        dialog.show();
        
        btnAdd.setOnClickListener(new OnClickListener() {
     	public void onClick(View v){
     	   
     		addList(getListDialogText(dialogAddEditText));
			loadLists();
			dialogAddEditText.setText("");
			dialog.dismiss();
     	}

     });
     
         btnCancel.setOnClickListener(new OnClickListener() {
     	 public void onClick(View v){
         dialog.dismiss();
         }
     });
  }
	
	//ActionBar button to rename current list 
	public void rename(View v){
		
		final Dialog dialog = new Dialog(this, R.style.CustomDialog);
        dialog.setContentView(R.layout.rename_list_dialog);    
        final EditText dialogRenameEditText = (EditText) 
        dialog.findViewById(R.id.rename_list_editText);
        Button btnSave=(Button)dialog.findViewById(R.id.save);
        Button btnCancel=(Button)dialog.findViewById(R.id.cancel);
        dialog.show();

       btnSave.setOnClickListener(new OnClickListener() {
     	public void onClick(View v){
     	   
     		String listName = getListDialogText(dialogRenameEditText);
			setListName(listName);
			loadLists();
			dialogRenameEditText.setText("");
			dialog.dismiss();
     	}

     });
     
         btnCancel.setOnClickListener(new OnClickListener() {
     	 public void onClick(View v){
     		if (getSelectedListId() == 0) {
				loadLists();
			}
     		dialogRenameEditText.setText("");
			dialog.cancel();
         }
     });
  }

    //ActionBar button for discard 
    public void discard (View v){

    	dialogdsc = new Dialog(this, R.style.DialogSlideAnim);
    	dialogdsc.setContentView(R.layout.discard_dialog);
        
        Button btnClear=(Button) dialogdsc.findViewById(R.id.clear_checked);
        Button btnDel=(Button) dialogdsc.findViewById(R.id.delete_list);
        btnCancel=(Button) dialogdsc.findViewById(R.id.cancel_button);
        dialogdsc.getWindow().setGravity(Gravity.BOTTOM);
        dialogdsc.show();

        btnClear.setOnClickListener(new OnClickListener() {
     	public void onClick(View v){
     		
     		List<Integer> checkedItemIds = getCheckedItemIds();
    		for (Integer id : checkedItemIds) {
    		getContentResolver().delete(
    		ContentUris.withAppendedId(SimplistItem.CONTENT_URI,
    		id.intValue()), null, null);
    		loadSelectedList();
    		 dialogdsc.dismiss();
    		}
     	}

     });
        
        
        btnDel.setOnClickListener(new OnClickListener() {

			public void onClick(View arg0) {
				 delYesorNo();
				 dialogdsc.dismiss();

			}
        	
        });


        btnCancel.setOnClickListener(new OnClickListener() {

			public void onClick(View arg0) {
				 dialogdsc.dismiss();
				
			}
        	
        });
        
    }

    //method to delete the whole list
	public void deleteList() {
		getContentResolver().delete(SimplistItem.CONTENT_URI,
		SimplistItem.Columns.LIST_ID + "=?",
		new String[] {Long.valueOf(getSelectedListId()).toString()});
		getContentResolver().delete(
		ContentUris.withAppendedId(SimplistList.CONTENT_URI,
		getSelectedListId()), null, null);
		
	}
	
	
	//delete List confirmation dialog
	public void delYesorNo() {
	       
    	final Dialog dialog = new Dialog(this, R.style.CustomDialog);
        dialog.setContentView(R.layout.confirm_delete_dialog);

        Button btnYes=(Button)dialog.findViewById(R.id.delete_yes);
        Button btnNo=(Button)dialog.findViewById(R.id.delete_no);
        dialog.show();
        
        
        btnYes.setOnClickListener(new OnClickListener() {
     	public void onClick(View v){     	   
     		deleteList();
			loadLists();
			dialog.dismiss();
			dialogdsc.dismiss();
     	}

     });
     
         btnNo.setOnClickListener(new OnClickListener() {
     	 public void onClick(View v){
     	 dialog.cancel();
         }
     });

	}
   

	@Override
	protected void onStop() {
		super.onStop();
		SharedPreferences settings = getSharedPreferences(PrefsFile, 0);
		SharedPreferences.Editor editor = settings.edit();
		editor.putInt("version", preferenceVersion);
		editor.putString("sort", sortPreference.sortMode().toString());
		editor.putString("check_mode", sortPreference.checkMode().toString());
		editor.commit();
	}

	public Cursor getItems() {
		return getContentResolver().query(SimplistItem.CONTENT_URI, SimplistItem.PROJECTION,
			SimplistItem.Columns.LIST_ID + "=?", new String[]{Long.valueOf(getSelectedListId()).toString() }, null);
	}

	public Cursor getItemsSortedByPreference() {
		return getContentResolver().query (SimplistItem.CONTENT_URI, SimplistItem.PROJECTION,
			SimplistItem.Columns.LIST_ID + "=?", new String[]{Long.valueOf(getSelectedListId()).toString() },
			sortPreference.toString());
	}

	public String getSelectedItemName() {
		return ((TextView) selectedItemView.findViewById(R.id.ItemTextView))
				.getText().toString();
	}

	private void addItem() {
		String text = addNewEditText.getText().toString();
		if (TextUtils.isEmpty(text))
			return;
		getContentResolver().insert(
				SimplistItem.CONTENT_URI,
				SimplistItem.contentValues(getSelectedListId(), addNewEditText
						.getText().toString()));
		addNewEditText.setText("");
	}

	public void editItem(String newItemText) {
		getContentResolver().update(
				ContentUris.withAppendedId(SimplistItem.CONTENT_URI,
						selectedItemView.getId()),
				SimplistItem.contentValues(newItemText), null, null);
		loadSelectedList();
	}

	public void deleteItem() {
		getContentResolver().delete(
				ContentUris.withAppendedId(SimplistItem.CONTENT_URI,
						selectedItemView.getId()), null, null);
		loadSelectedList();
	}

	public void setItemChecked(int id, Boolean isChecked) {
		getContentResolver().update(
				ContentUris.withAppendedId(SimplistItem.CONTENT_URI, id),
				SimplistItem.contentValues(isChecked), null, null);
	}

	public Cursor getLists() {
		return getContentResolver().query(SimplistList.CONTENT_URI, SimplistList.PROJECTION,
				null, null, null);
	}

	public ListItem getSelectedListItem() {
		return (ListItem) listSpinner.getSelectedItem();
	}

	public int getSelectedListId() {
		return getSelectedListItem().id;
	}


	public int addList(String name) {
		clearDefaultSelected();
		getContentResolver().insert(SimplistList.CONTENT_URI,
				SimplistList.contentValues(name));
		Cursor newList = getContentResolver().query (SimplistList.CONTENT_URI,
				SimplistList.PROJECTION,
				SimplistList.Columns.IS_DEFAULT + "=1", null, null);
		newList.moveToFirst();
		return newList.getInt(newList.getColumnIndex(BaseColumns._ID));
	}

	public void copyList(String name) {
		Cursor items = getItems();
		int newListId = addList(name);
		if (items.moveToFirst()) {
			int nameColumn = items.getColumnIndex(SimplistItem.Columns.NAME);
			do {
				String itemName = items.getString(nameColumn);
				getContentResolver().insert(SimplistItem.CONTENT_URI,
						SimplistItem.contentValues(newListId, itemName));
			} while (items.moveToNext());
		}
	}



	public List<Integer> getCheckedItemIds() {
		Cursor items = getItems();
		List<Integer> checkedItemIds = new ArrayList<Integer>();
		if (items.moveToFirst()) {
			int idColumn = items.getColumnIndex(BaseColumns._ID);
			int checkedColumn = items
					.getColumnIndex(SimplistItem.Columns.IS_CHECKED);
			do {
				if (items.getInt(checkedColumn) == 1) {
					checkedItemIds.add( Integer.valueOf(items.getInt(idColumn)));
				}
			} while (items.moveToNext());
		}
		return checkedItemIds;
	}

	public void deleteCheckedEntries() {
		List<Integer> checkedItemIds = getCheckedItemIds();
		for (Integer id : checkedItemIds) {
			getContentResolver().delete(
					ContentUris.withAppendedId(SimplistItem.CONTENT_URI,
							id.intValue()), null, null);
		}
	}

	public void uncheckAll() {
		List<Integer> checkedItemIds = getCheckedItemIds();
		for (Integer id : checkedItemIds) {
			setItemChecked(id.intValue(), false);
		}
	}

	public void setListName(String name) {
		getContentResolver().update(
				ContentUris.withAppendedId(SimplistList.CONTENT_URI,
						getSelectedListId()), SimplistList.contentValues(name),
				null, null);
	}

	public void setListSelected() {
		clearDefaultSelected();
		getContentResolver().update(
				ContentUris.withAppendedId(SimplistList.CONTENT_URI,
						getSelectedListId()), SimplistList.contentValues(true),
				null, null);
	}

	private void clearDefaultSelected() {
		getContentResolver().update(SimplistList.CONTENT_URI,
				SimplistList.contentValues(false), null, null);
	}

	private void setUpCallbacks() {
		doSetSelectedList = false;
		listSpinner.setOnItemSelectedListener(new OnItemSelectedListener() {
			public void onItemSelected(AdapterView<?> arg0, View view,
					int position, long id) {
				if (doSetSelectedList) {
					if (getSelectedListId() == 0) {

					} else {
						setListSelected();
						loadSelectedList();
					}
				}
			}

			public void onNothingSelected(AdapterView<?> arg0) {

			}

		});
		doSetSelectedList = true;

		btnAddNew.setOnClickListener(new View.OnClickListener() {
			public void onClick(View view) {
				addItem();
			}
		});
	}
	
	

	

	
	//Load Lists 
	private void loadLists() {
		Cursor cursor = getLists();

		if (!cursor.moveToFirst()) {
			addList(getString(R.string.default_list_name));
			cursor = getLists();
			cursor.moveToFirst();
		}

		int nameIndex = cursor.getColumnIndex(SimplistList.Columns.NAME);
		int idIndex = cursor.getColumnIndex(BaseColumns._ID);
		int isSelectedIndex = cursor
				.getColumnIndex(SimplistList.Columns.IS_DEFAULT);
		ArrayAdapter<ListItem> adapter = new ArrayAdapter<ListItem>(this, R.layout.spinner_row);
		
		adapter.setDropDownViewResource(R.layout.spinner_list_items);
		listSpinner.setAdapter(adapter);
		int position = 0;
		int i = 0;
		do {
			adapter.add(new ListItem(cursor.getInt(idIndex), cursor
					.getString(nameIndex)));
			if (cursor.getInt(isSelectedIndex) == 1) {
				position = i;
			}
			i++;
		} while (cursor.moveToNext());
		adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

		doSetSelectedList = false;
		listSpinner.setAdapter(adapter);
		listSpinner.setSelection(position);
		loadSelectedList();
		doSetSelectedList = true;
	}
	
	
	
	
	
	private void loadSelectedList() {
		SimpleItemToCheckBoxAdapter adapter = new SimpleItemToCheckBoxAdapter(
				this, getItemsSortedByPreference());
		list.setAdapter(adapter);
		if (list.getChildCount() > 0) {
		list.requestFocus();
		}
	}

	private String getListDialogText(EditText editText) {
		String text = editText.getText().toString();
		if (TextUtils.isEmpty(text)) {
			text = getString(R.string.default_list_name);
		}
		return text;
	}

	private final int DIALOG_ITEM_EDIT = 1;
	

	@Override
	protected Dialog onCreateDialog(int id) {
		AlertDialog.Builder builder;
		Context mContext = getApplicationContext();
		LayoutInflater inflater;
		View layout;
		switch (id) {
		case DIALOG_ITEM_EDIT:
			
			inflater = (LayoutInflater) mContext
					.getSystemService(LAYOUT_INFLATER_SERVICE);
			layout = inflater.inflate(R.layout.dialog_text, null);
			dialogItemEditText = (EditText) layout.findViewById(R.id.EditText);
			builder = new AlertDialog.Builder(MyShoppingList.this);
			builder.setView(layout)
					.setMessage("Edit Item")
					.setCancelable(true)
					.setPositiveButton("Save",
							new DialogInterface.OnClickListener() {
								public void onClick(DialogInterface dialog,
										int id) {
									String text = dialogItemEditText.getText()
											.toString();
									if (!TextUtils.isEmpty(text)) {
										editItem(text);
									}
									dialog.dismiss();
								}
							})
					.setNegativeButton("Cancel",
							new DialogInterface.OnClickListener() {
								public void onClick(DialogInterface dialog,
										int id) {
									dialog.cancel();
								}
							})
					.setNeutralButton("Delete",
							new DialogInterface.OnClickListener() {
								public void onClick(DialogInterface dialog,
										int id) {
									deleteItem();
									dialog.dismiss();
								}
							});
			dialog = builder.create();
			break;
		
	}
		return dialog;
	}
	private class SimpleItemToCheckBoxAdapter extends ResourceCursorAdapter {

		public SimpleItemToCheckBoxAdapter(Context context, Cursor cur) {
			super(context,R.layout.item, cur);
		}

		@Override
		public View newView(Context context, Cursor cur, ViewGroup parent) {
			LayoutInflater li = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
			return li.inflate(R.layout.item, parent, false);
		}

		@Override
		public void bindView(View view, Context context, Cursor cur) {
			view.setId(cur.getInt(cur.getColumnIndex(BaseColumns._ID)));

			View.OnClickListener listener = new View.OnClickListener() {
				public void onClick(View view) {
					if (view instanceof CheckBox) {
						saveItemChecked((View) view.getParent());
					} else {
						CheckBox checkBox = (CheckBox) view
								.findViewById(R.id.ItemCheckBox);
						checkBox.setChecked(!checkBox.isChecked());
						saveItemChecked(view);
					}
				}
			};

			View.OnLongClickListener longClickListener = new View.OnLongClickListener() {
				public boolean onLongClick(View v) {
					selectedItemView = v;
					showDialog(DIALOG_ITEM_EDIT);
					dialogItemEditText.setText(getSelectedItemName());
					return true;
				}
			};

			view.setOnClickListener(listener);
			view.setOnLongClickListener(longClickListener);

			TextView textView = (TextView) view.findViewById(R.id.ItemTextView);
			textView.setText(cur.getString(cur
					.getColumnIndex(SimplistItem.Columns.NAME)));

			CheckBox checkBox = (CheckBox) view.findViewById(R.id.ItemCheckBox);
			checkBox.setChecked(cur.getInt(cur
					.getColumnIndex(SimplistItem.Columns.IS_CHECKED)) == 1);
			checkBox.setOnClickListener(listener);
		}

		public void saveItemChecked(View view) {
			CheckBox checkBox = (CheckBox) view.findViewById(R.id.ItemCheckBox);
			setItemChecked(view.getId(), checkBox.isChecked());
		}
	}
	public class ListItem {
		int id;
		String name;

	public ListItem(int id, String name) {
			this.id = id;
			this.name = name;
		}

		@Override
		public String toString() {
			return this.name;
		}
	}

	public enum SortMode {
		Alphabetical, Age, Youth;
	}

	public enum CheckMode {
		Automatic, Integrated;
	}

	public class SortComplex {
		private SortMode sortMode;
		private CheckMode checkMode;
		private Sort sort;

		SortComplex(SortMode sortMode, CheckMode checkMode) {
			this.sortMode = sortMode;
			this.checkMode = checkMode;
			setSortByMode();
		}

		/* for preferences version one conversion */
		SortComplex(Sort sort) {
			this.sort = sort;
			if (sort.enumString().startsWith("status")) {
				checkMode = CheckMode.Integrated;
			} else {
				checkMode = CheckMode.Integrated;
			}
			if (sort.enumString().endsWith("age")) {
				sortMode = SortMode.Youth;
			} else if (sort.enumString().endsWith("youth")) {
				sortMode = SortMode.Youth;
			} else {
				sortMode = SortMode.Youth;
			}
		}

		public void setSortByMode() {
			switch (checkMode) {
			case Integrated:
				switch (sortMode) {
				case Alphabetical:
					sort = Sort.name;
					break;
				case Age:
					sort = Sort.age;
					break;
				case Youth:
					sort = Sort.youth;
					break;
				}
				break;
			default:
				switch (sortMode) {
				case Alphabetical:
					sort = Sort.status_name;
					break;
				case Age:
					sort = Sort.status_age;
					break;
				case Youth:
					sort = Sort.status_youth;
					break;
				}
				break;
			}
		}

		public SortMode sortMode() {
			return sortMode;
		}

		public CheckMode checkMode() {
			return checkMode;
		}

		@Override
		public String toString() {
			return sort.toString();
		}
	}
}