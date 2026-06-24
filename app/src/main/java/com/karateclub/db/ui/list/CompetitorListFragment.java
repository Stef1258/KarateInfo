package com.karateclub.db.ui.list;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import com.karateclub.db.R;
import com.karateclub.db.databinding.FragmentCompetitorListBinding;
import com.karateclub.db.util.QrUtil;

import androidx.activity.result.ActivityResultLauncher;

public class CompetitorListFragment extends Fragment {

    private FragmentCompetitorListBinding binding;
    private CompetitorListViewModel viewModel;

    private ActivityResultLauncher<ScanOptions> scanLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Регистрация на QR скенера (ZXing) - сам иска CAMERA позволение.
        scanLauncher = registerForActivityResult(new ScanContract(), result -> {
            if (result.getContents() == null) {
                return; // отказано / затворено
            }
            handleScannedCode(result.getContents());
        });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCompetitorListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(CompetitorListViewModel.class);

        CompetitorAdapter adapter = new CompetitorAdapter(competitor ->
                getNav().navigate(CompetitorListFragmentDirections
                        .actionListToDetails(competitor.id)));
        binding.recyclerCompetitors.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerCompetitors.setAdapter(adapter);

        viewModel.getCompetitors().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            boolean empty = list == null || list.isEmpty();
            binding.textEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.recyclerCompetitors.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        binding.fabAdd.setOnClickListener(v ->
                getNav().navigate(CompetitorListFragmentDirections
                        .actionListToAddCompetitor()));

        setupMenu();
    }

    private void setupMenu() {
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.menu_list, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                if (menuItem.getItemId() == R.id.action_scan) {
                    launchScanner();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    private void launchScanner() {
        ScanOptions options = new ScanOptions();
        options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
        options.setPrompt(getString(R.string.scan_prompt));
        options.setBeepEnabled(false);
        options.setOrientationLocked(false);
        scanLauncher.launch(options);
    }

    private void handleScannedCode(String contents) {
        long id = QrUtil.parseCompetitorId(contents);
        if (id < 0) {
            Snackbar.make(binding.getRoot(), R.string.qr_not_found, Snackbar.LENGTH_LONG).show();
            return;
        }
        // Навигираме директно към профила на сканирания състезател.
        getNav().navigate(CompetitorListFragmentDirections.actionListToDetails(id));
    }

    private NavController getNav() {
        return NavHostFragment.findNavController(this);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
