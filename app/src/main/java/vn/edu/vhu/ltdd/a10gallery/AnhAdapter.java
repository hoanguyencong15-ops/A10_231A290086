package vn.edu.vhu.ltdd.a10gallery;

import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter cho RecyclerView của lưới ảnh.
 *
 * So với BaseAdapter của ListView (Lab A9):
 * - ViewHolder là BẮT BUỘC, không còn chuyện quên tái sử dụng View.
 * - Ba phương thức rõ ràng: onCreateViewHolder (tạo ô), onBindViewHolder (đổ dữ liệu),
 *   getItemCount (đếm).
 * - Việc sắp xếp ô do LayoutManager lo, adapter không cần biết là lưới đều hay lưới so le.
 *
 * Dữ liệu dùng List<Integer> (không phải int[]) để bài nâng cao NC4 có thể xóa ảnh
 * bằng notifyItemRemoved() và hoàn tác bằng notifyItemInserted().
 */
public class AnhAdapter extends RecyclerView.Adapter<AnhAdapter.AnhViewHolder> {

    /** Giao diện callback để Activity xử lý sự kiện bấm — adapter không tự mở màn hình. */
    public interface OnAnhClickListener {
        void onAnhClick(int viTri, View imgAnh);

        void onAnhLongClick(int viTri);
    }

    static class AnhViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgAnh;
        final TextView tvChuThich;

        AnhViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAnh = itemView.findViewById(R.id.imgAnh);
            tvChuThich = itemView.findViewById(R.id.tvChuThich);
        }
    }

    private static final int CHIEU_CAO_ANH_DP = 110;

    private final List<Integer> anh;
    private final List<String> chuThich;
    private final OnAnhClickListener listener;
    private boolean soLe = false;

    public AnhAdapter(List<Integer> anh, List<String> chuThich, OnAnhClickListener listener) {
        this.anh = anh;
        this.chuThich = chuThich;
        this.listener = listener;
    }

    /** NC2: bật/tắt chế độ lưới so le (ảnh giữ tỉ lệ gốc thay vì cao cố định 110dp). */
    public void setSoLe(boolean soLe) {
        this.soLe = soLe;
    }

    public boolean isSoLe() {
        return soLe;
    }

    /** Được gọi khi cần MỘT ô mới. Số lần gọi chỉ bằng số ô nhìn thấy, không phải số ảnh. */
    @NonNull
    @Override
    public AnhViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_anh, parent, false);
        return new AnhViewHolder(v);
    }

    /** Được gọi mỗi khi một ô cần hiển thị dữ liệu của vị trí mới. */
    @Override
    public void onBindViewHolder(@NonNull AnhViewHolder holder, int position) {
        holder.imgAnh.setImageResource(anh.get(position));
        holder.tvChuThich.setText(chuThich.get(position));

        // NC3: đặt tên chuyển cảnh trùng với trang tương ứng ở ViewerActivity.
        ViewCompat.setTransitionName(holder.imgAnh, MainActivity.TEN_CHUYEN_CANH + position);

        // Lưới đều: ảnh cao cố định 110dp + centerCrop để mọi ô bằng nhau, ảnh không méo.
        // Lưới so le (NC2): ảnh cao theo tỉ lệ gốc (wrap_content + adjustViewBounds).
        ViewGroup.LayoutParams lp = holder.imgAnh.getLayoutParams();
        if (soLe) {
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            holder.imgAnh.setAdjustViewBounds(true);
        } else {
            lp.height = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP,
                    CHIEU_CAO_ANH_DP, holder.itemView.getResources().getDisplayMetrics()));
            holder.imgAnh.setAdjustViewBounds(false);
        }
        holder.imgAnh.setScaleType(ImageView.ScaleType.CENTER_CROP);
        holder.imgAnh.setLayoutParams(lp);

        // Dùng getBindingAdapterPosition(), KHÔNG dùng biến position,
        // vì vị trí có thể đã đổi khi người dùng bấm.
        holder.itemView.setOnClickListener(v -> {
            int p = holder.getBindingAdapterPosition();
            if (p != RecyclerView.NO_POSITION) {
                listener.onAnhClick(p, holder.imgAnh);
            }
        });
        holder.itemView.setOnLongClickListener(v -> {
            int p = holder.getBindingAdapterPosition();
            if (p != RecyclerView.NO_POSITION) {
                listener.onAnhLongClick(p);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return anh.size();
    }
}
