package com.bagusrizqi.belajarmembaca.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bagusrizqi.belajarmembaca.R;
import com.bagusrizqi.belajarmembaca.model.HurufModel;

import java.util.List;

/**
 * Adapter yang menghubungkan data HurufModel dengan tampilan RecyclerView (Grid 3 kolom).
 * Saat item di klik, akan memanggil listener agar Activity bisa memutar suara TTS.
 */
public class HurufAdapter extends RecyclerView.Adapter<HurufAdapter.HurufViewHolder> {

    // Interface listener supaya Activity tahu kapan kartu huruf ditekan
    public interface OnHurufClickListener {
        void onHurufClick(HurufModel huruf);
    }

    private final List<HurufModel> daftarHuruf;
    private final Context context;
    private final OnHurufClickListener listener;

    public HurufAdapter(Context context, List<HurufModel> daftarHuruf, OnHurufClickListener listener) {
        this.context = context;
        this.daftarHuruf = daftarHuruf;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HurufViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_huruf, parent, false);
        return new HurufViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HurufViewHolder holder, int position) {
        HurufModel item = daftarHuruf.get(position);

        holder.tvHuruf.setText(item.getHuruf());
        holder.tvEmoji.setText(item.getEmoji());
        holder.tvNamaBenda.setText(item.getNamaBenda());

        // Memberi warna berbeda-beda pada tiap kartu (colorful)
        int warna = ContextCompat.getColor(context, item.getWarnaResId());
        holder.layoutItem.setBackgroundColor(warna);

        // Saat kartu ditekan
        holder.itemView.setOnClickListener(v -> {
            // Animasi sederhana: huruf membesar lalu kembali normal
            holder.tvHuruf.startAnimation(
                    AnimationUtils.loadAnimation(context, R.anim.anim_pop_huruf)
            );

            // Kirim event ke Activity (untuk memutar suara TTS)
            if (listener != null) {
                listener.onHurufClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return daftarHuruf.size();
    }

    /**
     * ViewHolder menyimpan referensi view agar tidak perlu findViewById berulang kali.
     */
    static class HurufViewHolder extends RecyclerView.ViewHolder {
        LinearLayout layoutItem;
        TextView tvHuruf, tvEmoji, tvNamaBenda;

        public HurufViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutItem = itemView.findViewById(R.id.layoutItemHuruf);
            tvHuruf = itemView.findViewById(R.id.tvHuruf);
            tvEmoji = itemView.findViewById(R.id.tvEmoji);
            tvNamaBenda = itemView.findViewById(R.id.tvNamaBenda);
        }
    }
}
