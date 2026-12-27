package vn.edu.vhu.ltdd.a10gallery;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import java.util.ArrayList;

/**
 * Màn hình xem ảnh lớn, vuốt ngang để chuyển ảnh.
 *
 * ViewPager2 là bản thay thế hiện đại cho widget Gallery (đã bỏ từ API 16)
 * và cho ViewPager đời đầu. Bên trong nó chính là một RecyclerView nằm ngang,
 * nên nó dùng luôn RecyclerView.Adapter.
 */
public class ViewerActivity extends AppCompatActivity {

    private static final String TAG = "A10_231A290086";
    private static final String KEY_VI_TRI = "vi_tri_hien_tai";

    private ViewPager2 pager;
    private TextView tvChiSo;
    private int viTriHienTai;

    private final ViewPager2.OnPageChangeCallback pageChangeCallback =
            new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageSelected(int position) {
                    viTriHienTai = position;
                    capNhatChiSo(position);
                }
            };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_viewer);

        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Nhận danh sách ảnh hiện tại từ MainActivity (có thể ít hơn 8 ảnh nếu đã xóa).
        ArrayList<Integer> danhSachAnh = getIntent().getIntegerArrayListExtra(MainActivity.EXTRA_ANH);
        ArrayList<String> chuThich = getIntent().getStringArrayListExtra(MainActivity.EXTRA_CHU_THICH);
        if (danhSachAnh == null || chuThich == null || danhSachAnh.isEmpty()
                || danhSachAnh.size() != chuThich.size()) {
            danhSachAnh = new ArrayList<>(AlbumAnh.anhMacDinh());
            chuThich = new ArrayList<>(AlbumAnh.chuThichMacDinh(this));
        }

        pager = findViewById(R.id.pager);
        tvChiSo = findViewById(R.id.tvChiSo);

        // Nhảy thẳng tới ảnh người dùng đã bấm; false = không chạy hiệu ứng trượt.
        // Khi Activity bị tạo lại do xoay ngang, ưu tiên vị trí đã lưu trong Bundle
        // thay vì vị trí ban đầu trong Intent.
        int viTriBanDau = getIntent().getIntExtra(MainActivity.EXTRA_VI_TRI, 0);
        if (savedInstanceState != null) {
            viTriBanDau = savedInstanceState.getInt(KEY_VI_TRI, viTriBanDau);
        }
        viTriHienTai = Math.max(0, Math.min(viTriBanDau, danhSachAnh.size() - 1));

        pager.setAdapter(new AnhPagerAdapter(danhSachAnh, chuThich));
        pager.setCurrentItem(viTriHienTai, false);
        capNhatChiSo(viTriHienTai);
        pager.registerOnPageChangeCallback(pageChangeCallback);
        Log.d(TAG, "Mở màn hình xem ảnh tại vị trí " + viTriHienTai);
    }

    private void capNhatChiSo(int viTri) {
        if (pager.getAdapter() == null) {
            return;
        }
        int tong = pager.getAdapter().getItemCount();
        if (tong <= 0) {
            tvChiSo.setText("");
            return;
        }
        int hienTai = Math.max(0, Math.min(viTri, tong - 1));
        tvChiSo.setText(getString(R.string.chi_so, hienTai + 1, tong));
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_VI_TRI, viTriHienTai);
    }

    @Override
    protected void onDestroy() {
        if (pager != null) {
            pager.unregisterOnPageChangeCallback(pageChangeCallback);
        }
        super.onDestroy();
    }
}
