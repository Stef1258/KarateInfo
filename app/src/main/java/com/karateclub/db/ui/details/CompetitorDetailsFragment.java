package com.karateclub.db.ui.details;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.karateclub.db.R;
import com.karateclub.db.data.entity.CompetitionResult;
import com.karateclub.db.data.entity.Competitor;
import com.karateclub.db.data.relation.CompetitorWithResults;
import com.karateclub.db.databinding.FragmentCompetitorDetailsBinding;
import com.karateclub.db.util.QrUtil;
import com.karateclub.db.util.StatsUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class CompetitorDetailsFragment extends Fragment {

    private FragmentCompetitorDetailsBinding binding;
    private CompetitorDetailsViewModel viewModel;
    private long competitorId;
    private Competitor currentCompetitor;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            competitorId = CompetitorDetailsFragmentArgs.fromBundle(getArguments()).getCompetitorId();
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCompetitorDetailsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(CompetitorDetailsViewModel.class);

        // Етикети под обобщените плочки
        binding.statParticipations.textLabel.setText(R.string.stat_participations);
        binding.statGold.textLabel.setText(R.string.stat_gold);
        binding.statSilver.textLabel.setText(R.string.stat_silver);
        binding.statBronze.textLabel.setText(R.string.stat_bronze);

        binding.statGold.textValue.setTextColor(ContextCompat.getColor(requireContext(), R.color.medal_gold));
        binding.statSilver.textValue.setTextColor(ContextCompat.getColor(requireContext(), R.color.medal_silver));
        binding.statBronze.textValue.setTextColor(ContextCompat.getColor(requireContext(), R.color.medal_bronze));

        binding.buttonResults.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(
                        CompetitorDetailsFragmentDirections.actionDetailsToResults(competitorId)));
        binding.buttonShare.setOnClickListener(v -> shareStats());

        renderQr();
        setupMenu();

        viewModel.getCompetitorWithResults(competitorId).observe(getViewLifecycleOwner(), data -> {
            if (data == null || data.competitor == null) {
                return;
            }
            currentCompetitor = data.competitor;
            bindHeader(data.competitor);
            bindStatsAndCharts(data.results);
        });
    }

    private void setupMenu() {
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.menu_details, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.action_edit) {
                    NavHostFragment.findNavController(CompetitorDetailsFragment.this).navigate(
                            CompetitorDetailsFragmentDirections.actionDetailsToEdit()
                                    .setCompetitorId(competitorId));
                    return true;
                } else if (id == R.id.action_delete) {
                    confirmDelete();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    private void bindHeader(Competitor c) {
        binding.textName.setText(c.fullName);
        binding.textDebut.setText(getString(R.string.debut_year_short, c.debutYear));
        if (TextUtils.isEmpty(c.belt)) {
            binding.textBelt.setVisibility(View.GONE);
        } else {
            binding.textBelt.setVisibility(View.VISIBLE);
            binding.textBelt.setText(c.belt);
        }
        if (!TextUtils.isEmpty(c.photoPath) && new File(c.photoPath).exists()) {
            Glide.with(this).load(new File(c.photoPath)).centerCrop().into(binding.imagePhoto);
        } else {
            binding.imagePhoto.setImageResource(R.drawable.ic_person);
        }
    }

    private void bindStatsAndCharts(List<CompetitionResult> results) {
        binding.statParticipations.textValue.setText(
                String.valueOf(StatsUtil.totalParticipations(results)));
        binding.statGold.textValue.setText(
                String.valueOf(StatsUtil.countMedal(results, CompetitionResult.MEDAL_GOLD)));
        binding.statSilver.textValue.setText(
                String.valueOf(StatsUtil.countMedal(results, CompetitionResult.MEDAL_SILVER)));
        binding.statBronze.textValue.setText(
                String.valueOf(StatsUtil.countMedal(results, CompetitionResult.MEDAL_BRONZE)));

        boolean empty = results == null || results.isEmpty();
        binding.textNoData.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.chartsContainer.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (empty) {
            return;
        }

        setupPlacementChart(results);
        setupParticipationsChart(results);
        setupMedalsChart(results);
        setupTypesChart(results);
    }

    // ---------- Графика 1: класиране през годините (LineChart) ----------
    private void setupPlacementChart(List<CompetitionResult> results) {
        LineChart chart = binding.chartPlacement;
        TreeMap<Integer, Integer> map = StatsUtil.bestPlacementPerYear(results);
        final List<Integer> years = StatsUtil.sortedYears(map);

        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < years.size(); i++) {
            entries.add(new Entry(i, map.get(years.get(i))));
        }

        LineDataSet set = new LineDataSet(entries, getString(R.string.chart_placement_title));
        set.setColor(themeColor(R.color.club_green));
        set.setCircleColor(themeColor(R.color.club_red));
        set.setLineWidth(2.5f);
        set.setCircleRadius(5f);
        set.setValueTextSize(11f);
        set.setValueFormatter(intFormatter());

        chart.setData(new LineData(set));
        baseAxisSetup(chart, years);
        // По-добро класиране = по-малко число → инвертираме оста
        chart.getAxisLeft().setInverted(true);
        chart.getAxisLeft().setGranularity(1f);
        chart.getAxisLeft().setAxisMinimum(0.5f);
        chart.invalidate();
        chart.animateY(600);
    }

    // ---------- Графика 2: участия по години (BarChart) ----------
    private void setupParticipationsChart(List<CompetitionResult> results) {
        BarChart chart = binding.chartParticipations;
        TreeMap<Integer, Integer> map = StatsUtil.participationsPerYear(results);
        final List<Integer> years = StatsUtil.sortedYears(map);

        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < years.size(); i++) {
            entries.add(new BarEntry(i, map.get(years.get(i))));
        }

        BarDataSet set = new BarDataSet(entries, getString(R.string.chart_participations_title));
        set.setColor(themeColor(R.color.club_blue));
        set.setValueTextSize(11f);
        set.setValueFormatter(intFormatter());

        BarData data = new BarData(set);
        data.setBarWidth(0.5f);
        chart.setData(data);
        baseAxisSetup(chart, years);
        chart.setFitBars(true);
        chart.getAxisLeft().setAxisMinimum(0f);
        chart.getAxisLeft().setGranularity(1f);
        chart.invalidate();
        chart.animateY(600);
    }

    // ---------- Графика 3: медали по дисциплина (stacked BarChart) ----------
    private void setupMedalsChart(List<CompetitionResult> results) {
        BarChart chart = binding.chartMedals;
        int[] kata = StatsUtil.medalsForDiscipline(results, CompetitionResult.DISC_KATA);
        int[] kumite = StatsUtil.medalsForDiscipline(results, CompetitionResult.DISC_KUMITE);

        List<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, new float[]{kata[0], kata[1], kata[2]}));
        entries.add(new BarEntry(1, new float[]{kumite[0], kumite[1], kumite[2]}));

        BarDataSet set = new BarDataSet(entries, "");
        set.setColors(themeColor(R.color.medal_gold),
                themeColor(R.color.medal_silver),
                themeColor(R.color.medal_bronze));
        set.setStackLabels(new String[]{
                getString(R.string.stat_gold),
                getString(R.string.stat_silver),
                getString(R.string.stat_bronze)});
        set.setValueTextSize(10f);
        set.setValueFormatter(intFormatterSkipZero());

        BarData data = new BarData(set);
        data.setBarWidth(0.5f);
        chart.setData(data);

        final List<String> labels = new ArrayList<>();
        labels.add(CompetitionResult.DISC_KATA);
        labels.add(CompetitionResult.DISC_KUMITE);
        baseAxisSetupStrings(chart, labels);
        chart.setFitBars(true);
        chart.getAxisLeft().setAxisMinimum(0f);
        chart.getAxisLeft().setGranularity(1f);
        chart.getLegend().setEnabled(true);
        chart.invalidate();
        chart.animateY(600);
    }

    // ---------- Графика 4: турнири по вид (PieChart) ----------
    private void setupTypesChart(List<CompetitionResult> results) {
        PieChart chart = binding.chartTypes;
        Map<String, Integer> map = StatsUtil.typeDistribution(results);

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            entries.add(new PieEntry(e.getValue(), e.getKey()));
        }

        PieDataSet set = new PieDataSet(entries, "");
        set.setColors(themeColor(R.color.club_green),
                themeColor(R.color.club_blue),
                themeColor(R.color.club_red),
                themeColor(R.color.medal_gold));
        set.setValueTextColor(Color.WHITE);
        set.setValueTextSize(13f);
        set.setValueFormatter(intFormatter());
        set.setSliceSpace(2f);

        PieData data = new PieData(set);
        chart.setData(data);
        chart.getDescription().setEnabled(false);
        chart.setUsePercentValues(false);
        chart.setEntryLabelColor(Color.WHITE);
        chart.setEntryLabelTextSize(11f);
        chart.setHoleColor(Color.TRANSPARENT);
        chart.setHoleRadius(45f);
        chart.setTransparentCircleRadius(50f);
        styleLegend(chart.getLegend());
        chart.invalidate();
        chart.animateY(700);
    }

    // ---------- Общи настройки на осите ----------
    private void baseAxisSetup(com.github.mikephil.charting.charts.BarLineChartBase<?> chart,
                               List<Integer> years) {
        List<String> labels = new ArrayList<>();
        for (Integer y : years) {
            labels.add(String.valueOf(y));
        }
        baseAxisSetupStrings(chart, labels);
    }

    private void baseAxisSetupStrings(com.github.mikephil.charting.charts.BarLineChartBase<?> chart,
                                      List<String> labels) {
        Description d = new Description();
        d.setText("");
        chart.setDescription(d);
        chart.setDrawGridBackground(false);
        chart.getAxisRight().setEnabled(false);
        chart.setScaleEnabled(false);

        int axisColor = themeColor(R.color.on_surface_light);
        XAxis x = chart.getXAxis();
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setGranularity(1f);
        x.setDrawGridLines(false);
        x.setTextColor(axisColor);
        x.setValueFormatter(new IndexAxisValueFormatter(labels));
        x.setLabelCount(labels.size(), false);

        chart.getAxisLeft().setTextColor(axisColor);
        chart.getAxisLeft().setDrawGridLines(true);
        styleLegend(chart.getLegend());
    }

    private void styleLegend(Legend legend) {
        legend.setTextColor(themeColor(R.color.on_surface_light));
        legend.setWordWrapEnabled(true);
    }

    private int themeColor(int res) {
        return ContextCompat.getColor(requireContext(), res);
    }

    private ValueFormatter intFormatter() {
        return new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf(Math.round(value));
            }
        };
    }

    private ValueFormatter intFormatterSkipZero() {
        return new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int v = Math.round(value);
                return v == 0 ? "" : String.valueOf(v);
            }
        };
    }

    // ---------- QR ----------
    private void renderQr() {
        try {
            Bitmap bmp = QrUtil.generate(competitorId, 400);
            binding.imageQr.setImageBitmap(bmp);
        } catch (Exception e) {
            binding.imageQr.setVisibility(View.GONE);
        }
    }

    // ---------- Споделяне ----------
    private void shareStats() {
        if (currentCompetitor == null) {
            return;
        }
        String text = currentCompetitor.fullName
                + " — " + getString(R.string.debut_year_short, currentCompetitor.debutYear)
                + "\n" + binding.statParticipations.textValue.getText() + " "
                + getString(R.string.stat_participations).toLowerCase()
                + ", " + getString(R.string.stat_gold) + ": " + binding.statGold.textValue.getText()
                + ", " + getString(R.string.stat_silver) + ": " + binding.statSilver.textValue.getText()
                + ", " + getString(R.string.stat_bronze) + ": " + binding.statBronze.textValue.getText();

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(intent, getString(R.string.share_stats)));
    }

    // ---------- Триене ----------
    private void confirmDelete() {
        if (currentCompetitor == null) {
            return;
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_competitor_title)
                .setMessage(R.string.delete_competitor_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    viewModel.delete(currentCompetitor);
                    NavHostFragment.findNavController(this).navigateUp();
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
