package vn.edu.vhu.ltdd.a13crud;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;
import java.util.ArrayList;
import java.util.List;

public class SinhVienDao {

    public static final int SX_HO_TEN = 0;
    public static final int SX_DIEM_GIAM = 1;
    public static final int SX_MA_SV = 2;

    private final DbHelper helper;

    public SinhVienDao(Context context) {
        this.helper = new DbHelper(context.getApplicationContext());
    }

    // --- CREATE ---
    public long themMoi(SinhVien sv) {
        SQLiteDatabase db = helper.getWritableDatabase();
        long id = db.insert(DbHelper.TABLE, null, toContentValues(sv));
        if (id != -1) {
            sv.setId(id);
        }
        return id;
    }

    // --- READ (Tìm kiếm + Sắp xếp) ---
    public List<SinhVien> danhSach(String tuKhoa, int kieuSapXep) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String dieuKien = null;
        String[] thamSo = null;

        if (!TextUtils.isEmpty(tuKhoa)) {
            dieuKien = DbHelper.COL_HO_TEN + " LIKE ? OR "
                    + DbHelper.COL_MA_SV + " LIKE ? OR "
                    + DbHelper.COL_LOP + " LIKE ?";
            String mau = "%" + tuKhoa.trim() + "%";
            thamSo = new String[]{mau, mau, mau};
        }

        Cursor c = db.query(DbHelper.TABLE, null, dieuKien, thamSo,
                null, null, cotSapXep(kieuSapXep));
        try {
            return docTatCa(c);
        } finally {
            c.close();
        }
    }

    public SinhVien layTheoId(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query(DbHelper.TABLE, null,
                DbHelper.COL_ID + " = ?", new String[]{String.valueOf(id)},
                null, null, null);
        try {
            List<SinhVien> ds = docTatCa(c);
            return ds.isEmpty() ? null : ds.get(0);
        } finally {
            c.close();
        }
    }

    /** Kiểm tra trùng mã SV ở các dòng KHÁC với dòng đang sửa (id <> ?). */
    public boolean trungMaSv(String maSv, long idDangSua) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query(DbHelper.TABLE, new String[]{DbHelper.COL_ID},
                DbHelper.COL_MA_SV + " = ? AND " + DbHelper.COL_ID + " <> ?",
                new String[]{maSv, String.valueOf(idDangSua)},
                null, null, null);
        try {
            return c.getCount() > 0;
        } finally {
            c.close();
        }
    }

    public int dem() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + DbHelper.TABLE, null);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    public double diemTrungBinh() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT AVG(" + DbHelper.COL_DIEM + ") FROM " + DbHelper.TABLE, null);
        try {
            return c.moveToFirst() ? c.getDouble(0) : 0;
        } finally {
            c.close();
        }
    }

    // --- UPDATE ---
    public int capNhat(SinhVien sv) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.update(DbHelper.TABLE, toContentValues(sv),
                DbHelper.COL_ID + " = ?", new String[]{String.valueOf(sv.getId())});
    }

    // --- DELETE ---
    public int xoa(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(DbHelper.TABLE,
                DbHelper.COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    /** Xóa nhiều dòng trong MỘT giao dịch (Transaction) duy nhất. */
    public int xoaNhieu(List<Long> dsId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int tong = 0;
        db.beginTransaction();
        try {
            for (Long id : dsId) {
                tong += db.delete(DbHelper.TABLE,
                        DbHelper.COL_ID + " = ?", new String[]{String.valueOf(id)});
            }
            db.setTransactionSuccessful(); // Bắt buộc gọi để xác nhận lưu thay đổi
        } finally {
            db.endTransaction(); // Luôn đặt trong finally
        }
        return tong;
    }

    public void dong() {
        helper.close();
    }

    private ContentValues toContentValues(SinhVien sv) {
        ContentValues v = new ContentValues();
        v.put(DbHelper.COL_MA_SV, sv.getMaSv());
        v.put(DbHelper.COL_HO_TEN, sv.getHoTen());
        v.put(DbHelper.COL_LOP, sv.getLop());
        v.put(DbHelper.COL_DIEM, sv.getDiem());
        v.put(DbHelper.COL_EMAIL, sv.getEmail());
        return v;
    }

    /** Danh sách trắng (Whitelist) cho mệnh đề ORDER BY. */
    private String cotSapXep(int kieu) {
        switch (kieu) {
            case SX_DIEM_GIAM:
                return DbHelper.COL_DIEM + " DESC";
            case SX_MA_SV:
                return DbHelper.COL_MA_SV + " ASC";
            case SX_HO_TEN:
            default:
                return DbHelper.COL_HO_TEN + " COLLATE NOCASE ASC";
        }
    }

    private List<SinhVien> docTatCa(Cursor c) {
        List<SinhVien> ds = new ArrayList<>();
        int iId = c.getColumnIndexOrThrow(DbHelper.COL_ID);
        int iMa = c.getColumnIndexOrThrow(DbHelper.COL_MA_SV);
        int iTen = c.getColumnIndexOrThrow(DbHelper.COL_HO_TEN);
        int iLop = c.getColumnIndexOrThrow(DbHelper.COL_LOP);
        int iDiem = c.getColumnIndexOrThrow(DbHelper.COL_DIEM);
        int iMail = c.getColumnIndexOrThrow(DbHelper.COL_EMAIL);

        while (c.moveToNext()) {
            ds.add(new SinhVien(
                    c.getLong(iId),
                    c.getString(iMa),
                    c.getString(iTen),
                    c.getString(iLop),
                    c.getDouble(iDiem),
                    c.isNull(iMail) ? null : c.getString(iMail)
            ));
        }
        return ds;
    }
}
