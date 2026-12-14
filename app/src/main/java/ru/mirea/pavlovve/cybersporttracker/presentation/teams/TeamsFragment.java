package ru.mirea.pavlovve.cybersporttracker.presentation.teams;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import ru.mirea.pavlovve.cybersporttracker.MainActivity;
import ru.mirea.pavlovve.cybersporttracker.R;
import ru.mirea.pavlovve.cybersporttracker.domain.models.Team;
import ru.mirea.pavlovve.cybersporttracker.presentation.AppContainer;

/**
 * Экран списка команд.
 *
 * <p>ViewModel берётся в области Activity, поэтому данные и выбранные фильтры
 * сохраняются при переключении вкладок и повороте экрана. Сама навигация
 * выполняется через {@link MainActivity}.</p>
 */
public class TeamsFragment extends Fragment implements TeamsAdapter.Listener {

    private TeamsViewModel viewModel;
    private TeamsAdapter adapter;

    private RecyclerView recyclerView;
    private View loadingView;
    private View emptyView;
    private TextView emptyTitle;
    private TextView emptySubtitle;
    private View retryButton;
    private TextView countView;
    private MaterialCardView guestCard;
    private EditText searchInput;
    private View root;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_teams, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        root = view;

        AppContainer container = AppContainer.get(requireContext());
        viewModel = new ViewModelProvider(requireActivity(),
                new TeamsViewModelFactory(container)).get(TeamsViewModel.class);

        recyclerView = view.findViewById(R.id.recyclerTeams);
        loadingView = view.findViewById(R.id.loadingView);
        emptyView = view.findViewById(R.id.emptyView);
        emptyTitle = view.findViewById(R.id.textEmptyTitle);
        emptySubtitle = view.findViewById(R.id.textEmptySubtitle);
        retryButton = view.findViewById(R.id.buttonRetry);
        countView = view.findViewById(R.id.textTeamsCount);
        guestCard = view.findViewById(R.id.cardGuestHint);
        searchInput = view.findViewById(R.id.editSearch);

        adapter = new TeamsAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
        recyclerView.setHasFixedSize(true);

        view.findViewById(R.id.buttonGuestLogin).setOnClickListener(v -> openLogin());
        retryButton.setOnClickListener(v -> viewModel.retry());

        setupSearch();
        setupFilters();

        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
        viewModel.getMessage().observe(getViewLifecycleOwner(), messageRes ->
                Snackbar.make(view, messageRes, Snackbar.LENGTH_LONG).show());
    }

    private void setupSearch() {
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.setQuery(s == null ? "" : s.toString());
            }
        });
    }

    private void setupFilters() {
        ChipGroup chipGroup = requireView().findViewById(R.id.chipGroup);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chipEmea) {
                viewModel.setCountry("EMEA");
            } else if (checkedId == R.id.chipKorea) {
                viewModel.setCountry("KOREA");
            } else if (checkedId == R.id.chipNorthAmerica) {
                viewModel.setCountry("NORTH AMERICA");
            } else if (checkedId == R.id.chipChina) {
                viewModel.setCountry("CHINA");
            } else {
                viewModel.setCountry("");
            }
        });
    }

    private void render(TeamsUiState state) {
        adapter.submitList(state.getTeams());

        boolean hasError = state.hasError();
        boolean showList = !state.isLoading() && !hasError && !state.isEmpty();
        recyclerView.setVisibility(showList ? View.VISIBLE : View.INVISIBLE);
        loadingView.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
        emptyView.setVisibility(!state.isLoading() && (state.isEmpty() || hasError)
                ? View.VISIBLE
                : View.GONE);
        guestCard.setVisibility(state.isAuthorized() ? View.GONE : View.VISIBLE);

        if (hasError) {
            emptyTitle.setText(R.string.teams_error_title);
            emptySubtitle.setText(R.string.teams_error_subtitle);
            retryButton.setVisibility(View.VISIBLE);
        } else {
            emptyTitle.setText(R.string.teams_empty_title);
            emptySubtitle.setText(R.string.teams_empty_subtitle);
            retryButton.setVisibility(View.GONE);
        }

        if (state.isLoading()) {
            countView.setText(R.string.teams_loading);
        } else if (hasError) {
            countView.setText(R.string.teams_error_count);
        } else if (state.hasFilter()) {
            countView.setText(getString(R.string.teams_found, state.getFoundCount()));
        } else {
            countView.setText(getString(R.string.teams_total, state.getTotalCount()));
        }
    }

    private void openLogin() {
        MainActivity activity = (MainActivity) requireActivity();
        activity.openLogin();
    }

    @Override
    public void onTeamClick(Team team) {
        NavController navController = Navigation.findNavController(requireView());
        Bundle arguments = new Bundle();
        arguments.putInt("teamId", team.getId());
        navController.navigate(R.id.action_teams_to_details, arguments);
    }

    @Override
    public void onFavoriteClick(Team team) {
        viewModel.toggleFavorite(team);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        root = null;
        recyclerView = null;
    }
}
