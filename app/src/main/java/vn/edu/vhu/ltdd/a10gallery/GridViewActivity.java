package vn.edu.vhu.ltdd.a10gallery;

import android.os.Bundle;
import android.view.View;
import android.widget.GridView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

/**
 * NC1: Màn hình lưới ảnh làm lại bằng GridView + BaseAdapter (kiểu Lab A9)
 * để so sánh trực tiếp với RecyclerView + GridLayoutManager.
 */
public class GridViewActivity extends AppCompatActivity {

    private static final String KEY_SO_COT = "so_cot_grid";
    private int soCot = MainActivity.SO_COT_MAC_DINH;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gridview);

        View root = findViewById(R.id.main);
        final int padGoc = Math.round(12 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left + padGoc, bars.top + padGoc, bars.right + padGoc, bars.bottom + padGoc);
            return insets;
        });

        ArrayList<Integer> dsAnh = getIntent().getIntegerArrayListExtra(MainActivity.EXTRA_ANH);
        ArrayList<String> dsChuThich = getIntent().getStringArrayListExtra(MainActivity.EXTRA_CHU_THICH);
        if (dsAnh == null || dsChuThich == null || dsAnh.size() != dsChuThich.size()) {
            dsAnh = new ArrayList<>(AlbumAnh.anhMacDinh());
            dsChuThich = new ArrayList<>(AlbumAnh.chuThichMacDinh(this));
        }
        final ArrayList<Integer> anhHienThi = dsAnh;
        final ArrayList<String> chuThichHienThi = dsChuThich;

        if (savedInstanceState != null) {
            soCot = savedInstanceState.getInt(KEY_SO_COT, MainActivity.SO_COT_MAC_DINH);
        }
        soCot = Math.max(2, Math.min(4, soCot));

        GridView gvAnh = findViewById(R.id.gvAnh);
        AnhGridViewAdapter adapter = new AnhGridViewAdapter(this, anhHienThi, chuThichHienThi);
        gvAnh.setNumColumns(soCot);
        gvAnh.setAdapter(adapter);
        gvAnh.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < chuThichHienThi.size()) {
                Toast.makeText(this, getString(R.string.da_chon_gridview, chuThichHienThi.get(position)),
                        Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnDoiCotGrid).setOnClickListener(v -> {
            soCot = (soCot >= 4) ? 2 : soCot + 1;
            gvAnh.setNumColumns(soCot);
            adapter.notifyDataSetChanged();
            Toast.makeText(this, getString(R.string.so_cot_gridview, soCot), Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.btnQuayLai).setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SO_COT, soCot);
    }
}
