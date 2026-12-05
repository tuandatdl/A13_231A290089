package vn.edu.vhu.ltdd.a13crud;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import androidx.annotation.Nullable;

public class DbHelper extends SQLiteOpenHelper {

    private static final String TAG = "A13_231A290089";

    public static final String DB_NAME = "quanlysv.db";
    public static final int DB_VERSION = 2; // A12 là 1 -> A13 tăng lên 2

    public static final String TABLE = "sinh_vien";
    public static final String COL_ID = "id";
    public static final String COL_MA_SV = "ma_sv";
    public static final String COL_HO_TEN = "ho_ten";
    public static final String COL_LOP = "lop";
    public static final String COL_DIEM = "diem";
    public static final String COL_EMAIL = "email"; // Cột MỚI của A13

    private static final String SQL_CREATE =
            "CREATE TABLE " + TABLE + " ("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_MA_SV + " TEXT NOT NULL UNIQUE, "
                    + COL_HO_TEN + " TEXT NOT NULL, "
                    + COL_LOP + " TEXT, "
                    + COL_DIEM + " REAL DEFAULT 0, "
                    + COL_EMAIL + " TEXT)";

    public DbHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    /** Chỉ chạy khi thiết bị CHƯA có tệp .db (cài app lần đầu). */
    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "onCreate: tạo bảng " + TABLE + " (bản " + DB_VERSION + ")");
        db.execSQL(SQL_CREATE);
        themDuLieuMau(db);
    }

    /** Chạy khi thiết bị ĐÃ có tệp .db bản cũ và DB_VERSION vừa tăng. */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "onUpgrade " + oldVersion + " -> " + newVersion);
        if (oldVersion < 2) {
            // Cột thêm vào bắt buộc cho phép NULL hoặc có DEFAULT để không lỗi dữ liệu cũ
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_EMAIL + " TEXT");
        }
    }

    /** Phòng trường hợp cài bản cũ đè lên bản mới. */
    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "onDowngrade " + oldVersion + " -> " + newVersion + ": tạo lại từ đầu");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private void themDuLieuMau(SQLiteDatabase db) {
        db.execSQL("INSERT INTO " + TABLE + " (" + COL_MA_SV + ", " + COL_HO_TEN
                + ", " + COL_LOP + ", " + COL_DIEM + ", " + COL_EMAIL + ") VALUES "
                + "('231A290089', 'Đỗ Lê Tuấn Đạt', 'CNTT K23', 8.8, '231a290089@vhu.edu.vn'), "
                + "('231A290090', 'Trần Thị B', 'CNTT K23', 7.2, 'b.tt@vhu.edu.vn'), "
                + "('231A290091', 'Lê Văn C', 'CNTT K23', 9.2, null)");
    }
}
