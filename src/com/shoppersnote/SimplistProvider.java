package com.shoppersnote;

import java.util.HashMap;
import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.UriMatcher;
import android.content.res.Resources;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;


/**
 * Provides access to a database of notes. Each note has a title, the note
 * itself, a creation date and a modified data.
 */
public class SimplistProvider extends ContentProvider {

	private static final String TAG = "ListDbProvider";

	private static final String DATABASE_NAME = "com.shoppersnote.db";
	private static final int DATABASE_VERSION = 4;

	private static HashMap<String, String> sListProjectionMap;
	private static HashMap<String, String> sItemProjectionMap;

	private static final int REQUEST_LIST = 1;
	private static final int REQUEST_LIST_ID = 2;
	private static final int REQUEST_ITEM = 3;
	private static final int REQUEST_ITEM_ID = 4;

	private static final UriMatcher sUriMatcher;

	@Override
	public String getType(Uri uri) {
		switch (sUriMatcher.match(uri)) {
		case REQUEST_LIST:
		case REQUEST_LIST_ID:
			return SimplistList.CONTENT_TYPE;

		case REQUEST_ITEM:
		case REQUEST_ITEM_ID:
			return SimplistItem.CONTENT_TYPE;

		default:
			throw new IllegalArgumentException("Unknown URI " + uri);
		}
	}

	static {
		sUriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
		sUriMatcher.addURI(MyShoppingList.AUTHORITY, SimplistList.TABLE_NAME,
				REQUEST_LIST);
		sUriMatcher.addURI(MyShoppingList.AUTHORITY, SimplistList.TABLE_NAME + "/#",
				REQUEST_LIST_ID);
		sUriMatcher.addURI(MyShoppingList.AUTHORITY, SimplistItem.TABLE_NAME,
				REQUEST_ITEM);
		sUriMatcher.addURI(MyShoppingList.AUTHORITY, SimplistItem.TABLE_NAME + "/#",
				REQUEST_ITEM_ID);

		sListProjectionMap = new HashMap<String, String>();
		sListProjectionMap.put(SimplistList.Columns._ID,SimplistList.Columns._ID);
		sListProjectionMap.put(SimplistList.Columns.NAME,SimplistList.Columns.NAME);
		sListProjectionMap.put(SimplistList.Columns.IS_DEFAULT,SimplistList.Columns.IS_DEFAULT);
		sListProjectionMap.put(SimplistList.Columns.CREATED_DATE,SimplistList.Columns.CREATED_DATE);
		sListProjectionMap.put(SimplistList.Columns.MODIFIED_DATE,SimplistList.Columns.MODIFIED_DATE);

		sItemProjectionMap = new HashMap<String, String>();
		sItemProjectionMap.put(SimplistItem.Columns._ID,SimplistItem.Columns._ID);
		sItemProjectionMap.put(SimplistItem.Columns.NAME,SimplistItem.Columns.NAME);
		sItemProjectionMap.put(SimplistItem.Columns.IS_CHECKED,SimplistItem.Columns.IS_CHECKED);
		sItemProjectionMap.put(SimplistItem.Columns.CREATED_DATE,SimplistItem.Columns.CREATED_DATE);
		sItemProjectionMap.put(SimplistItem.Columns.MODIFIED_DATE,SimplistItem.Columns.MODIFIED_DATE);
	}

	private static class DatabaseHelper extends SQLiteOpenHelper {

		DatabaseHelper(Context context) {
			super(context, DATABASE_NAME, null, DATABASE_VERSION);
		}

		@Override
		public void onCreate(SQLiteDatabase db) {
			db.execSQL(SimplistList.CREATE_STATEMENT);
			db.execSQL(SimplistItem.CREATE_STATEMENT);
		}

		@Override
		public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
			Log.w(TAG, "Upgrading database from version " + oldVersion + " to "
					+ newVersion);
		}
	}

	private DatabaseHelper mOpenHelper;

	@Override
	public boolean onCreate() {
		mOpenHelper = new DatabaseHelper(getContext());
		return true;
	}

	@Override
	public Cursor query(Uri uri, String[] projection, String selection,
			String[] selectionArgs, String sortOrder) {
		SQLiteQueryBuilder qb = new SQLiteQueryBuilder();

		String contentType = getType(uri);

		if (contentType == SimplistList.CONTENT_TYPE) {
			qb.setTables(SimplistList.TABLE_NAME);
			qb.setProjectionMap(sListProjectionMap);
			if (TextUtils.isEmpty(sortOrder)) {
				sortOrder = SimplistList.DEFAULT_SORT_ORDER;
			}
		} else if (contentType == SimplistItem.CONTENT_TYPE) {
			qb.setTables(SimplistItem.TABLE_NAME);
			qb.setProjectionMap(sItemProjectionMap);
			if (TextUtils.isEmpty(sortOrder)) {
				sortOrder = SimplistItem.DEFAULT_SORT_ORDER;
			}
		} else {
			throw new IllegalArgumentException("Unknown ContentType " + uri);
		}

		switch (sUriMatcher.match(uri)) {
		case REQUEST_LIST_ID:
			qb.appendWhere(SimplistList.Columns._ID + "="
					+ uri.getPathSegments().get(1));
			break;
		case REQUEST_ITEM_ID:
			qb.appendWhere(SimplistItem.Columns._ID + "="
					+ uri.getPathSegments().get(1));
			break;
		}
		// Get the database and run the query
		SQLiteDatabase db = mOpenHelper.getReadableDatabase();
		Cursor c = qb.query(db, projection, selection, selectionArgs, null,
				null, sortOrder);

		// Tell the cursor what uri to watch, so it knows when its source data
		// changes
		c.setNotificationUri(getContext().getContentResolver(), uri);
		return c;
	}

	@Override
	public Uri insert(Uri uri, ContentValues initialValues) {

		ContentValues values;
		if (initialValues != null) {
			values = new ContentValues(initialValues);
		} else {
			values = new ContentValues();
		}

		Long now = Long.valueOf(System.currentTimeMillis());

		SQLiteDatabase db = mOpenHelper.getWritableDatabase();
		long rowId;
		// Validate the requested uri
		switch (sUriMatcher.match(uri)) {
		case REQUEST_LIST:
			// Make sure that the fields are all set
			if (!values.containsKey(SimplistList.Columns.CREATED_DATE)) {
				values.put(SimplistList.Columns.CREATED_DATE, now);
			}

			if (!values.containsKey(SimplistList.Columns.MODIFIED_DATE)) {
				values.put(SimplistList.Columns.MODIFIED_DATE, now);
			}

			if (!values.containsKey(SimplistList.Columns.NAME)) {
				Resources r = Resources.getSystem();
				values.put(SimplistList.Columns.NAME,r.getString(android.R.string.untitled));
			}

			rowId = db.insert(SimplistList.TABLE_NAME,SimplistList.Columns.NAME, values);
			if (rowId > 0) {
				Uri noteUri = ContentUris.withAppendedId(SimplistList.CONTENT_URI, rowId);
				getContext().getContentResolver().notifyChange(noteUri, null);
				return noteUri;
			}
			break;
		case REQUEST_ITEM:
			// Make sure that the fields are all set
			if (!values.containsKey(SimplistItem.Columns.CREATED_DATE)) {
				values.put(SimplistItem.Columns.CREATED_DATE, now);
			}

			if (!values.containsKey(SimplistItem.Columns.MODIFIED_DATE)) {
				values.put(SimplistItem.Columns.MODIFIED_DATE, now);
			}

			if (!values.containsKey(SimplistItem.Columns.NAME)) {
				Resources r = Resources.getSystem();
				values.put(SimplistItem.Columns.NAME,r.getString(android.R.string.untitled));
			}

			if (!values.containsKey(SimplistItem.Columns.IS_CHECKED)) {
				values.put(SimplistItem.Columns.IS_CHECKED, 0);
			}

			rowId = db.insert(SimplistItem.TABLE_NAME,SimplistItem.Columns.NAME, values);
			if (rowId > 0) {
				Uri noteUri = ContentUris.withAppendedId(SimplistItem.CONTENT_URI, rowId);
				getContext().getContentResolver().notifyChange(noteUri, null);
				return noteUri;
			}
			break;
		}

		throw new SQLException("Failed to insert row into " + uri);
	}

	@Override
	public int delete(Uri uri, String where, String[] whereArgs) {
		SQLiteDatabase db = mOpenHelper.getWritableDatabase();
		int count;
		String id;
		switch (sUriMatcher.match(uri)) {
		case REQUEST_LIST:
			count = db.delete(SimplistList.TABLE_NAME, where, whereArgs);
			break;

		case REQUEST_LIST_ID:
			id = uri.getPathSegments().get(1);
			count = db.delete(
					SimplistList.TABLE_NAME,
					SimplistList.Columns._ID
					+ "="
					+ id
					+ (!TextUtils.isEmpty(where) ? " AND (" + where
					+ ')' : ""), whereArgs);
			break;

		case REQUEST_ITEM:
			count = db.delete(SimplistItem.TABLE_NAME, where, whereArgs);
			break;

		case REQUEST_ITEM_ID:
			id = uri.getPathSegments().get(1);
			count = db.delete(
					SimplistItem.TABLE_NAME,
					SimplistItem.Columns._ID
							+ "="
							+ id
							+ (!TextUtils.isEmpty(where) ? " AND (" + where
									+ ')' : ""), whereArgs);
			break;

		default:
			throw new IllegalArgumentException("Unknown URI " + uri);
		}

		getContext().getContentResolver().notifyChange(uri, null);
		return count;
	}

	@Override
	public int update(Uri uri, ContentValues values, String where,
			String[] whereArgs) {
		SQLiteDatabase db = mOpenHelper.getWritableDatabase();
		int count;
		String noteId;
		switch (sUriMatcher.match(uri)) {
		case REQUEST_LIST:
			count = db
					.update(SimplistList.TABLE_NAME, values, where, whereArgs);
			break;

		case REQUEST_LIST_ID:
			noteId = uri.getPathSegments().get(1);
			count = db.update(
					SimplistList.TABLE_NAME,
					values,
					SimplistList.Columns._ID
							+ "="
							+ noteId
							+ (!TextUtils.isEmpty(where) ? " AND (" + where
									+ ')' : ""), whereArgs);
			break;

		case REQUEST_ITEM:
			count = db
					.update(SimplistItem.TABLE_NAME, values, where, whereArgs);
			break;

		case REQUEST_ITEM_ID:
			noteId = uri.getPathSegments().get(1);
			count = db.update(
					SimplistItem.TABLE_NAME,
					values,
					SimplistItem.Columns._ID
							+ "="
							+ noteId
							+ (!TextUtils.isEmpty(where) ? " AND (" + where
									+ ')' : ""), whereArgs);
			break;

		default:
			throw new IllegalArgumentException("Unknown URI " + uri);
		}

		getContext().getContentResolver().notifyChange(uri, null);
		return count;
	}

}
