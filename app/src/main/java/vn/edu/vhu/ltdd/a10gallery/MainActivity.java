package vn.edu.vhu.ltdd.a10gallery;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.graphics.Insets;
import androidx.core.util.Pair;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

/**
 * Lab A10 — Album ảnh: lưới ảnh RecyclerView + GridLayoutManager, đổi số cột lúc chạy,
 * mở ảnh lớn bằng ViewPager2.
 *
 * Bài nâng cao đã làm:
 * - NC1: màn hình GridViewActivity (GridView + BaseAdapter) để so sánh.
 * - NC2: nút "Bố cục" đổi giữa GridLayoutManager và StaggeredGridLayoutManager.
 * - NC3: hiệu ứng ảnh bay từ lưới sang màn hình lớn (shared element transition).
 * - NC4: giữ lâu một ảnh để xóa bằng notifyItemRemoved, Snackbar cho Hoàn tác.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "A10_231A290086";

    public static final String EXTRA_VI_TRI = "extra_vi_tri";
    public static final String EXTRA_ANH = "extra_anh";
    public static final String EXTRA_CHU_THICH = "extra_chu_thich";
    /** Tiền tố tên chuyển cảnh dùng chung cho ô lưới và trang của ViewPager2 (NC3). */
    public static final String TEN_CHUYEN_CANH = "anh_chuyen_canh_";

    private static final String KEY_SO_COT = "so_cot";
    private static final String KEY_SO_LE = "so_le";
    private static final String KEY_ANH = "danh_sach_anh";
    private static final String KEY_CHU_THICH = "danh_sach_chu_thich";

    public static final int SO_COT_MAC_DINH = 3;
    private static final int SO_COT_MIN = 2;
    private static final int SO_COT_MAX = 4;

    private final List<Integer> danhSachAnh = new ArrayList<>();
    private final List<String> chuThich = new ArrayList<>();

    private AnhAdapter adapter;
    private RecyclerView rvAnh;
    private TextView tvTrong;
    private Button btnSoLe;
    private int soCot = SO_COT_MAC_DINH;
    private boolean soLe = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Giữ nguyên padding 12dp của layout khi cộng thêm khoảng cách an toàn (system bars).
        View root = findViewById(R.id.main);
        final int padGoc = Math.round(12 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left + padGoc, bars.top + padGoc, bars.right + padGoc, bars.bottom + padGoc);
            return insets;
        });

        rvAnh = findViewById(R.id.rvAnh);
        tvTrong = findViewById(R.id.tvTrong);
        btnSoLe = findViewById(R.id.btnSoLe);

        boolean daKhoiPhuc = false;
        if (savedInstanceState != null) {
            soCot = savedInstanceState.getInt(KEY_SO_COT, SO_COT_MAC_DINH);
            soLe = savedInstanceState.getBoolean(KEY_SO_LE, false);
            ArrayList<Integer> anhDaLuu = savedInstanceState.getIntegerArrayList(KEY_ANH);
            ArrayList<String> chuThichDaLuu = savedInstanceState.getStringArrayList(KEY_CHU_THICH);
            if (anhDaLuu != null && chuThichDaLuu != null
                    && anhDaLuu.size() == chuThichDaLuu.size()) {
                danhSachAnh.addAll(anhDaLuu);
                chuThich.addAll(chuThichDaLuu);
                daKhoiPhuc = true;
            }
        }
        if (!daKhoiPhuc) {
            danhSachAnh.addAll(AlbumAnh.anhMacDinh());
            chuThich.addAll(AlbumAnh.chuThichMacDinh(this));
        }
        soCot = Math.max(SO_COT_MIN, Math.min(SO_COT_MAX, soCot));

        // LayoutManager quyết định CÁCH SẮP XẾP các ô.
        rvAnh.setLayoutManager(taoLayoutManager());
        // Kích thước mỗi ô không đổi theo dữ liệu → bật tối ưu này cho cuộn mượt hơn.
        rvAnh.setHasFixedSize(true);

        adapter = new AnhAdapter(danhSachAnh, chuThich, new AnhAdapter.OnAnhClickListener() {
            @Override
            public void onAnhClick(int viTri, View imgAnh) {
                moAnhLon(viTri, imgAnh);
            }

            @Override
            public void onAnhLongClick(int viTri) {
                xacNhanXoaAnh(viTri);
            }
        });
        adapter.setSoLe(soLe);
        rvAnh.setAdapter(adapter);
        capNhatNhanBoCuc();

        findViewById(R.id.btnDoiCot).setOnClickListener(v -> doiSoCot());
        btnSoLe.setOnClickListener(v -> doiBoCuc());
        findViewById(R.id.btnGridView).setOnClickListener(v -> moManHinhGridView());

        capNhatTrangThaiTrong();
    }

    private RecyclerView.LayoutManager taoLayoutManager() {
        if (soLe) {
            return new StaggeredGridLayoutManager(soCot, StaggeredGridLayoutManager.VERTICAL);
        }
        return new GridLayoutManager(this, soCot);
    }

    private void capNhatNhanBoCuc() {
        btnSoLe.setText(soLe ? R.string.che_do_so_le : R.string.che_do_luoi_deu);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SO_COT, soCot);
        outState.putBoolean(KEY_SO_LE, soLe);
        outState.putIntegerArrayList(KEY_ANH, new ArrayList<>(danhSachAnh));
        outState.putStringArrayList(KEY_CHU_THICH, new ArrayList<>(chuThich));
    }

    /** Đổi qua lại giữa 2, 3 và 4 cột để thấy LayoutManager làm việc gì. */
    private void doiSoCot() {
        soCot = (soCot >= SO_COT_MAX) ? SO_COT_MIN : soCot + 1;
        RecyclerView.LayoutManager lm = rvAnh.getLayoutManager();
        if (lm instanceof GridLayoutManager) {
            ((GridLayoutManager) lm).setSpanCount(soCot);
        } else if (lm instanceof StaggeredGridLayoutManager) {
            ((StaggeredGridLayoutManager) lm).setSpanCount(soCot);
        }
        // Số cột đổi → mọi ô phải được vẽ lại; adapter không đổi dòng code nào.
        adapter.notifyDataSetChanged();
        Toast.makeText(this, getString(R.string.so_cot, soCot), Toast.LENGTH_SHORT).show();
    }

    /** NC2: đổi giữa lưới đều (GridLayoutManager) và lưới so le (StaggeredGridLayoutManager). */
    private void doiBoCuc() {
        soLe = !soLe;
        adapter.setSoLe(soLe);
        rvAnh.setLayoutManager(taoLayoutManager());
        adapter.notifyDataSetChanged();
        capNhatNhanBoCuc();
        Toast.makeText(this, soLe ? R.string.da_chuyen_so_le : R.string.da_chuyen_luoi_deu,
                Toast.LENGTH_SHORT).show();
    }

    private void moAnhLon(int viTri, View imgAnh) {
        if (viTri < 0 || viTri >= danhSachAnh.size() || viTri >= chuThich.size()) {
            return;
        }
        Log.d(TAG, "Mở ảnh lớn tại vị trí " + viTri + ": " + chuThich.get(viTri));
        Intent i = new Intent(this, ViewerActivity.class);
        // Truyền đúng danh sách ảnh hiện tại (sau khi có thể đã xóa vài ảnh) sang màn hình xem lớn.
        i.putIntegerArrayListExtra(EXTRA_ANH, new ArrayList<>(danhSachAnh));
        i.putStringArrayListExtra(EXTRA_CHU_THICH, new ArrayList<>(chuThich));
        i.putExtra(EXTRA_VI_TRI, viTri);
        // NC3: hiệu ứng ảnh bay từ ô lưới sang màn hình lớn.
        Pair<View, String> pair = Pair.create(imgAnh, TEN_CHUYEN_CANH + viTri);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeSceneTransitionAnimation(this, pair);
        startActivity(i, options.toBundle());
    }

    /** NC4: hỏi xác nhận trước khi xóa ảnh (thao tác xóa khỏi album đang xem). */
    private void xacNhanXoaAnh(int viTri) {
        if (viTri < 0 || viTri >= danhSachAnh.size() || viTri >= chuThich.size()) {
            return;
        }
        final int anhChon = danhSachAnh.get(viTri);
        final String tenChon = chuThich.get(viTri);
        new AlertDialog.Builder(this)
                .setTitle(R.string.xoa_anh_title)
                .setMessage(getString(R.string.xoa_anh_hoi, tenChon))
                .setPositiveButton(R.string.xoa, (d, w) -> xoaAnh(anhChon, tenChon))
                .setNegativeButton(R.string.huy, null)
                .show();
    }

    /**
     * NC4: xóa đúng ảnh theo chú thích + id tài nguyên (tránh vị trí bị lệch nếu dữ liệu
     * thay đổi trong lúc hộp thoại đang mở), dùng notifyItemRemoved để có hiệu ứng trượt.
     */
    private void xoaAnh(int anhCanXoa, String chuThichCanXoa) {
        int viTri = chuThich.indexOf(chuThichCanXoa);
        if (viTri < 0 || danhSachAnh.get(viTri) != anhCanXoa) {
            return;
        }
        int anhDaXoa = danhSachAnh.remove(viTri);
        String chuThichDaXoa = chuThich.remove(viTri);
        adapter.notifyItemRemoved(viTri);
        capNhatTrangThaiTrong();
        Log.d(TAG, "Đã xóa " + chuThichDaXoa + " tại vị trí " + viTri);

        Snackbar.make(findViewById(R.id.main), getString(R.string.da_xoa_anh, chuThichDaXoa),
                        Snackbar.LENGTH_LONG)
                .setAction(R.string.hoan_tac, v -> {
                    int viTriKhoiPhuc = Math.min(viTri, danhSachAnh.size());
                    danhSachAnh.add(viTriKhoiPhuc, anhDaXoa);
                    chuThich.add(viTriKhoiPhuc, chuThichDaXoa);
                    adapter.notifyItemInserted(viTriKhoiPhuc);
                    capNhatTrangThaiTrong();
                    rvAnh.smoothScrollToPosition(viTriKhoiPhuc);
                })
                .show();
    }

    private void capNhatTrangThaiTrong() {
        boolean trong = danhSachAnh.isEmpty();
        rvAnh.setVisibility(trong ? View.GONE : View.VISIBLE);
        tvTrong.setVisibility(trong ? View.VISIBLE : View.GONE);
    }

    /** NC1: mở màn hình làm lại bằng GridView + BaseAdapter để so sánh. */
    private void moManHinhGridView() {
        Intent i = new Intent(this, GridViewActivity.class);
        i.putIntegerArrayListExtra(EXTRA_ANH, new ArrayList<>(danhSachAnh));
        i.putStringArrayListExtra(EXTRA_CHU_THICH, new ArrayList<>(chuThich));
        startActivity(i);
    }
}
