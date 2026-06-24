package com.karateclub.db.ui.list;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.karateclub.db.R;
import com.karateclub.db.data.entity.Competitor;
import com.karateclub.db.databinding.ItemCompetitorBinding;

import java.io.File;

public class CompetitorAdapter extends ListAdapter<Competitor, CompetitorAdapter.VH> {

    public interface OnItemClick {
        void onClick(Competitor competitor);
    }

    private final OnItemClick listener;

    public CompetitorAdapter(OnItemClick listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Competitor> DIFF =
            new DiffUtil.ItemCallback<Competitor>() {
                @Override
                public boolean areItemsTheSame(@NonNull Competitor a, @NonNull Competitor b) {
                    return a.id == b.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull Competitor a, @NonNull Competitor b) {
                    return a.fullName.equals(b.fullName)
                            && a.debutYear == b.debutYear
                            && TextUtils.equals(a.belt, b.belt)
                            && TextUtils.equals(a.photoPath, b.photoPath);
                }
            };

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCompetitorBinding binding = ItemCompetitorBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(getItem(position));
    }

    class VH extends RecyclerView.ViewHolder {
        private final ItemCompetitorBinding b;

        VH(ItemCompetitorBinding binding) {
            super(binding.getRoot());
            this.b = binding;
            binding.getRoot().setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onClick(getItem(pos));
                }
            });
        }

        void bind(Competitor c) {
            b.textName.setText(c.fullName);
            b.textDebut.setText(b.getRoot().getContext()
                    .getString(R.string.debut_year_short, c.debutYear));
            if (TextUtils.isEmpty(c.belt)) {
                b.textBelt.setVisibility(android.view.View.GONE);
            } else {
                b.textBelt.setVisibility(android.view.View.VISIBLE);
                b.textBelt.setText(c.belt);
            }
            if (!TextUtils.isEmpty(c.photoPath) && new File(c.photoPath).exists()) {
                Glide.with(b.imageAvatar).load(new File(c.photoPath))
                        .centerCrop().into(b.imageAvatar);
            } else {
                b.imageAvatar.setImageResource(R.drawable.ic_person);
            }
        }
    }
}
