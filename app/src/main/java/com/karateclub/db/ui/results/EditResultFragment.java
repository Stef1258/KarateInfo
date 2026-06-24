package com.karateclub.db.ui.results;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.karateclub.db.R;
import com.karateclub.db.data.AppDatabase;
import com.karateclub.db.data.entity.CompetitionResult;
import com.karateclub.db.databinding.FragmentEditResultBinding;

public class EditResultFragment extends Fragment {

    private FragmentEditResultBinding binding;
    private ResultsViewModel viewModel;
    private long competitorId;
    private long resultId = -1L;
    private CompetitionResult loaded;

    private static final String[] TYPES = {
            CompetitionResult.TYPE_REPUBLICAN,
            CompetitionResult.TYPE_EUROPEAN,
            CompetitionResult.TYPE_INTERNATIONAL
    };
    private static final String[] DISCIPLINES = {
            CompetitionResult.DISC_KATA,
            CompetitionResult.DISC_KUMITE
    };
    private static final String[] AGE_CATEGORIES = {
            "до 10", "до 12", "до 14", "до 16", "до 18", "U21", "Мъже", "Жени"
    };
    private static final String[] MEDALS = {
            CompetitionResult.MEDAL_GOLD,
            CompetitionResult.MEDAL_SILVER,
            CompetitionResult.MEDAL_BRONZE,
            CompetitionResult.MEDAL_NONE
    };

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            EditResultFragmentArgs args = EditResultFragmentArgs.fromBundle(getArguments());
            competitorId = args.getCompetitorId();
            resultId = args.getResultId();
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEditResultBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ResultsViewModel.class);

        fillDropdown(binding.dropType, TYPES);
        fillDropdown(binding.dropDiscipline, DISCIPLINES);
        fillDropdown(binding.dropAge, AGE_CATEGORIES);
        fillDropdown(binding.dropMedal, MEDALS);

        // Стойности по подразбиране за нов запис
        binding.dropType.setText(TYPES[0], false);
        binding.dropDiscipline.setText(DISCIPLINES[1], false);
        binding.dropMedal.setText(MEDALS[3], false);

        if (resultId >= 0) {
            loadExisting();
        }

        binding.buttonSave.setOnClickListener(v -> save());
    }

    private void fillDropdown(MaterialAutoCompleteTextView view, String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_list_item_1, items);
        view.setAdapter(adapter);
    }

    private void loadExisting() {
        // Четене на съществуващия резултат на фонова нишка.
        AppDatabase.databaseExecutor.execute(() -> {
            CompetitionResult r = AppDatabase.getInstance(requireContext())
                    .competitionResultDao().getByIdSync(resultId);
            if (r == null || binding == null) {
                return;
            }
            requireActivity().runOnUiThread(() -> {
                if (binding == null) {
                    return;
                }
                loaded = r;
                binding.editTournament.setText(r.tournamentName);
                binding.dropType.setText(r.tournamentType, false);
                binding.dropDiscipline.setText(r.discipline, false);
                binding.dropAge.setText(r.ageCategory, false);
                binding.editWeight.setText(r.weightCategory);
                binding.editYear.setText(String.valueOf(r.year));
                binding.editPlacement.setText(String.valueOf(r.placement));
                binding.dropMedal.setText(r.medal, false);
            });
        });
    }

    private void save() {
        String tournament = text(binding.editTournament);
        if (TextUtils.isEmpty(tournament)) {
            binding.editTournament.setError(getString(R.string.hint_tournament_name));
            return;
        }
        int year;
        try {
            year = Integer.parseInt(text(binding.editYear));
            if (year < 1900 || year > 2100) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            binding.editYear.setError(getString(R.string.error_year_invalid));
            return;
        }
        int placement;
        try {
            placement = Integer.parseInt(text(binding.editPlacement));
            if (placement < 1) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            binding.editPlacement.setError(getString(R.string.hint_placement));
            return;
        }

        CompetitionResult r = (resultId >= 0 && loaded != null) ? loaded : new CompetitionResult();
        r.competitorId = competitorId;
        r.tournamentName = tournament;
        r.tournamentType = dropdownValue(binding.dropType, TYPES[0]);
        r.discipline = dropdownValue(binding.dropDiscipline, DISCIPLINES[1]);
        r.ageCategory = dropdownValue(binding.dropAge, "");
        r.weightCategory = text(binding.editWeight);
        r.year = year;
        r.placement = placement;
        r.medal = dropdownValue(binding.dropMedal, CompetitionResult.MEDAL_NONE);

        if (resultId >= 0 && loaded != null) {
            viewModel.update(r);
        } else {
            viewModel.insert(r);
        }
        NavHostFragment.findNavController(this).navigateUp();
    }

    private String dropdownValue(MaterialAutoCompleteTextView view, String fallback) {
        String v = view.getText() == null ? "" : view.getText().toString().trim();
        return TextUtils.isEmpty(v) ? fallback : v;
    }

    private String text(TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
