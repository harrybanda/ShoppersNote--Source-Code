package com.shoppersnote;

import android.content.ContentValues;
import android.net.Uri;
import android.provider.BaseColumns;

public class SimplistItem {

	// This class cannot be instantiated
	private SimplistItem() {
	}

	public static final String TABLE_NAME = "item";
	public static final Uri CONTENT_URI = Uri.parse("content://" + MyShoppingList.AUTHORITY + "/" + TABLE_NAME);
	public static final String CONTENT_TYPE = "vnd.android.cursor.item/vnd.com.shoppersnote";

	public static final class Columns implements BaseColumns {
		public static final String LIST_ID = "list_id";
		public static final String NAME = "name";
		public static final String IS_CHECKED = "is_checked";
		public static final String CREATED_DATE = "created";
		public static final String MODIFIED_DATE = "modified";
		// public static final String IS_CHECKED_DOWN = "is_checked_down";
	}

	public enum Sort {
		name(Columns.NAME), youth(Columns._ID + " DESC"), age(Columns._ID), status_name(
				Columns.IS_CHECKED + "," + name), status_youth(
				Columns.IS_CHECKED + "," + youth), status_age(
				Columns.IS_CHECKED + "," + age);

		private String sortString;

		Sort(String sortString) {
			this.sortString = sortString;
		}

		@Override
		public String toString() {
			return sortString;
		}

		public String enumString() {
			return super.toString();
		}
	}

	public static final String DEFAULT_SORT_ORDER = Columns._ID;

	public static final String CREATE_STATEMENT = "CREATE TABLE " + TABLE_NAME
			+ " (" + Columns._ID + " INTEGER PRIMARY KEY," + Columns.LIST_ID
			+ " INTEGER," + Columns.NAME + " TEXT," + Columns.IS_CHECKED
			+ " INTEGER," + Columns.CREATED_DATE + " INTEGER,"
			+ Columns.MODIFIED_DATE + " INTEGER);";

	public static final String[] PROJECTION = new String[] { Columns._ID, // 0
			Columns.NAME, // 1
			Columns.IS_CHECKED };

	public static ContentValues contentValues(int listId, String name) {
		ContentValues values = new ContentValues();
		values.put(Columns.LIST_ID, listId);
		values.put(Columns.NAME, name);
		return values;
	}

	public static ContentValues contentValues(String name) {
		ContentValues values = new ContentValues();
		values.put(Columns.NAME, name);
		return values;
	}

	public static ContentValues contentValues(Boolean isChecked) {
		ContentValues values = new ContentValues();
		values.put(Columns.IS_CHECKED, isChecked ? 1 : 0);
		return values;
	}
}
