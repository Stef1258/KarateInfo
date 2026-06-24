package com.karateclub.db.ui.results;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.karateclub.db.R;
import com.karateclub.db.data.entity.CompetitionResult;
import com.karateclub.db.databinding.FragmentResultsBinding;

public class ResultsFragment extends Fragment {

    private FragmentResultsBinding binding;
    private ResultsViewModel viewModel;
    private long competitorId;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            competitorId = ResultsFragmentArgs.fromBundle(getArguments()).getCompetitorId();
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentResultsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ResultsViewModel.class);

        ResultAdapter adapter = new ResultAdapter(new ResultAdapter.Listener() {
            @Override
            public void onClick(CompetitionResult result) {
                NavHostFragment.findNavController(ResultsFragment.this).navigate(
                        ResultsFragmentDirections.actionResultsToEditResult(competitorId)
                                .setResultId(result.id));
            }

            @Override
            public void onDelete(CompetitionResult result) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.delete_result_title)
                        .setMessage(R.string.delete_result_message)
                        .setNegativeButton(R.string.cancel, null)
                        .setPositiveButton(R.string.delete, (d, w) -> viewModel.delete(result))
                        .show();
            }
        });

        binding.recyclerResults.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerResults.setAdapter(adapter);

        viewModel.getResults(competitorId).observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            boolean empty = list == null || list.isEmpty();
            binding.textEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.recyclerResults.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        binding.fabAdd.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(
                        ResultsFragmentDirections.actionResultsToEditResult(competitorId)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
