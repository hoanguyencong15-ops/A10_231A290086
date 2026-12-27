package vn.edu.vhu.ltdd.a10gallery;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter cho ViewPager2 — mỗi "trang" là một ảnh chiếm trọn màn hình.
 * ViewPager2 bên trong là một RecyclerView nằm ngang nên dùng lại đúng mẫu RecyclerView.Adapter.
 */
public class AnhPagerAdapter extends RecyclerView.Adapter<AnhPagerAdapter.PageViewHolder> {

    static class PageViewHolder extends RecyclerView.ViewHolder {
        final ImageView img;

        PageViewHolder(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgLon);
        }
    }

    private final List<Integer> anh;
    private final List<String> chuThich;

    public AnhPagerAdapter(List<Integer> anh, List<String> chuThich) {
        this.anh = anh;
        this.chuThich = chuThich;
    }

    @NonNull
    @Override
    public PageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.page_anh, parent, false);
        return new PageViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PageViewHolder holder, int position) {
        holder.img.setImageResource(anh.get(position));
        holder.img.setContentDescription(chuThich.get(position));
        // NC3: trùng tên chuyển cảnh với ô lưới để ảnh "bay" sang màn hình lớn.
        ViewCompat.setTransitionName(holder.img, MainActivity.TEN_CHUYEN_CANH + position);
    }

    @Override
    public int getItemCount() {
        return anh.size();
    }
}
