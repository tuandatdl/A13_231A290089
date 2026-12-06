package vn.edu.vhu.ltdd.a13crud;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements SinhVienAdapter.OnSuKien {

    private static final String TAG = "A13_231A290089";

    private SinhVienDao dao;
    private final List<SinhVien> danhSach = new ArrayList<>();
    private SinhVienAdapter adapter;

    private RecyclerView rv;
    private TextView tvTrong, tvThongKe;
    private String tuKhoa = "";
    private int kieuSapXep = SinhVienDao.SX_HO_TEN;
    private static final String KEY_TU_KHOA = "tu_khoa";
    private static final String KEY_SAP_XEP = "kieu_sap_xep";

    private final ActivityResultLauncher<Intent> moForm =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), kq -> {
                if (kq.getResultCode() == RESULT_OK) {
                    napLai();
                    Snackbar.make(rv, R.string.da_luu, Snackbar.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        setSupportActionBar(findViewById(R.id.toolbar));

        dao = new SinhVienDao(this);
        rv = findViewById(R.id.rvSinhVien);
        tvTrong = findViewById(R.id.tvTrong);
        tvThongKe = findViewById(R.id.tvThongKe);
        FloatingActionButton fab = findViewById(R.id.fabThem);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SinhVienAdapter(danhSach, this);
        rv.setAdapter(adapter);

        fab.setOnClickListener(v -> moForm.launch(FormActivity.intentThemMoi(this)));

        if (savedInstanceState != null) {
            tuKhoa = savedInstanceState.getString(KEY_TU_KHOA, "");
            kieuSapXep = savedInstanceState.getInt(KEY_SAP_XEP, SinhVienDao.SX_HO_TEN);
        }

        napLai();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_TU_KHOA, tuKhoa);
        outState.putInt(KEY_SAP_XEP, kieuSapXep);
    }

    // --- MENU & TÌM KIẾM ---
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        MenuItem mTim = menu.findItem(R.id.action_tim);
        SearchView sv = (SearchView) mTim.getActionView();
        if (sv != null) {
            sv.setQueryHint(getString(R.string.goi_y_tim));
            sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    return false;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    tuKhoa = newText;
                    napLai();
                    return true;
                }
            });
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_sx_ten) {
            kieuSapXep = SinhVienDao.SX_HO_TEN;
            napLai();
            return true;
        } else if (id == R.id.action_sx_diem) {
            kieuSapXep = SinhVienDao.SX_DIEM_GIAM;
            napLai();
            return true;
        } else if (id == R.id.action_sx_ma) {
            kieuSapXep = SinhVienDao.SX_MA_SV;
            napLai();
            return true;
        } else if (id == R.id.action_xuat_csv) {
            xuatDanhSachCsv();
            return true;
        } else if (id == R.id.action_xoa_het) {
            hoiXoaHet();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // --- SỰ KIỆN TỪ ADAPTER ---
    @Override
    public void onBam(SinhVien sv) {
        moForm.launch(FormActivity.intentSua(this, sv));
    }

    @Override
    public void onBamGiu(SinhVien sv) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.hoi_xoa_tieu_de)
                .setMessage(getString(R.string.hoi_xoa_noi_dung, sv.getHoTen()))
                .setNegativeButton(R.string.huy, null)
                .setPositiveButton(R.string.xoa, (d, w) -> xoaCoHoanTac(sv))
                .show();
    }

    private void xoaCoHoanTac(SinhVien sv) {
        int soDong = dao.xoa(sv.getId());
        Log.d(TAG, "xoa id=" + sv.getId() + " -> " + soDong + " dòng");
        napLai();

        Snackbar.make(rv, getString(R.string.da_xoa, sv.getHoTen()), Snackbar.LENGTH_LONG)
                .setAction(R.string.hoan_tac, v -> {
                    SinhVien lai = new SinhVien(sv.getMaSv(), sv.getHoTen(),
                            sv.getLop(), sv.getDiem(), sv.getEmail());
                    dao.themMoi(lai);
                    napLai();
                })
                .show();
    }

    private void hoiXoaHet() {
        if (danhSach.isEmpty()) {
            Snackbar.make(rv, R.string.khong_co_gi_de_xoa, Snackbar.LENGTH_SHORT).show();
            return;
        }
        final int soLuong = danhSach.size();
        new AlertDialog.Builder(this)
                .setTitle(R.string.hoi_xoa_het_tieu_de)
                .setMessage(getString(R.string.hoi_xoa_het_noi_dung, soLuong))
                .setNegativeButton(R.string.huy, null)
                .setPositiveButton(R.string.xoa_het_nut, (d, w) -> {
                    List<Long> ids = new ArrayList<>();
                    for (SinhVien sv : danhSach) {
                        ids.add(sv.getId());
                    }
                    int n = dao.xoaNhieu(ids);
                    napLai();
                    Snackbar.make(rv, getString(R.string.da_xoa_n, n), Snackbar.LENGTH_SHORT).show();
                })
                .show();
    }

    // --- BÀI NÂNG CAO: XUẤT DANH SÁCH RA TỆP CSV (CÓ BOM \uFEFF) ---
    private void xuatDanhSachCsv() {
        if (danhSach.isEmpty()) {
            Snackbar.make(rv, R.string.khong_co_gi_de_xoa, Snackbar.LENGTH_SHORT).show();
            return;
        }
        File file = new File(getExternalFilesDir(null), "danh_sach_sv_231A290089.csv");
        try (OutputStreamWriter writer = new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8)) {
            // Ghi ký tự BOM \uFEFF ở đầu tệp để Microsoft Excel mở không bị lỗi font tiếng Việt
            writer.write('\uFEFF');
            writer.write("ID,MaSV,HoTen,Lop,Diem,Email\n");
            for (SinhVien sv : danhSach) {
                writer.write(String.format(Locale.US, "%d,\"%s\",\"%s\",\"%s\",%.1f,\"%s\"\n",
                        sv.getId(),
                        sv.getMaSv().replace("\"", "\"\""),
                        sv.getHoTen().replace("\"", "\"\""),
                        (sv.getLop() != null ? sv.getLop() : "").replace("\"", "\"\""),
                        sv.getDiem(),
                        (sv.getEmail() != null ? sv.getEmail() : "").replace("\"", "\"\"")));
            }
            Snackbar.make(rv, "Đã xuất CSV: " + file.getName(), Snackbar.LENGTH_LONG).show();
            Log.d(TAG, "Đường dẫn file CSV: " + file.getAbsolutePath());
        } catch (Exception e) {
            Log.e(TAG, "Lỗi xuất CSV", e);
            Snackbar.make(rv, "Lỗi xuất file CSV: " + e.getMessage(), Snackbar.LENGTH_LONG).show();
        }
    }

    private void napLai() {
        List<SinhVien> moi = dao.danhSach(tuKhoa, kieuSapXep);
        danhSach.clear();
        danhSach.addAll(moi);
        adapter.notifyDataSetChanged();

        boolean trong = danhSach.isEmpty();
        tvTrong.setVisibility(trong ? View.VISIBLE : View.GONE);
        rv.setVisibility(trong ? View.GONE : View.VISIBLE);
        tvTrong.setText(tuKhoa.isEmpty() ? R.string.chua_co_du_lieu : R.string.khong_tim_thay);

        tvThongKe.setText(String.format(Locale.US, "%s: %d  •  %s: %.2f",
                getString(R.string.tong_so), dao.dem(),
                getString(R.string.diem_tb), dao.diemTrungBinh()));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dao.dong();
    }
}
