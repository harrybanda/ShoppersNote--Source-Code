package com.shoppersnote;

import android.content.ContentValues;
import android.net.Uri;
import android.provider.BaseColumns;

public final class SimplistList {

	// This class cannot be instantiated
	private SimplistList() {
	}

	public static final String TABLE_NAME = "list";
	public static final Uri CONTENT_URI = Uri.parse("content://"+ MyShoppingList.AUTHORITY + "/" + TABLE_NAME);
	public static final String CONTENT_TYPE = "vnd.android.cursor.list/vnd.com.shoppersnote";

	public static final class Columns implements BaseColumns {
		// This class cannot be instantiated
		private Columns() {
		}

		public static final String NAME = "name";
		public static final String IS_DEFAULT = "is_default";
		public static final String CREATED_DATE = "created";
		public static final String MODIFIED_DATE = "modified";
	}

	public static final String DEFAULT_SORT_ORDER = Columns.NAME;

	public static final String CREATE_STATEMENT = "CREATE TABLE " + TABLE_NAME
			+ " (" + Columns._ID + " INTEGER PRIMARY KEY," + Columns.NAME
			+ " TEXT," + Columns.IS_DEFAULT + " INTEGER,"
			+ Columns.CREATED_DATE + " INTEGER," + Columns.MODIFIED_DATE
			+ " INTEGER" + ");";

	public static final String[] PROJECTION = new String[] { Columns._ID, // 0
			Columns.NAME, // 1
			Columns.IS_DEFAULT // 2
	};

	public static ContentValues contentValues(boolean isDefault) {
		ContentValues values = new ContentValues();
		values.put(Columns.IS_DEFAULT, isDefault);
		return values;
	}

	public static ContentValues contentValues(String name) {
		return contentValues(name, true);
	}

	public static ContentValues contentValues(String name, Boolean isDefault) {
		ContentValues values = new ContentValues();
		values.put(Columns.NAME, name);
		values.put(Columns.IS_DEFAULT, isDefault ? 1 : 0);
		return values;
	}
}
