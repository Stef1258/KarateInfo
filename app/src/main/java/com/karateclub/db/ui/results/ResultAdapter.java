package com.karateclub.db.ui.results;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.karateclub.db.R;
import com.karateclub.db.data.entity.CompetitionResult;
import com.karateclub.db.databinding.ItemResultBinding;

import java.util.ArrayList;
import java.util.List;

public class ResultAdapter extends ListAdapter<CompetitionResult, ResultAdapter.VH> {

    public interface Listener {
        void onClick(CompetitionResult result);

        void onDelete(CompetitionResult result);
    }

    private final Listener listener;

    public ResultAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<CompetitionResult> DIFF =
            new DiffUtil.ItemCallback<CompetitionResult>() {
                @Override
                public boolean areItemsTheSame(@NonNull CompetitionResult a, @NonNull CompetitionResult b) {
                    return a.id == b.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull CompetitionResult a, @NonNull CompetitionResult b) {
                    return a.tournamentName.equals(b.tournamentName)
                            && a.tournamentType.equals(b.tournamentType)
                            && a.discipline.equals(b.discipline)
                            && a.year == b.year
                            && a.placement == b.placement
                            && a.medal.equals(b.medal)
                            && TextUtils.equals(a.ageCategory, b.ageCategory)
                            && TextUtils.equals(a.weightCategory, b.weightCategory);
                }
            };

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemResultBinding b = ItemResultBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(getItem(position));
    }

    class VH extends RecyclerView.ViewHolder {
        private final ItemResultBinding b;

        VH(ItemResultBinding binding) {
            super(binding.getRoot());
            this.b = binding;
            binding.getRoot().setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onClick(getItem(pos));
                }
            });
            binding.buttonDelete.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onDelete(getItem(pos));
                }
            });
        }

        void bind(CompetitionResult r) {
            b.textTournament.setText(r.tournamentName);

            List<String> parts = new ArrayList<>();
            parts.add(String.valueOf(r.year));
            parts.add(r.discipline);
            parts.add(r.tournamentType);
            if (!TextUtils.isEmpty(r.ageCategory)) {
                parts.add(r.ageCategory);
            }
            if (!TextUtils.isEmpty(r.weightCategory)) {
                parts.add(r.weightCategory);
            }
            b.textMeta.setText(TextUtils.join(" · ", parts));

            b.textPlacement.setText(b.getRoot().getContext()
                    .getString(R.string.result_line, r.placement, r.medal));

            int colorRes;
            switch (r.medal) {
                case CompetitionResult.MEDAL_GOLD:
                    colorRes = R.color.medal_gold;
                    break;
                case CompetitionResult.MEDAL_SILVER:
                    colorRes = R.color.medal_silver;
                    break;
                case CompetitionResult.MEDAL_BRONZE:
                    colorRes = R.color.medal_bronze;
                    break;
                default:
                    colorRes = R.color.club_green_light;
                    break;
            }
            b.medalIndicator.setBackgroundColor(
                    ContextCompat.getColor(b.getRoot().getContext(), colorRes));
        }
    }
}
