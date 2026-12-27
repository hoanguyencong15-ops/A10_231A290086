package vn.edu.vhu.ltdd.a10gallery;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

/**
 * NC1: Adapter kiểu Lab A9 (BaseAdapter + ViewHolder tự viết bằng setTag/getTag)
 * để làm lại màn hình lưới bằng GridView và so sánh với RecyclerView.
 */
public class AnhGridViewAdapter extends BaseAdapter {

    static class ViewHolder {
        final ImageView img;
        final TextView tv;

        ViewHolder(View v) {
            img = v.findViewById(R.id.imgGridAnh);
            tv = v.findViewById(R.id.tvGridChuThich);
        }
    }

    private final LayoutInflater inflater;
    private final List<Integer> anh;
    private final List<String> chuThich;

    public AnhGridViewAdapter(Context context, List<Integer> anh, List<String> chuThich) {
        this.inflater = LayoutInflater.from(context);
        this.anh = anh;
        this.chuThich = chuThich;
    }

    @Override
    public int getCount() {
        return anh.size();
    }

    @Override
    public Object getItem(int position) {
        return chuThich.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = convertView;
        ViewHolder holder;
        if (v == null) {
            v = inflater.inflate(R.layout.item_anh_grid, parent, false);
            holder = new ViewHolder(v);
            v.setTag(holder);
        } else {
            holder = (ViewHolder) v.getTag();
        }
        holder.img.setImageResource(anh.get(position));
        holder.tv.setText(chuThich.get(position));
        return v;
    }
}
