package com.example.appquanlysach;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DbHelper extends SQLiteOpenHelper {
    public DbHelper(Context context) {
        super(context, "LibManager.db", null, 8);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE ThuThu(maTT TEXT PRIMARY KEY, hoTen TEXT, matKhau TEXT, cauHoi TEXT, traLoi TEXT)");
        db.execSQL("CREATE TABLE Sach(maSach INTEGER PRIMARY KEY AUTOINCREMENT, tenSach TEXT, giaThue INTEGER, soLuongTong INTEGER DEFAULT 0, maTT TEXT REFERENCES ThuThu(maTT))");
        db.execSQL("CREATE TABLE ThanhVien(id INTEGER PRIMARY KEY AUTOINCREMENT, tenTV TEXT, maSV TEXT, soDT TEXT, maTT TEXT REFERENCES ThuThu(maTT))");
        db.execSQL("CREATE TABLE PhieuMuon(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "maTV INTEGER NOT NULL, " +
                "maSach INTEGER NOT NULL, " +
                "ngayMuon TEXT, " +
                "traSach INTEGER, " +
                "tienThue TEXT, " +
                "maTT TEXT REFERENCES ThuThu(maTT), " +
                "FOREIGN KEY (maTV) REFERENCES ThanhVien(id) ON DELETE RESTRICT, " +
                "FOREIGN KEY (maSach) REFERENCES Sach(maSach) ON DELETE RESTRICT" +
                ")");
        db.execSQL("INSERT INTO ThuThu VALUES('admin', 'Nguyen Van A', '123456', 'Tên con vật đầu tiên bạn nuôi?', '123456')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS PhieuMuon");
        db.execSQL("DROP TABLE IF EXISTS Sach");
        db.execSQL("DROP TABLE IF EXISTS ThanhVien");
        db.execSQL("DROP TABLE IF EXISTS ThuThu");
        onCreate(db);
    }

    // --- AUTHENTICATION ---
    public boolean insertThuThu(String ma, String ten, String pass, String cauHoi, String traLoi) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("maTT", ma.trim()); v.put("hoTen", ten.trim()); v.put("matKhau", pass);
        v.put("cauHoi", cauHoi.trim()); v.put("traLoi", traLoi.toLowerCase().trim());
        try { return db.insert("ThuThu", null, v) != -1; } catch (Exception e) { return false; }
    }

    public boolean checkLogin(String maTT, String matKhau) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT maTT FROM ThuThu WHERE maTT = ? AND matKhau = ? LIMIT 1", new String[]{maTT.trim(), matKhau});
        boolean ok = c.moveToFirst(); c.close(); return ok;
    }

    public String[] getThuThuCauHoiVaTraLoi(String ma) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT cauHoi, traLoi FROM ThuThu WHERE maTT = ? LIMIT 1", new String[]{ma.trim()});
        String[] res = null;
        if (c.moveToFirst()) res = new String[]{safe(c.getString(0)), safe(c.getString(1))};
        c.close(); return res;
    }

    public boolean updateMatKhauThuThu(String ma, String matKhauMoi) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues(); v.put("matKhau", matKhauMoi);
        return db.update("ThuThu", v, "maTT = ?", new String[]{ma.trim()}) > 0;
    }

    // --- SACH ---
    public ArrayList<SachItem> getAllSachItems(String maTT) {
        ArrayList<SachItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT s.maSach, s.tenSach, s.giaThue, s.soLuongTong, (s.soLuongTong - IFNULL(SUM(CASE WHEN pm.traSach = 0 THEN 1 ELSE 0 END), 0)) " +
                "FROM Sach s LEFT JOIN PhieuMuon pm ON s.maSach = pm.maSach WHERE s.maTT = ? GROUP BY s.maSach ORDER BY s.maSach DESC", new String[]{maTT});
        while (c.moveToNext()) list.add(new SachItem(c.getInt(0), safe(c.getString(1)), safe(c.getString(2)), c.getInt(3), c.getInt(4), false));
        c.close(); return list;
    }

    public SachItem getSachById(int maSach) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT s.maSach, s.tenSach, s.giaThue, s.soLuongTong, (s.soLuongTong - IFNULL(SUM(CASE WHEN pm.traSach = 0 THEN 1 ELSE 0 END), 0)) " +
                "FROM Sach s LEFT JOIN PhieuMuon pm ON s.maSach = pm.maSach WHERE s.maSach = ? GROUP BY s.maSach", new String[]{String.valueOf(maSach)});
        SachItem item = null;
        if (c.moveToFirst()) item = new SachItem(c.getInt(0), safe(c.getString(1)), safe(c.getString(2)), c.getInt(3), c.getInt(4), false);
        c.close(); return item;
    }

    public boolean insertSach(String ten, String gia, int tong, String maTT) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("tenSach", ten); v.put("giaThue", gia); v.put("soLuongTong", tong); v.put("maTT", maTT);
        return db.insert("Sach", null, v) != -1;
    }

    public boolean updateSach(String tenCu, String tenMoi, String giaMoi, int tong, String maTT) {
        ContentValues v = new ContentValues(); v.put("tenSach", tenMoi); v.put("giaThue", giaMoi); v.put("soLuongTong", tong);
        return getWritableDatabase().update("Sach", v, "tenSach = ? AND maTT = ?", new String[]{tenCu, maTT}) > 0;
    }

    public boolean xoaSachTheoTen(String ten, String maTT) {
        return getWritableDatabase().delete("Sach", "tenSach = ? AND maTT = ?", new String[]{ten, maTT}) > 0;
    }

    // --- THANH VIEN ---
    public ArrayList<ThanhVienItem> getAllThanhVien(String maTT) {
        ArrayList<ThanhVienItem> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT id, tenTV, maSV, soDT FROM ThanhVien WHERE maTT = ? ORDER BY id DESC", new String[]{maTT});
        while (c.moveToNext()) list.add(new ThanhVienItem(c.getInt(0), safe(c.getString(1)), safe(c.getString(2)), safe(c.getString(3)), false));
        c.close(); return list;
    }

    public ThanhVienItem getThanhVienById(int id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT id, tenTV, maSV, soDT FROM ThanhVien WHERE id = ?", new String[]{String.valueOf(id)});
        ThanhVienItem item = null; if (c.moveToFirst()) item = new ThanhVienItem(c.getInt(0), safe(c.getString(1)), safe(c.getString(2)), safe(c.getString(3)), false);
        c.close(); return item;
    }

    public int getThanhVienIdByMaSV(String maSV, String maTT) {
        Cursor c = getReadableDatabase().rawQuery("SELECT id FROM ThanhVien WHERE maSV = ? AND maTT = ? LIMIT 1", new String[]{maSV, maTT});
        int id = -1; if (c.moveToFirst()) id = c.getInt(0);
        c.close(); return id;
    }

    public boolean insertThanhVien(String ten, String maSV, String soDT, String maTT) {
        SQLiteDatabase db = this.getWritableDatabase();
        int idCu = getThanhVienIdByMaSV(maSV, maTT);
        ContentValues v = new ContentValues(); v.put("tenTV", ten); v.put("maSV", maSV); v.put("soDT", soDT); v.put("maTT", maTT);
        if (idCu != -1) return db.update("ThanhVien", v, "id = ?", new String[]{String.valueOf(idCu)}) > 0;
        else return db.insert("ThanhVien", null, v) != -1;
    }

    public boolean updateThanhVien(int id, String ten, String maSV, String soDT, String maTT) {
        ContentValues v = new ContentValues(); v.put("tenTV", ten); v.put("maSV", maSV); v.put("soDT", soDT);
        return getWritableDatabase().update("ThanhVien", v, "id = ? AND maTT = ?", new String[]{String.valueOf(id), maTT}) > 0;
    }

    public boolean deleteThanhVien(int id, String maTT) {
        return getWritableDatabase().delete("ThanhVien", "id = ? AND maTT = ?", new String[]{String.valueOf(id), maTT}) > 0;
    }

    // --- PHIEU MUON ---
    public ArrayList<PhieuMuonItem> getAllPhieuMuon(int filter, String maTT) {
        ArrayList<PhieuMuonItem> list = new ArrayList<>();
        String sql = "SELECT pm.id, pm.maTV, pm.maSach, tv.tenTV, tv.maSV, s.tenSach, pm.ngayMuon, pm.traSach, pm.tienThue " +
                     "FROM PhieuMuon pm INNER JOIN ThanhVien tv ON pm.maTV = tv.id LEFT JOIN Sach s ON pm.maSach = s.maSach " +
                     "WHERE pm.maTT = ? ";
        if (filter == 0 || filter == 1) sql += " AND pm.traSach = " + filter;
        Cursor c = getReadableDatabase().rawQuery(sql + " ORDER BY pm.id DESC", new String[]{maTT});
        while (c.moveToNext()) list.add(new PhieuMuonItem(cursorInt(c, 0), cursorInt(c, 1), cursorInt(c, 2), safe(c.getString(3)), safe(c.getString(4)), safe(c.getString(5)), safe(c.getString(6)), cursorInt(c, 7), safe(c.getString(8)), false));
        c.close(); return list;
    }

    public PhieuMuonItem getPhieuMuonById(int id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT pm.id, pm.maTV, pm.maSach, tv.tenTV, tv.maSV, s.tenSach, pm.ngayMuon, pm.traSach, pm.tienThue " +
                "FROM PhieuMuon pm INNER JOIN ThanhVien tv ON pm.maTV = tv.id LEFT JOIN Sach s ON pm.maSach = s.maSach WHERE pm.id = ?", new String[]{String.valueOf(id)});
        PhieuMuonItem item = null;
        if (c.moveToFirst()) item = new PhieuMuonItem(cursorInt(c, 0), cursorInt(c, 1), cursorInt(c, 2), safe(c.getString(3)), safe(c.getString(4)), safe(c.getString(5)), safe(c.getString(6)), cursorInt(c, 7), safe(c.getString(8)), false);
        c.close(); return item;
    }

    public boolean insertPhieuMuon(int maTV, int maS, String ngay, int tra, String tien, String maTT) {
        ContentValues v = new ContentValues(); v.put("maTV", maTV); v.put("maSach", maS); v.put("ngayMuon", ngay); v.put("traSach", tra); v.put("tienThue", tien); v.put("maTT", maTT);
        return getWritableDatabase().insert("PhieuMuon", null, v) != -1;
    }

    public boolean updatePhieuMuon(int id, int maTV, int maS, String ngay, int tra, String tien, String maTT) {
        ContentValues v = new ContentValues(); v.put("maTV", maTV); v.put("maSach", maS); v.put("ngayMuon", ngay); v.put("traSach", tra); v.put("tienThue", tien);
        return getWritableDatabase().update("PhieuMuon", v, "id = ? AND maTT = ?", new String[]{String.valueOf(id), maTT}) > 0;
    }

    public boolean deletePhieuMuon(int id, String maTT) {
        return getWritableDatabase().delete("PhieuMuon", "id = ? AND maTT = ?", new String[]{String.valueOf(id), maTT}) > 0;
    }

    // --- LOGIC HO TRO ---
    public ArrayList<SachOption> getSachOptions(String maTT) {
        ArrayList<SachOption> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT maSach, tenSach, giaThue FROM Sach WHERE maTT = ? ORDER BY tenSach ASC", new String[]{maTT});
        while (c.moveToNext()) list.add(new SachOption(cursorInt(c, 0), safe(c.getString(1)), safe(c.getString(2))));
        c.close(); return list;
    }

    public SachOption getSachByTenExact(String ten, String maTT) {
        Cursor c = getReadableDatabase().rawQuery("SELECT maSach, tenSach, giaThue FROM Sach WHERE tenSach = ? AND maTT = ? LIMIT 1", new String[]{ten, maTT});
        SachOption s = null; if (c.moveToFirst()) s = new SachOption(cursorInt(c, 0), safe(c.getString(1)), safe(c.getString(2)));
        c.close(); return s;
    }

    public String getGiaThueByMaSach(int maSach) {
        String gia = "";
        Cursor c = getReadableDatabase().rawQuery("SELECT giaThue FROM Sach WHERE maSach = ?", new String[]{String.valueOf(maSach)});
        if (c.moveToFirst()) gia = safe(c.getString(0));
        c.close(); return gia;
    }

    public int getSoLuongDangMuonByMaTV(int maTV, String maTT) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM PhieuMuon WHERE maTV = ? AND traSach = 0 AND maTT = ?", new String[]{String.valueOf(maTV), maTT});
        int n = 0; if (c.moveToFirst()) n = c.getInt(0);
        c.close(); return n;
    }

    // KIỂM TRA XEM CÓ BẤT KỲ PHIẾU MƯỢN NÀO (KỂ CẢ ĐÃ TRẢ) LIÊN QUAN ĐẾN SÁCH KHÔNG
    public boolean canDeleteSach(int maSach, String maTT) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM PhieuMuon WHERE maSach = ? AND maTT = ?", new String[]{String.valueOf(maSach), maTT});
        int n = 0; if (c.moveToFirst()) n = c.getInt(0);
        c.close(); return n == 0;
    }

    // KIỂM TRA XEM CÓ BẤT KỲ PHIẾU MƯỢN NÀO (KỂ CẢ ĐÃ TRẢ) LIÊN QUAN ĐẾN THÀNH VIÊN KHÔNG
    public boolean canDeleteThanhVien(int maTV, String maTT) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM PhieuMuon WHERE maTV = ? AND maTT = ?", new String[]{String.valueOf(maTV), maTT});
        int n = 0; if (c.moveToFirst()) n = c.getInt(0);
        c.close(); return n == 0;
    }

    public int getSoLuongConLaiByMaSach(int maS, String maTT) {
        Cursor c = getReadableDatabase().rawQuery("SELECT s.soLuongTong - IFNULL(SUM(CASE WHEN pm.traSach = 0 THEN 1 ELSE 0 END), 0) FROM Sach s LEFT JOIN PhieuMuon pm ON s.maSach = pm.maSach WHERE s.maSach = ? AND s.maTT = ?", new String[]{String.valueOf(maS), maTT});
        int n = 0; if (c.moveToFirst()) n = c.getInt(0);
        c.close(); return Math.max(0, n);
    }

    public boolean coPhieuMuonQuaHan(int maTV, String maTT) {
        Cursor c = getReadableDatabase().rawQuery("SELECT ngayMuon FROM PhieuMuon WHERE maTV = ? AND traSach = 0 AND maTT = ?", new String[]{String.valueOf(maTV), maTT});
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        while (c.moveToNext()) {
            try {
                Date d = sdf.parse(c.getString(0));
                if (d != null) {
                    Calendar cal = Calendar.getInstance(); cal.setTime(d); cal.add(Calendar.MINUTE, 2);
                    if (new Date().after(cal.getTime())) { c.close(); return true; }
                }
            } catch (Exception e) {}
        }
        c.close(); return false;
    }

    // --- THONG KE ---
    public double getDoanhThu(String maTT) {
        double tong = 0;
        Cursor c = getReadableDatabase().rawQuery("SELECT SUM(CAST(REPLACE(REPLACE(REPLACE(tienThue, 'VNĐ', ''), ' ', ''), ',', '.') AS REAL)) FROM PhieuMuon WHERE traSach = 1 AND maTT = ?", new String[]{maTT});
        if (c.moveToFirst()) tong = c.getDouble(0);
        c.close(); return tong;
    }

    public int getSoSachDangMuon(String maTT) {
        int n = 0; Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM PhieuMuon WHERE traSach = 0 AND maTT = ?", new String[]{maTT});
        if (c.moveToFirst()) n = c.getInt(0); c.close(); return n;
    }

    public ArrayList<String> getTopSachMuon(String maTT) {
        ArrayList<String> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT s.tenSach, COUNT(pm.maSach) AS soLuot FROM PhieuMuon pm LEFT JOIN Sach s ON pm.maSach = s.maSach WHERE pm.maTT = ? GROUP BY pm.maSach ORDER BY soLuot DESC", new String[]{maTT});
        while (c.moveToNext()) list.add(safe(c.getString(0)) + " - " + c.getInt(1) + " lượt");
        c.close(); return list;
    }

    public ArrayList<String> getDanhSachSachCuaThanhVien(int maTV) {
        ArrayList<String> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT s.tenSach, pm.ngayMuon, pm.traSach FROM PhieuMuon pm LEFT JOIN Sach s ON pm.maSach = s.maSach WHERE pm.maTV = ?", new String[]{String.valueOf(maTV)});
        while (c.moveToNext()) list.add(safe(c.getString(0)) + " | " + safe(c.getString(1)) + " | " + (c.getInt(2) == 1 ? "Đã trả" : "Chưa trả"));
        c.close(); return list;
    }

    public ArrayList<String> getDanhSachNguoiDangMuonSach(int maSach) {
        ArrayList<String> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT tv.tenTV, tv.maSV, pm.ngayMuon FROM PhieuMuon pm LEFT JOIN ThanhVien tv ON pm.maTV = tv.id WHERE pm.maSach = ? AND pm.traSach = 0", new String[]{String.valueOf(maSach)});
        while (c.moveToNext()) list.add(safe(c.getString(0)) + " (" + safe(c.getString(1)) + ") - mượn: " + safe(c.getString(2)));
        c.close(); return list;
    }

    private static String safe(String s) { return s != null ? s.trim() : ""; }
    private static int cursorInt(Cursor c, int i) { return c.isNull(i) ? 0 : c.getInt(i); }
}
