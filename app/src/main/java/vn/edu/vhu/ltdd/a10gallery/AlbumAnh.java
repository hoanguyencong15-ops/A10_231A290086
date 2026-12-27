package vn.edu.vhu.ltdd.a10gallery;

import android.content.Context;

import java.util.ArrayList;
import java.util.List;

/**
 * Kho dữ liệu mẫu của album: 8 ảnh anh1..anh8 trong res/drawable.
 * Dùng chung cho MainActivity, ViewerActivity và GridViewActivity.
 */
public final class AlbumAnh {

    private AlbumAnh() {
    }

    public static final int SO_ANH_MAC_DINH = 8;

    /** Danh sách id tài nguyên của 8 ảnh mẫu. */
    public static List<Integer> anhMacDinh() {
        List<Integer> ds = new ArrayList<>();
        ds.add(R.drawable.anh1);
        ds.add(R.drawable.anh2);
        ds.add(R.drawable.anh3);
        ds.add(R.drawable.anh4);
        ds.add(R.drawable.anh5);
        ds.add(R.drawable.anh6);
        ds.add(R.drawable.anh7);
        ds.add(R.drawable.anh8);
        return ds;
    }

    /** Chú thích mặc định: "Ảnh 1" ... "Ảnh 8". */
    public static List<String> chuThichMacDinh(Context context) {
        List<String> ds = new ArrayList<>();
        for (int i = 1; i <= SO_ANH_MAC_DINH; i++) {
            ds.add(context.getString(R.string.anh_so, i));
        }
        return ds;
    }
}
