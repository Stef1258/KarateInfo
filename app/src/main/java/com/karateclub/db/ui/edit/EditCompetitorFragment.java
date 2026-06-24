package com.karateclub.db.ui.edit;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.Snackbar;
import com.karateclub.db.R;
import com.karateclub.db.data.entity.Competitor;
import com.karateclub.db.databinding.FragmentEditCompetitorBinding;
import com.karateclub.db.util.ImageUtil;

import java.io.File;

public class EditCompetitorFragment extends Fragment {

    private FragmentEditCompetitorBinding binding;
    private EditCompetitorViewModel viewModel;

    private long competitorId = -1L;
    private Competitor loaded;          // съществуващ запис при редакция
    private String currentPhotoPath;    // текущо избран/заснет път
    private Uri pendingCameraUri;       // Uri за изхода на камерата
    private String[] cameraPathHolder = new String[1];

    private ActivityResultLauncher<Uri> takePictureLauncher;
    private ActivityResultLauncher<String> pickImageLauncher;
    private ActivityResultLauncher<String> requestCameraPermissionLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            competitorId = EditCompetitorFragmentArgs.fromBundle(getArguments()).getCompetitorId();
        }

        // Камера: записва директно във файла, който подадохме чрез FileProvider.
        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(), success -> {
                    if (success != null && success) {
                        ImageUtil.deleteImageIfReplaced(currentPhotoPath, cameraPathHolder[0]);
                        currentPhotoPath = cameraPathHolder[0];
                        showPhoto(currentPhotoPath);
                    }
                });

        // Галерия: копираме избраното изображение във вътрешната памет.
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(), uri -> {
                    if (uri != null) {
                        String saved = ImageUtil.copyGalleryImage(requireContext(), uri);
                        if (saved != null) {
                            ImageUtil.deleteImageIfReplaced(currentPhotoPath, saved);
                            currentPhotoPath = saved;
                            showPhoto(currentPhotoPath);
                        }
                    }
                });

        // Позволение за камера (декларирано е в манифеста заради QR скенера).
        requestCameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), granted -> {
                    if (granted) {
                        launchCamera();
                    } else {
                        Snackbar.make(binding.getRoot(),
                                R.string.permission_camera_denied, Snackbar.LENGTH_LONG).show();
                    }
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEditCompetitorBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(EditCompetitorViewModel.class);

        if (competitorId >= 0) {
            viewModel.getCompetitor(competitorId).observe(getViewLifecycleOwner(), c -> {
                if (c != null && loaded == null) {
                    loaded = c;
                    bindExisting(c);
                }
            });
        }

        binding.buttonCamera.setOnClickListener(v -> onCameraClicked());
        binding.buttonGallery.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        binding.buttonSave.setOnClickListener(v -> save());
    }

    private void bindExisting(Competitor c) {
        binding.editName.setText(c.fullName);
        binding.editDebutYear.setText(String.valueOf(c.debutYear));
        binding.editBelt.setText(c.belt);
        currentPhotoPath = c.photoPath;
        showPhoto(currentPhotoPath);
    }

    private void showPhoto(String path) {
        if (!TextUtils.isEmpty(path) && new File(path).exists()) {
            Glide.with(this).load(new File(path)).centerCrop().into(binding.imagePhoto);
        } else {
            binding.imagePhoto.setImageResource(R.drawable.ic_person);
        }
    }

    private void onCameraClicked() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchCamera() {
        pendingCameraUri = ImageUtil.createCameraImageUri(requireContext(), cameraPathHolder);
        takePictureLauncher.launch(pendingCameraUri);
    }

    private void save() {
        String name = text(binding.editName);
        if (TextUtils.isEmpty(name)) {
            binding.editName.setError(getString(R.string.error_name_required));
            return;
        }
        int year;
        try {
            year = Integer.parseInt(text(binding.editDebutYear));
            if (year < 1900 || year > 2100) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            binding.editDebutYear.setError(getString(R.string.error_year_invalid));
            return;
        }
        String belt = text(binding.editBelt);

        if (competitorId >= 0 && loaded != null) {
            loaded.fullName = name;
            loaded.debutYear = year;
            loaded.belt = belt;
            loaded.photoPath = currentPhotoPath;
            viewModel.update(loaded);
            NavHostFragment.findNavController(this).navigateUp();
        } else {
            Competitor c = new Competitor(name, year, belt, currentPhotoPath);
            viewModel.insert(c, id -> requireActivity().runOnUiThread(() ->
                    NavHostFragment.findNavController(this).navigateUp()));
        }
    }

    private String text(com.google.android.material.textfield.TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
