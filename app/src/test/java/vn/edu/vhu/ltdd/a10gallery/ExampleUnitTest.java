package vn.edu.vhu.ltdd.a10gallery;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.HashSet;
import java.util.List;

/**
 * Unit test trên máy phát triển: kiểm tra dữ liệu album mặc định.
 */
public class ExampleUnitTest {

    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }

    @Test
    public void albumMacDinh_coDuTamAnhKhongTrung() {
        List<Integer> ds = AlbumAnh.anhMacDinh();
        assertEquals(AlbumAnh.SO_ANH_MAC_DINH, ds.size());
        assertEquals(AlbumAnh.SO_ANH_MAC_DINH, new HashSet<>(ds).size());
    }
}
