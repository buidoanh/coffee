package com.example.appadminapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.appadminapp.models.MenuDish;
import com.example.appadminapp.models.MenuItem;
import com.example.appadminapp.models.MenuCategory;
import com.example.appadminapp.models.Order;
import com.example.appadminapp.models.OrderItem;
import com.example.appadminapp.models.TableModel;
import com.example.appadminapp.models.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * DatabaseHelper: CRUD + order/order_items handling.
 *
 * Improvements in this updated version:
 * - Use try-with-resources to ensure Cursors and DB connections are closed reliably.
 * - Add transactional safety for insert/update order item operations.
 * - Add small compatibility alias getMenuItemsByCategory(...) that delegates to getMenuDishesByCategory(...).
 * - Keep existing APIs but make methods more robust and clearer.
 *
 * NOTE: adjust SQL / mapping if your schema or model field names differ.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";

    private static final String DATABASE_NAME = "appadmin.db";
    private static final int DATABASE_VERSION = 8; // bumped to add total_amount and paid_date columns if missing

    // USERS
    public static final String TABLE_USERS = "users";
    public static final String U_COL_ID = "id";
    public static final String U_COL_FULLNAME = "full_name";
    public static final String U_COL_USERNAME = "username";
    public static final String U_COL_EMAIL = "email";
    public static final String U_COL_PHONE = "phone";
    public static final String U_COL_PASSWORD = "password";
    public static final String U_COL_GENDER = "gender";
    public static final String U_COL_DOB = "dob";
    public static final String U_COL_ROLE = "role";

    // MENU (categories)
    public static final String TABLE_MENU = "menu_items";
    public static final String M_COL_ID = "id";
    public static final String M_COL_TITLE = "title";
    public static final String M_COL_IMAGE = "image";

    // DISHES (món trong từng loại)
    public static final String TABLE_MENU_DISHES = "menu_dishes";
    public static final String D_COL_ID = "id";
    public static final String D_COL_TITLE = "title";
    public static final String D_COL_PRICE = "price";
    public static final String D_COL_IMAGE = "image";
    public static final String D_COL_CATEGORY_ID = "category_id";
    public static final String D_COL_AVAILABLE = "available"; // 1 = available, 0 = not

    // ORDERS
    public static final String TABLE_ORDERS = "orders";
    public static final String O_COL_ID = "id";
    public static final String O_COL_ORDER_CODE = "order_code";
    public static final String O_COL_DATE = "date";
    public static final String O_COL_CUSTOMER = "customer";
    public static final String O_COL_TABLE = "table_name";
    public static final String O_COL_STATUS = "status";
    public static final String O_COL_TOTAL_AMOUNT = "total_amount";
    public static final String O_COL_PAID_DATE = "paid_date"; // new column for paid date

    // ORDER ITEMS (new)
    public static final String TABLE_ORDER_ITEMS = "order_items";
    public static final String OI_COL_ID = "id";
    public static final String OI_COL_ORDER_ID = "order_id";
    public static final String OI_COL_MENU_DISH_ID = "menu_dish_id";
    public static final String OI_COL_TITLE = "title";
    public static final String OI_COL_UNIT_PRICE = "unit_price";
    public static final String OI_COL_QTY = "qty";
    public static final String OI_COL_IMAGE = "image_uri";

    // TABLES
    public static final String TABLE_TABLES = "tables";
    public static final String T_COL_ID = "id";
    public static final String T_COL_NAME = "name";
    public static final String T_COL_STATUS = "status";

    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " ("
                    + U_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + U_COL_FULLNAME + " TEXT, "
                    + U_COL_USERNAME + " TEXT UNIQUE, "
                    + U_COL_EMAIL + " TEXT, "
                    + U_COL_PHONE + " TEXT, "
                    + U_COL_PASSWORD + " TEXT, "
                    + U_COL_GENDER + " TEXT, "
                    + U_COL_DOB + " TEXT, "
                    + U_COL_ROLE + " TEXT DEFAULT 'Nhân viên'"
                    + ");";

    private static final String CREATE_TABLE_MENU =
            "CREATE TABLE IF NOT EXISTS " + TABLE_MENU + " ("
                    + M_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + M_COL_TITLE + " TEXT, "
                    + M_COL_IMAGE + " TEXT"
                    + ");";

    private static final String CREATE_TABLE_MENU_DISHES =
            "CREATE TABLE IF NOT EXISTS " + TABLE_MENU_DISHES + " ("
                    + D_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + D_COL_TITLE + " TEXT, "
                    + D_COL_PRICE + " INTEGER, "
                    + D_COL_IMAGE + " TEXT, "
                    + D_COL_CATEGORY_ID + " INTEGER, "
                    + D_COL_AVAILABLE + " INTEGER DEFAULT 1"
                    + ");";

    private static final String CREATE_TABLE_ORDERS =
            "CREATE TABLE IF NOT EXISTS " + TABLE_ORDERS + " ("
                    + O_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + O_COL_ORDER_CODE + " INTEGER, "
                    + O_COL_DATE + " TEXT, "
                    + O_COL_CUSTOMER + " TEXT, "
                    + O_COL_TABLE + " TEXT, "
                    + O_COL_STATUS + " TEXT, "
                    + O_COL_TOTAL_AMOUNT + " INTEGER, "
                    + O_COL_PAID_DATE + " TEXT" // new column for paid date
                    + ");";

    private static final String CREATE_TABLE_ORDER_ITEMS =
            "CREATE TABLE IF NOT EXISTS " + TABLE_ORDER_ITEMS + " ("
                    + OI_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + OI_COL_ORDER_ID + " INTEGER, "
                    + OI_COL_MENU_DISH_ID + " INTEGER, "
                    + OI_COL_TITLE + " TEXT, "
                    + OI_COL_UNIT_PRICE + " INTEGER, "
                    + OI_COL_QTY + " INTEGER, "
                    + OI_COL_IMAGE + " TEXT"
                    + ");";

    private static final String CREATE_TABLE_TABLES =
            "CREATE TABLE IF NOT EXISTS " + TABLE_TABLES + " ("
                    + T_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + T_COL_NAME + " TEXT, "
                    + T_COL_STATUS + " TEXT"
                    + ");";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    // Đảm bảo constructor là private hoặc protected để chỉ dùng qua getInstance
    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_MENU);
        db.execSQL(CREATE_TABLE_MENU_DISHES);
        db.execSQL(CREATE_TABLE_ORDERS);
        db.execSQL(CREATE_TABLE_ORDER_ITEMS);
        db.execSQL(CREATE_TABLE_TABLES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_MENU);
        db.execSQL(CREATE_TABLE_MENU_DISHES);
        db.execSQL(CREATE_TABLE_ORDERS);
        db.execSQL(CREATE_TABLE_ORDER_ITEMS);
        db.execSQL(CREATE_TABLE_TABLES);

        // Add role column to users if missing
        try {
            if (!isColumnExists(db, TABLE_USERS, U_COL_ROLE)) {
                String alter = "ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + U_COL_ROLE + " TEXT DEFAULT 'Nhân viên'";
                db.execSQL(alter);
                Log.i(TAG, "Added column " + U_COL_ROLE + " to " + TABLE_USERS);
            }
        } catch (Exception e) {
            Log.e(TAG, "onUpgrade: failed to add role column", e);
        }
        // Add total_amount column to orders if missing
        try {
            if (!isColumnExists(db, TABLE_ORDERS, O_COL_TOTAL_AMOUNT)) {
                String alter = "ALTER TABLE " + TABLE_ORDERS + " ADD COLUMN " + O_COL_TOTAL_AMOUNT + " INTEGER DEFAULT 0";
                db.execSQL(alter);
                Log.i(TAG, "Added column " + O_COL_TOTAL_AMOUNT + " to " + TABLE_ORDERS);
            }
        } catch (Exception e) {
            Log.e(TAG, "onUpgrade: failed to add total_amount column", e);
        }
        // Add paid_date column to orders if missing
        try {
            if (!isColumnExists(db, TABLE_ORDERS, O_COL_PAID_DATE)) {
                String alter = "ALTER TABLE " + TABLE_ORDERS + " ADD COLUMN " + O_COL_PAID_DATE + " TEXT";
                db.execSQL(alter);
                Log.i(TAG, "Added column " + O_COL_PAID_DATE + " to " + TABLE_ORDERS);
            }
        } catch (Exception e) {
            Log.e(TAG, "onUpgrade: failed to add paid_date column", e);
        }
        // Future migrations can be handled here by checking oldVersion/newVersion
    }

    private boolean isColumnExists(SQLiteDatabase db, String tableName, String columnName) {
        try (Cursor cursor = db.rawQuery("PRAGMA table_info(" + tableName + ")", null)) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String col = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    if (columnName.equalsIgnoreCase(col)) {
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "isColumnExists error", e);
        }
        return false;
    }

    // ---------- USERS ----------
    public long addUser(User user) {
        long id = -1;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues cv = new ContentValues();
            cv.put(U_COL_FULLNAME, user.getFullName());
            cv.put(U_COL_USERNAME, user.getUsername());
            cv.put(U_COL_EMAIL, user.getEmail());
            cv.put(U_COL_PHONE, user.getPhone());
            cv.put(U_COL_PASSWORD, user.getPassword());
            cv.put(U_COL_GENDER, user.getGender());
            cv.put(U_COL_DOB, user.getDob());
            cv.put(U_COL_ROLE, user.getRole() != null ? user.getRole() : "Nhân viên");
            id = db.insertOrThrow(TABLE_USERS, null, cv);
        } catch (Exception e) {
            Log.e(TAG, "addUser error", e);
        }
        return id;
    }

    public boolean isUsernameExists(String username) {
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.query(TABLE_USERS, new String[]{U_COL_ID}, U_COL_USERNAME + " = ?", new String[]{username}, null, null, null)) {
            return c != null && c.getCount() > 0;
        } catch (Exception e) {
            Log.e(TAG, "isUsernameExists error", e);
            return false;
        }
    }

    /**
     * checkUser: used by LoginActivity to verify username + password.
     * Note: passwords are stored as plaintext in this demo. For production, use hashing.
     */
    public boolean checkUser(String username, String password) {
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.query(TABLE_USERS, new String[]{U_COL_ID},
                     U_COL_USERNAME + " = ? AND " + U_COL_PASSWORD + " = ?",
                     new String[]{username, password}, null, null, null)) {
            return c != null && c.getCount() > 0;
        } catch (Exception e) {
            Log.e(TAG, "checkUser error", e);
            return false;
        }
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_USERS + " ORDER BY " + U_COL_ID + " ASC";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, null)) {
            if (c != null && c.moveToFirst()) {
                int idxId = c.getColumnIndexOrThrow(U_COL_ID);
                int idxFull = c.getColumnIndexOrThrow(U_COL_FULLNAME);
                int idxUser = c.getColumnIndexOrThrow(U_COL_USERNAME);
                int idxEmail = c.getColumnIndexOrThrow(U_COL_EMAIL);
                int idxPhone = c.getColumnIndexOrThrow(U_COL_PHONE);
                int idxPass = c.getColumnIndexOrThrow(U_COL_PASSWORD);
                int idxGender = c.getColumnIndexOrThrow(U_COL_GENDER);
                int idxDob = c.getColumnIndexOrThrow(U_COL_DOB);
                int idxRole = c.getColumnIndex(U_COL_ROLE);

                do {
                    User u = new User();
                    u.setId(c.getLong(idxId));
                    u.setFullName(c.getString(idxFull));
                    u.setUsername(c.getString(idxUser));
                    u.setEmail(c.getString(idxEmail));
                    u.setPhone(c.getString(idxPhone));
                    u.setPassword(c.getString(idxPass));
                    u.setGender(c.getString(idxGender));
                    u.setDob(c.getString(idxDob));
                    if (idxRole != -1) {
                        u.setRole(c.getString(idxRole));
                    } else {
                        u.setRole("Nhân viên");
                    }
                    list.add(u);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "getAllUsers error", e);
        }
        return list;
    }

    public int updateUser(User user) {
        int rows = 0;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues cv = new ContentValues();
            cv.put(U_COL_FULLNAME, user.getFullName());
            cv.put(U_COL_EMAIL, user.getEmail());
            cv.put(U_COL_PHONE, user.getPhone());
            cv.put(U_COL_GENDER, user.getGender());
            cv.put(U_COL_DOB, user.getDob());
            cv.put(U_COL_ROLE, user.getRole());
            rows = db.update(TABLE_USERS, cv, U_COL_ID + " = ?", new String[]{String.valueOf(user.getId())});
        } catch (Exception e) {
            Log.e(TAG, "updateUser error", e);
        }
        return rows;
    }

    public int deleteUserById(int userId) {
        int rows = 0;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            rows = db.delete(TABLE_USERS, U_COL_ID + " = ?", new String[]{String.valueOf(userId)});
        } catch (Exception e) {
            Log.e(TAG, "deleteUserById error", e);
        }
        return rows;
    }

    /**
     * Lấy userId từ username (dùng cho đồng bộ dữ liệu user)
     */
    public long getUserIdByUsername(String username) {
        long userId = -1;
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.query(TABLE_USERS, new String[]{U_COL_ID}, U_COL_USERNAME + " = ?", new String[]{username}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                userId = c.getLong(c.getColumnIndexOrThrow(U_COL_ID));
            }
        } catch (Exception e) {
            Log.e(TAG, "getUserIdByUsername error", e);
        }
        return userId;
    }

    // ---------- MENU (menu_items / categories) ----------
    public long addMenuItem(MenuItem m) {
        long id = -1;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues cv = new ContentValues();
            cv.put(M_COL_TITLE, m.getTitle());
            if (m.hasImageUri()) {
                cv.put(M_COL_IMAGE, m.getImageUri());
            } else {
                cv.put(M_COL_IMAGE, String.valueOf(m.getImageRes()));
            }
            id = db.insert(TABLE_MENU, null, cv);
        } catch (Exception e) {
            Log.e(TAG, "addMenuItem error", e);
        }
        return id;
    }

    public List<MenuItem> getAllMenuItems() {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_MENU + " ORDER BY " + M_COL_ID + " DESC";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, null)) {
            if (c != null && c.moveToFirst()) {
                do {
                    MenuItem m = new MenuItem();
                    m.setId(c.getLong(c.getColumnIndexOrThrow(M_COL_ID)));
                    m.setTitle(c.getString(c.getColumnIndexOrThrow(M_COL_TITLE)));
                    String imgStr = c.getString(c.getColumnIndexOrThrow(M_COL_IMAGE));
                    if (imgStr != null) {
                        imgStr = imgStr.trim();
                        try {
                            int res = Integer.parseInt(imgStr);
                            m.setImageRes(res);
                            m.setImageUri("");
                        } catch (Exception e) {
                            m.setImageRes(0);
                            m.setImageUri(imgStr);
                        }
                    } else {
                        m.setImageRes(0);
                        m.setImageUri("");
                    }
                    list.add(m);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "getAllMenuItems error", e);
        }
        return list;
    }

    /**
     * Thêm một Category (sử dụng cùng bảng menu_items).
     * imageUri: lưu string Uri (vì user chọn ảnh từ Files/Google)
     */
    public long addCategory(MenuCategory cmt) {
        long id = -1;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues cv = new ContentValues();
            cv.put(M_COL_TITLE, cmt.getTitle());
            cv.put(M_COL_IMAGE, cmt.getImageUri()); // lưu uri string (null nếu không chọn)
            id = db.insert(TABLE_MENU, null, cv);
        } catch (Exception e) {
            Log.e(TAG, "addCategory error", e);
        }
        return id;
    }

    public List<MenuCategory> getAllCategories() {
        List<MenuCategory> list = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_MENU + " ORDER BY " + M_COL_ID + " ASC";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, null)) {
            if (c != null && c.moveToFirst()) {
                int idxId = c.getColumnIndexOrThrow(M_COL_ID);
                int idxTitle = c.getColumnIndexOrThrow(M_COL_TITLE);
                int idxImage = c.getColumnIndexOrThrow(M_COL_IMAGE);
                do {
                    MenuCategory m = new MenuCategory();
                    m.setId(c.getLong(idxId));
                    m.setTitle(c.getString(idxTitle));
                    m.setImageUri(c.getString(idxImage));
                    list.add(m);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "getAllCategories error", e);
        }
        return list;
    }

    // Compatibility alias for code expecting "getMenuItemsByCategory"
    public List<MenuDish> getMenuItemsByCategory(long categoryId) {
        return getMenuDishesByCategory(categoryId);
    }

    // ---------- DISHES (menu_dishes) ----------
    public long addMenuDish(MenuDish dish) {
        long id = -1;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues cv = new ContentValues();
            cv.put(D_COL_TITLE, dish.getTitle());
            cv.put(D_COL_PRICE, dish.getPrice());
            cv.put(D_COL_IMAGE, dish.getImageUri());
            cv.put(D_COL_CATEGORY_ID, dish.getCategoryId());
            cv.put(D_COL_AVAILABLE, dish.isAvailable() ? 1 : 0);
            id = db.insert(TABLE_MENU_DISHES, null, cv);
        } catch (Exception e) {
            Log.e(TAG, "addMenuDish error", e);
        }
        return id;
    }

    public List<MenuDish> getMenuDishesByCategory(long categoryId) {
        List<MenuDish> list = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_MENU_DISHES + " WHERE " + D_COL_CATEGORY_ID + " = ? ORDER BY " + D_COL_ID + " DESC";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, new String[]{String.valueOf(categoryId)})) {
            if (c != null && c.moveToFirst()) {
                int idxId = c.getColumnIndexOrThrow(D_COL_ID);
                int idxTitle = c.getColumnIndexOrThrow(D_COL_TITLE);
                int idxPrice = c.getColumnIndexOrThrow(D_COL_PRICE);
                int idxImage = c.getColumnIndexOrThrow(D_COL_IMAGE);
                int idxAvailable = c.getColumnIndexOrThrow(D_COL_AVAILABLE);
                int idxCat = c.getColumnIndexOrThrow(D_COL_CATEGORY_ID);
                do {
                    MenuDish d = new MenuDish();
                    d.setId(c.getLong(idxId));
                    d.setTitle(c.getString(idxTitle));
                    d.setPrice(c.getLong(idxPrice));
                    d.setImageUri(c.getString(idxImage));
                    d.setCategoryId(c.getLong(idxCat));
                    d.setAvailable(c.getInt(idxAvailable) == 1);
                    list.add(d);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "getMenuDishesByCategory error", e);
        }
        return list;
    }

    /**
     * Lấy tất cả món trong bảng menu_dishes (không filter theo category)
     */
    public List<MenuDish> getAllMenuDishes() {
        List<MenuDish> list = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_MENU_DISHES + " ORDER BY " + D_COL_ID + " ASC";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, null)) {
            if (c != null && c.moveToFirst()) {
                int idxId = c.getColumnIndexOrThrow(D_COL_ID);
                int idxTitle = c.getColumnIndexOrThrow(D_COL_TITLE);
                int idxPrice = c.getColumnIndexOrThrow(D_COL_PRICE);
                int idxImage = c.getColumnIndexOrThrow(D_COL_IMAGE);
                int idxCategory = c.getColumnIndexOrThrow(D_COL_CATEGORY_ID);
                int idxAvailable = c.getColumnIndexOrThrow(D_COL_AVAILABLE);
                do {
                    MenuDish d = new MenuDish();
                    d.setId(c.getLong(idxId));
                    d.setTitle(c.getString(idxTitle));
                    d.setPrice(c.getLong(idxPrice));
                    d.setImageUri(c.getString(idxImage));
                    d.setCategoryId(c.getLong(idxCategory));
                    d.setAvailable(c.getInt(idxAvailable) == 1);
                    list.add(d);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "getAllMenuDishes error", e);
        }
        return list;
    }

    public int updateMenuDish(MenuDish dish) {
        int rows = 0;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues cv = new ContentValues();
            cv.put(D_COL_TITLE, dish.getTitle());
            cv.put(D_COL_PRICE, dish.getPrice());
            cv.put(D_COL_IMAGE, dish.getImageUri());
            cv.put(D_COL_CATEGORY_ID, dish.getCategoryId());
            cv.put(D_COL_AVAILABLE, dish.isAvailable() ? 1 : 0);
            rows = db.update(TABLE_MENU_DISHES, cv, D_COL_ID + " = ?", new String[]{String.valueOf(dish.getId())});
        } catch (Exception e) {
            Log.e(TAG, "updateMenuDish error", e);
        }
        return rows;
    }

    public int deleteMenuDishById(long dishId) {
        int rows = 0;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            rows = db.delete(TABLE_MENU_DISHES, D_COL_ID + " = ?", new String[]{String.valueOf(dishId)});
        } catch (Exception e) {
            Log.e(TAG, "deleteMenuDishById error", e);
        }
        return rows;
    }

    public int getMenuDishCountByCategory(long categoryId) {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM " + TABLE_MENU_DISHES + " WHERE " + D_COL_CATEGORY_ID + " = ?";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, new String[]{String.valueOf(categoryId)})) {
            if (c != null && c.moveToFirst()) {
                count = c.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "getMenuDishCountByCategory error", e);
        }
        return count;
    }

    // ---------- ORDERS ----------
    public long addOrder(Order o) {
        long id = -1;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues cv = new ContentValues();
            cv.put(O_COL_ORDER_CODE, o.getOrderId());
            cv.put(O_COL_DATE, o.getDate());
            cv.put(O_COL_CUSTOMER, o.getCustomerName());
            cv.put(O_COL_TABLE, o.getTable());
            cv.put(O_COL_STATUS, o.getStatus());
            id = db.insert(TABLE_ORDERS, null, cv);
        } catch (Exception e) {
            Log.e(TAG, "addOrder error", e);
        }
        return id;
    }

    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_ORDERS + " ORDER BY " + O_COL_ID + " DESC";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, null)) {
            if (c != null && c.moveToFirst()) {
                do {
                    Order o = new Order();
                    o.setId(c.getLong(c.getColumnIndexOrThrow(O_COL_ID)));
                    o.setOrderId(c.getInt(c.getColumnIndexOrThrow(O_COL_ORDER_CODE)));
                    o.setDate(c.getString(c.getColumnIndexOrThrow(O_COL_DATE)));
                    o.setCustomerName(c.getString(c.getColumnIndexOrThrow(O_COL_CUSTOMER)));
                    o.setTable(c.getString(c.getColumnIndexOrThrow(O_COL_TABLE)));
                    o.setStatus(c.getString(c.getColumnIndexOrThrow(O_COL_STATUS)));
                    list.add(o);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "getAllOrders error", e);
        }
        return list;
    }

    public Order getOrderByCode(int orderCode) {
        String selection = O_COL_ORDER_CODE + " = ?";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.query(TABLE_ORDERS, null, selection, new String[]{String.valueOf(orderCode)}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                Order o = new Order();
                o.setId(c.getLong(c.getColumnIndexOrThrow(O_COL_ID)));
                o.setOrderId(c.getInt(c.getColumnIndexOrThrow(O_COL_ORDER_CODE)));
                o.setDate(c.getString(c.getColumnIndexOrThrow(O_COL_DATE)));
                o.setCustomerName(c.getString(c.getColumnIndexOrThrow(O_COL_CUSTOMER)));
                o.setTable(c.getString(c.getColumnIndexOrThrow(O_COL_TABLE)));
                o.setStatus(c.getString(c.getColumnIndexOrThrow(O_COL_STATUS)));
                return o;
            }
        } catch (Exception e) {
            Log.e(TAG, "getOrderByCode error", e);
        }
        return null;
    }

    /**
     * New: get order by DB primary id (O_COL_ID)
     */
    public Order getOrderById(long id) {
        if (id <= 0) return null;
        String selection = O_COL_ID + " = ?";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.query(TABLE_ORDERS, null, selection, new String[]{String.valueOf(id)}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                Order o = new Order();
                o.setId(c.getLong(c.getColumnIndexOrThrow(O_COL_ID)));
                o.setOrderId(c.getInt(c.getColumnIndexOrThrow(O_COL_ORDER_CODE)));
                o.setDate(c.getString(c.getColumnIndexOrThrow(O_COL_DATE)));
                o.setCustomerName(c.getString(c.getColumnIndexOrThrow(O_COL_CUSTOMER)));
                o.setTable(c.getString(c.getColumnIndexOrThrow(O_COL_TABLE)));
                o.setStatus(c.getString(c.getColumnIndexOrThrow(O_COL_STATUS)));
                return o;
            }
        } catch (Exception e) {
            Log.e(TAG, "getOrderById error", e);
        }
        return null;
    }

    public int updateOrderStatus(int orderCode, String newStatus) {
        int rows = 0;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues cv = new ContentValues();
            cv.put(O_COL_STATUS, newStatus);
            rows = db.update(TABLE_ORDERS, cv, O_COL_ORDER_CODE + " = ?", new String[]{String.valueOf(orderCode)});
        } catch (Exception e) {
            Log.e(TAG, "updateOrderStatus error", e);
        }
        return rows;
    }

    /**
     * Cập nhật trạng thái và thời gian cho đơn hàng
     */
    public int updateOrderStatusAndTime(long orderId, String newStatus, String newDate) {
        int rows = 0;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues cv = new ContentValues();
            cv.put(O_COL_STATUS, newStatus);
            cv.put(O_COL_DATE, newDate);
            cv.put(O_COL_PAID_DATE, newDate);
            rows = db.update(TABLE_ORDERS, cv, O_COL_ID + " = ?", new String[]{String.valueOf(orderId)});
        } catch (Exception e) {
            Log.e(TAG, "updateOrderStatusAndTime error", e);
        }
        return rows;
    }

    public int deleteOrderByCode(int orderCode) {
        int rows = 0;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            rows = db.delete(TABLE_ORDERS, O_COL_ORDER_CODE + " = ?", new String[]{String.valueOf(orderCode)});
        } catch (Exception e) {
            Log.e(TAG, "deleteOrderByCode error", e);
        }
        return rows;
    }

    // ---------- Paid orders helper ----------
    /**
     * Get list of paid orders (status = 'PAID')
     */
    public List<Order> getPaidOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_ORDERS + " WHERE " + O_COL_STATUS + " = ? ORDER BY " + O_COL_DATE + " DESC";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, new String[]{"PAID"})) {
            if (c != null && c.moveToFirst()) {
                do {
                    Order o = new Order();
                    o.setId(c.getLong(c.getColumnIndexOrThrow(O_COL_ID)));
                    o.setOrderId(c.getInt(c.getColumnIndexOrThrow(O_COL_ORDER_CODE)));
                    o.setDate(c.getString(c.getColumnIndexOrThrow(O_COL_DATE)));
                    o.setCustomerName(c.getString(c.getColumnIndexOrThrow(O_COL_CUSTOMER)));
                    o.setTable(c.getString(c.getColumnIndexOrThrow(O_COL_TABLE)));
                    o.setStatus(c.getString(c.getColumnIndexOrThrow(O_COL_STATUS)));
                    list.add(o);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "getPaidOrders error", e);
        }
        return list;
    }

    /**
     * Get total revenue and list of paid orders by date range (inclusive)
     */
    public List<Order> getPaidOrdersByDateRange(String fromDate, String toDate) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_ORDERS + " WHERE " + O_COL_STATUS + " = ? AND " + O_COL_PAID_DATE + " >= ? AND " + O_COL_PAID_DATE + " <= ? ORDER BY " + O_COL_PAID_DATE + " DESC";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, new String[]{"PAID", fromDate, toDate})) {
            if (c != null && c.moveToFirst()) {
                do {
                    Order o = new Order();
                    o.setId(c.getLong(c.getColumnIndexOrThrow(O_COL_ID)));
                    o.setOrderId(c.getInt(c.getColumnIndexOrThrow(O_COL_ORDER_CODE)));
                    o.setDate(c.getString(c.getColumnIndexOrThrow(O_COL_DATE)));
                    o.setCustomerName(c.getString(c.getColumnIndexOrThrow(O_COL_CUSTOMER)));
                    o.setTable(c.getString(c.getColumnIndexOrThrow(O_COL_TABLE)));
                    o.setStatus(c.getString(c.getColumnIndexOrThrow(O_COL_STATUS)));
                    o.setTotalAmount(c.getInt(c.getColumnIndexOrThrow(O_COL_TOTAL_AMOUNT)));
                    o.setPaidDate(c.getString(c.getColumnIndexOrThrow(O_COL_PAID_DATE)));
                    list.add(o);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "getPaidOrdersByDateRange error", e);
        }
        return list;
    }

    /**
     * Get total revenue by date range (inclusive)
     */
    public int getTotalRevenueByDateRange(String fromDate, String toDate) {
        int total = 0;
        String sql = "SELECT SUM(" + O_COL_TOTAL_AMOUNT + ") FROM " + TABLE_ORDERS + " WHERE " + O_COL_STATUS + " = ? AND " + O_COL_PAID_DATE + " >= ? AND " + O_COL_PAID_DATE + " <= ?";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, new String[]{"PAID", fromDate, toDate})) {
            if (c != null && c.moveToFirst()) {
                total = c.isNull(0) ? 0 : c.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "getTotalRevenueByDateRange error", e);
        }
        return total;
    }

    // ---------- TABLES ----------
    public long addTable(TableModel t) {
        long id = -1;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues cv = new ContentValues();
            cv.put(T_COL_NAME, t.getName());
            cv.put(T_COL_STATUS, t.getStatus() != null ? t.getStatus() : "free");
            id = db.insert(TABLE_TABLES, null, cv);
        } catch (Exception e) {
            Log.e(TAG, "addTable error", e);
        }
        return id;
    }

    public List<TableModel> getAllTables() {
        List<TableModel> list = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_TABLES + " ORDER BY " + T_COL_ID + " ASC";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, null)) {
            if (c != null && c.moveToFirst()) {
                do {
                    TableModel t = new TableModel();
                    t.setId(c.getInt(c.getColumnIndexOrThrow(T_COL_ID)));
                    t.setName(c.getString(c.getColumnIndexOrThrow(T_COL_NAME)));
                    t.setStatus(c.getString(c.getColumnIndexOrThrow(T_COL_STATUS)));
                    list.add(t);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "getAllTables error", e);
        }
        return list;
    }

    public int updateTableStatus(int tableId, String newStatus) {
        int rows = 0;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues cv = new ContentValues();
            cv.put(T_COL_STATUS, newStatus);
            rows = db.update(TABLE_TABLES, cv, T_COL_ID + " = ?", new String[]{String.valueOf(tableId)});
        } catch (Exception e) {
            Log.e(TAG, "updateTableStatus error", e);
        }
        return rows;
    }

    public int updateTableName(int tableId, String newName) {
        int rows = 0;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues cv = new ContentValues();
            cv.put(T_COL_NAME, newName);
            rows = db.update(TABLE_TABLES, cv, T_COL_ID + " = ?", new String[]{String.valueOf(tableId)});
        } catch (Exception e) {
            Log.e(TAG, "updateTableName error", e);
        }
        return rows;
    }

    public int deleteTableById(int tableId) {
        int rows = 0;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            rows = db.delete(TABLE_TABLES, T_COL_ID + " = ?", new String[]{String.valueOf(tableId)});
        } catch (Exception e) {
            Log.e(TAG, "deleteTableById error", e);
        }
        return rows;
    }

    public int getTableCount() {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM " + TABLE_TABLES;
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, null)) {
            if (c != null && c.moveToFirst()) {
                count = c.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "getTableCount error", e);
        }
        return count;
    }

    public int getNextTableNumber() {
        int max = 0;
        String sql = "SELECT " + T_COL_NAME + " FROM " + TABLE_TABLES;
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, null)) {
            if (c != null && c.moveToFirst()) {
                Pattern p = Pattern.compile("^B(\\d+)$", Pattern.CASE_INSENSITIVE);
                do {
                    String name = c.getString(0);
                    if (name == null) continue;
                    Matcher m = p.matcher(name.trim());
                    if (m.find()) {
                        try {
                            int val = Integer.parseInt(m.group(1));
                            if (val > max) max = val;
                        } catch (NumberFormatException ignored) {
                        }
                    }
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "getNextTableNumber error", e);
        }

        if (max > 0) return max + 1;
        return getTableCount() + 1;
    }

    // ---------- ORDER_ITEMS (new methods) ----------
    /**
     * Find open order id for a table (by table id). Returns -1 if not found.
     * Note: uses table name in orders.table_name and status == "OPEN"
     */
    public long getOpenOrderIdForTable(long tableId) {
        String tableName = getTableNameById(tableId);
        if (tableName == null) return -1;
        String selection = O_COL_TABLE + " = ? AND " + O_COL_STATUS + " = ?";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.query(TABLE_ORDERS, new String[]{O_COL_ID}, selection, new String[]{tableName, "OPEN"}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                return c.getLong(c.getColumnIndexOrThrow(O_COL_ID));
            }
        } catch (Exception e) {
            Log.e(TAG, "getOpenOrderIdForTable error", e);
        }
        return -1;
    }

    /**
     * Create or get an open order for a given table id. Returns order_id (primary key).
     */
    public long createOrGetOpenOrderForTable(long tableId) {
        long existing = getOpenOrderIdForTable(tableId);
        if (existing != -1) return existing;

        String tableName = getTableNameById(tableId);
        if (tableName == null) return -1;

        long id = -1;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            db.beginTransaction();
            try {
                long orderCode = System.currentTimeMillis() / 1000L; // simple code
                String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
                ContentValues cv = new ContentValues();
                cv.put(O_COL_ORDER_CODE, orderCode);
                cv.put(O_COL_DATE, date);
                cv.put(O_COL_CUSTOMER, "");
                cv.put(O_COL_TABLE, tableName);
                cv.put(O_COL_STATUS, "OPEN");
                id = db.insert(TABLE_ORDERS, null, cv);
                db.setTransactionSuccessful();
            } catch (Exception e) {
                Log.e(TAG, "createOrGetOpenOrderForTable insert error", e);
            } finally {
                db.endTransaction();
            }
        } catch (Exception e) {
            Log.e(TAG, "createOrGetOpenOrderForTable error", e);
        }
        return id;
    }

    /**
     * Add or update an order item in a specific order.
     * If same menu_dish_id exists in the order -> increase qty.
     * Returns item id (if inserted) or existing item id (if updated) or -1 on error.
     */
    public long addOrUpdateOrderItem(long orderId, long menuDishId, String title, long unitPrice, int qty, String imageUri) {
        if (orderId <= 0) return -1;
        long resultId = -1;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            db.beginTransaction();
            try (Cursor c = db.query(TABLE_ORDER_ITEMS, null,
                    OI_COL_ORDER_ID + " = ? AND " + OI_COL_MENU_DISH_ID + " = ?",
                    new String[]{String.valueOf(orderId), String.valueOf(menuDishId)}, null, null, null)) {

                if (c != null && c.moveToFirst()) {
                    int idxQty = c.getColumnIndexOrThrow(OI_COL_QTY);
                    long itemId = c.getLong(c.getColumnIndexOrThrow(OI_COL_ID));
                    int oldQty = c.getInt(idxQty);
                    int newQty = oldQty + qty;
                    ContentValues cv = new ContentValues();
                    cv.put(OI_COL_QTY, newQty);
                    int updated = db.update(TABLE_ORDER_ITEMS, cv, OI_COL_ID + " = ?", new String[]{String.valueOf(itemId)});
                    if (updated > 0) resultId = itemId;
                } else {
                    ContentValues cv = new ContentValues();
                    cv.put(OI_COL_ORDER_ID, orderId);
                    cv.put(OI_COL_MENU_DISH_ID, menuDishId);
                    cv.put(OI_COL_TITLE, title);
                    cv.put(OI_COL_UNIT_PRICE, unitPrice);
                    cv.put(OI_COL_QTY, qty);
                    cv.put(OI_COL_IMAGE, imageUri);
                    resultId = db.insert(TABLE_ORDER_ITEMS, null, cv);
                }
                db.setTransactionSuccessful();
            } catch (Exception e) {
                Log.e(TAG, "addOrUpdateOrderItem error", e);
                resultId = -1;
            } finally {
                db.endTransaction();
            }
        } catch (Exception e) {
            Log.e(TAG, "addOrUpdateOrderItem outer error", e);
        }
        return resultId;
    }

    /**
     * Convenience method: add an order item by passing tableId (caller doesn't need to manage order).
     * This will create (or reuse) an OPEN order for the table, then insert/update the item.
     * Returns item id or -1 on error.
     */
    public long addOrderItemForTable(long tableId, long menuDishId, String title, long unitPrice, int qty, String imageUri) {
        if (tableId <= 0 || qty <= 0) return -1;
        long orderId = createOrGetOpenOrderForTable(tableId);
        if (orderId <= 0) return -1;
        return addOrUpdateOrderItem(orderId, menuDishId, title, unitPrice, qty, imageUri);
    }

    /**
     * Get order items for table (open order only). Returns empty list if none.
     */
    public List<OrderItem> getOrderItemsByTable(long tableId) {
        List<OrderItem> list = new ArrayList<>();
        long orderId = getOpenOrderIdForTable(tableId);
        if (orderId == -1) return list;
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.query(TABLE_ORDER_ITEMS, null, OI_COL_ORDER_ID + " = ?", new String[]{String.valueOf(orderId)}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                do {
                    OrderItem it = new OrderItem();
                    it.setId(c.getLong(c.getColumnIndexOrThrow(OI_COL_ID)));
                    it.setOrderId(c.getLong(c.getColumnIndexOrThrow(OI_COL_ORDER_ID)));
                    it.setMenuDishId(c.getLong(c.getColumnIndexOrThrow(OI_COL_MENU_DISH_ID)));
                    it.setTitle(c.getString(c.getColumnIndexOrThrow(OI_COL_TITLE)));
                    it.setUnitPrice(c.getLong(c.getColumnIndexOrThrow(OI_COL_UNIT_PRICE)));
                    it.setQty(c.getInt(c.getColumnIndexOrThrow(OI_COL_QTY)));
                    it.setImageUri(c.getString(c.getColumnIndexOrThrow(OI_COL_IMAGE)));
                    list.add(it);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "getOrderItemsByTable error", e);
        }
        return list;
    }

    /**
     * Compute total for open order of table.
     */
    public long getOrderTotalByTable(long tableId) {
        long total = 0;
        long orderId = getOpenOrderIdForTable(tableId);
        if (orderId == -1) return 0;
        String sql = "SELECT SUM(" + OI_COL_UNIT_PRICE + " * " + OI_COL_QTY + ") FROM " + TABLE_ORDER_ITEMS + " WHERE " + OI_COL_ORDER_ID + " = ?";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, new String[]{String.valueOf(orderId)})) {
            if (c != null && c.moveToFirst()) {
                total = c.isNull(0) ? 0 : c.getLong(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "getOrderTotalByTable error", e);
        }
        return total;
    }

    /**
     * Clear (finalize) order for table: mark order as PAID but KEEP order_items (so details remain).
     * Returns 1 on success (order updated), 0 if nothing done.
     */
    public int clearOrderByTable(long tableId) {
        long orderId = getOpenOrderIdForTable(tableId);
        if (orderId == -1) return 0;
        int rows = 0;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues cv = new ContentValues();
            cv.put(O_COL_STATUS, "PAID");
            rows = db.update(TABLE_ORDERS, cv, O_COL_ID + " = ?", new String[]{String.valueOf(orderId)});
            // DO NOT delete order_items - keep for reporting/history
        } catch (Exception e) {
            Log.e(TAG, "clearOrderByTable error", e);
        }
        return rows;
    }

    /**
     * Get order items for a specific order id (DB primary id).
     */
    public List<OrderItem> getOrderItemsByOrderId(long orderId) {
        List<OrderItem> list = new ArrayList<>();
        if (orderId <= 0) return list;
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.query(TABLE_ORDER_ITEMS, null, OI_COL_ORDER_ID + " = ?", new String[]{String.valueOf(orderId)}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                do {
                    OrderItem it = new OrderItem();
                    it.setId(c.getLong(c.getColumnIndexOrThrow(OI_COL_ID)));
                    it.setOrderId(c.getLong(c.getColumnIndexOrThrow(OI_COL_ORDER_ID)));
                    it.setMenuDishId(c.getLong(c.getColumnIndexOrThrow(OI_COL_MENU_DISH_ID)));
                    it.setTitle(c.getString(c.getColumnIndexOrThrow(OI_COL_TITLE)));
                    it.setUnitPrice(c.getLong(c.getColumnIndexOrThrow(OI_COL_UNIT_PRICE)));
                    it.setQty(c.getInt(c.getColumnIndexOrThrow(OI_COL_QTY)));
                    it.setImageUri(c.getString(c.getColumnIndexOrThrow(OI_COL_IMAGE)));
                    list.add(it);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "getOrderItemsByOrderId error", e);
        }
        return list;
    }

    // helper: get table name by id
    private String getTableNameById(long tableId) {
        String result = null;
        String selection = T_COL_ID + " = ?";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.query(TABLE_TABLES, new String[]{T_COL_NAME}, selection, new String[]{String.valueOf(tableId)}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                result = c.getString(c.getColumnIndexOrThrow(T_COL_NAME));
            }
        } catch (Exception e) {
            Log.e(TAG, "getTableNameById error", e);
        }
        return result;
    }

    /**
     * Lấy role của user theo username
     */
    public String getUserRole(String username) {
        String role = null;
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.query(TABLE_USERS, new String[]{U_COL_ROLE}, U_COL_USERNAME + " = ?", new String[]{username}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int idxRole = c.getColumnIndexOrThrow(U_COL_ROLE);
                role = c.getString(idxRole);
            }
        } catch (Exception e) {
            Log.e(TAG, "getUserRole error", e);
        }
        return role;
    }

    // Lấy hoặc tạo order trạng thái CART cho user
    public long getOrCreateCartOrderId(long userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        long orderId = -1;
        Cursor c = db.rawQuery("SELECT id FROM orders WHERE customer=? AND status=? LIMIT 1", new String[]{String.valueOf(userId), "CART"});
        if (c.moveToFirst()) {
            orderId = c.getLong(0);
        } else {
            ContentValues v = new ContentValues();
            v.put("customer", userId);
            v.put("date", System.currentTimeMillis());
            v.put("status", "CART");
            v.put(O_COL_ORDER_CODE, System.currentTimeMillis() / 1000L); // Đảm bảo luôn có mã đơn duy nhất
            orderId = db.insert("orders", null, v);
        }
        c.close();
        return orderId;
    }

    // Thêm món vào giỏ hàng (order_items của order CART)
    public void addToCart(long userId, MenuDish dish, int quantity) {
        long orderId = getOrCreateCartOrderId(userId);
        SQLiteDatabase db = this.getWritableDatabase();
        // Kiểm tra đã có món này trong giỏ chưa
        Cursor c = db.rawQuery("SELECT id, qty FROM order_items WHERE order_id=? AND menu_dish_id=?", new String[]{String.valueOf(orderId), String.valueOf(dish.getId())});
        if (c.moveToFirst()) {
            // Nếu đã có thì tăng số lượng
            long itemId = c.getLong(0);
            int oldQty = c.getInt(1);
            ContentValues v = new ContentValues();
            v.put("qty", oldQty + quantity);
            db.update("order_items", v, "id=?", new String[]{String.valueOf(itemId)});
        } else {
            // Nếu chưa có thì thêm mới
            ContentValues v = new ContentValues();
            v.put("order_id", orderId);
            v.put("menu_dish_id", dish.getId());
            v.put("title", dish.getTitle());
            v.put("unit_price", dish.getPrice());
            v.put("qty", quantity);
            v.put(OI_COL_IMAGE, dish.getImageUri());
            db.insert("order_items", null, v);
        }
        c.close();
    }

    // Lấy tất cả đơn hàng của 1 user
    public List<Order> getOrdersByUserId(long userId) {
        List<Order> list = new ArrayList<>();
        // Chỉ lấy các đơn hàng KHÔNG phải CART (giỏ hàng)
        String sql = "SELECT * FROM " + TABLE_ORDERS + " WHERE customer=? AND status<>? ORDER BY " + O_COL_ID + " DESC";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, new String[]{String.valueOf(userId), "CART"})) {
            if (c != null && c.moveToFirst()) {
                do {
                    Order o = new Order();
                    o.setId(c.getLong(c.getColumnIndexOrThrow(O_COL_ID)));
                    o.setOrderId(c.getInt(c.getColumnIndexOrThrow(O_COL_ORDER_CODE)));
                    o.setDate(c.getString(c.getColumnIndexOrThrow(O_COL_DATE)));
                    o.setCustomerName(c.getString(c.getColumnIndexOrThrow(O_COL_CUSTOMER)));
                    o.setTable(c.getString(c.getColumnIndexOrThrow(O_COL_TABLE)));
                    o.setStatus(c.getString(c.getColumnIndexOrThrow(O_COL_STATUS)));
                    list.add(o);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "getOrdersByUserId error", e);
        }
        return list;
    }

    // Lấy tất cả đơn đã thanh toán của 1 user
    public List<Order> getPaidOrdersByUserId(long userId) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_ORDERS + " WHERE customer=? AND status=? ORDER BY " + O_COL_ID + " DESC";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, new String[]{String.valueOf(userId), "PAID"})) {
            if (c != null && c.moveToFirst()) {
                do {
                    Order o = new Order();
                    o.setId(c.getLong(c.getColumnIndexOrThrow(O_COL_ID)));
                    o.setOrderId(c.getInt(c.getColumnIndexOrThrow(O_COL_ORDER_CODE)));
                    o.setDate(c.getString(c.getColumnIndexOrThrow(O_COL_DATE)));
                    o.setCustomerName(c.getString(c.getColumnIndexOrThrow(O_COL_CUSTOMER)));
                    o.setTable(c.getString(c.getColumnIndexOrThrow(O_COL_TABLE)));
                    o.setStatus(c.getString(c.getColumnIndexOrThrow(O_COL_STATUS)));
                    list.add(o);
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "getPaidOrdersByUserId error", e);
        }
        return list;
    }

    /**
     * Update total amount for an order
     */
    public int updateOrderTotalAmount(long orderId, long totalAmount) {
        int rows = 0;
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues cv = new ContentValues();
            cv.put(O_COL_TOTAL_AMOUNT, totalAmount);
            rows = db.update(TABLE_ORDERS, cv, O_COL_ID + " = ?", new String[]{String.valueOf(orderId)});
        } catch (Exception e) {
            Log.e(TAG, "updateOrderTotalAmount error", e);
        }
        return rows;
    }

    /**
     * Debug: Log all paid orders for troubleshooting
     */
    public void logPaidOrdersDebug() {
        String sql = "SELECT id, status, paid_date, total_amount, date FROM " + TABLE_ORDERS + " WHERE status = 'PAID' ORDER BY id DESC";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, null)) {
            if (c != null && c.moveToFirst()) {
                do {
                    long id = c.getLong(0);
                    String status = c.getString(1);
                    String paidDate = c.getString(2);
                    int total = c.getInt(3);
                    String date = c.getString(4);
                    Log.d(TAG, "PAID ORDER: id=" + id + ", status=" + status + ", paid_date=" + paidDate + ", total=" + total + ", date=" + date);
                } while (c.moveToNext());
            } else {
                Log.d(TAG, "No paid orders found");
            }
        } catch (Exception e) {
            Log.e(TAG, "logPaidOrdersDebug error", e);
        }
    }

    /**
     * Tính tổng tiền của order theo orderId
     */
    public long getOrderTotalByOrderId(long orderId) {
        long total = 0;
        String sql = "SELECT SUM(" + OI_COL_UNIT_PRICE + " * " + OI_COL_QTY + ") FROM " + TABLE_ORDER_ITEMS + " WHERE " + OI_COL_ORDER_ID + " = ?";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor c = db.rawQuery(sql, new String[]{String.valueOf(orderId)})) {
            if (c != null && c.moveToFirst()) {
                total = c.isNull(0) ? 0 : c.getLong(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "getOrderTotalByOrderId error", e);
        }
        return total;
    }
}
