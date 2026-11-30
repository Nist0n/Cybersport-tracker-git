package ru.mirea.pavlovve.cybersporttracker.presentation.teamdetails;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.squareup.picasso.Picasso;

import java.util.List;
import java.util.Locale;

import ru.mirea.pavlovve.cybersporttracker.MainActivity;
import ru.mirea.pavlovve.cybersporttracker.R;
import ru.mirea.pavlovve.cybersporttracker.domain.models.Match;
import ru.mirea.pavlovve.cybersporttracker.domain.models.Team;
import ru.mirea.pavlovve.cybersporttracker.presentation.AppContainer;
import ru.mirea.pavlovve.cybersporttracker.presentation.LoginActivity;
import ru.mirea.pavlovve.cybersporttracker.presentation.common.RegionNames;

public class TeamDetailsFragment extends Fragment {

    private static final String ARG_TEAM_ID = "arg_team_id";

    private TeamDetailsViewModel viewModel;
    private View root;
    private boolean errorShown;
    private boolean authorized;

    private View contentView;
    private CircularProgressIndicator progressView;

    public static TeamDetailsFragment newInstance(int teamId) {
        Bundle arguments = new Bundle();
        arguments.putInt(ARG_TEAM_ID, teamId);
        TeamDetailsFragment fragment = new TeamDetailsFragment();
        fragment.setArguments(arguments);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_team_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        root = view;

        int teamId = requireArguments().getInt(ARG_TEAM_ID, -1);
        if (teamId <= 0) {
            getParentFragmentManager().popBackStack();
            return;
        }

        AppContainer container = AppContainer.get(requireContext());
        viewModel = new ViewModelProvider(this,
                new TeamDetailsViewModelFactory(container, teamId))
                .get(TeamDetailsViewModel.class);

        contentView = view.findViewById(R.id.detailsContent);
        progressView = view.findViewById(R.id.progressDetails);

        view.findViewById(R.id.buttonBack).setOnClickListener(v ->
                getParentFragmentManager().popBackStack());
        view.findViewById(R.id.buttonFavoriteDetails).setOnClickListener(v -> {
            if (authorized) {
                viewModel.toggleFavorite();
            } else {
                startActivity(new Intent(requireContext(), LoginActivity.class));
            }
        });

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) requireActivity()).setBottomNavVisible(false);
        }

        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
        viewModel.getMessage().observe(getViewLifecycleOwner(), messageRes ->
                Snackbar.make(view, messageRes, Snackbar.LENGTH_LONG).show());
    }

    private void render(TeamDetailsUiState uiState) {
        progressView.setVisibility(uiState.isLoading() ? View.VISIBLE : View.GONE);
        contentView.setVisibility(uiState.isLoading() || uiState.hasError()
                ? View.INVISIBLE
                : View.VISIBLE);

        if (uiState.hasError()) {
            if (!errorShown) {
                errorShown = true;
                Snackbar.make(root, R.string.teams_error_title, Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.action_retry, v -> viewModel.retry())
                        .show();
            }
            return;
        }
        errorShown = false;

        if (uiState.isNotFound()) {
            getParentFragmentManager().popBackStack();
            return;
        }
        Team team = uiState.getTeam();
        if (team == null) {
            return;
        }

        authorized = uiState.isAuthorized();
        bindLogo(team);
        ((TextView) root.findViewById(R.id.textDetailTag)).setText(team.getTag());
        ((TextView) root.findViewById(R.id.textDetailName)).setText(team.getName());
        ((TextView) root.findViewById(R.id.textDetailMeta)).setText(buildMeta(team));

        bindPlayers(team);
        bindMatches(uiState.getMatches());
        bindInfo(team);
        bindFavoriteButton(uiState);
    }

    /** Логотип команды загружается Picasso из сети с заглушкой и обработкой ошибки. */
    private void bindLogo(Team team) {
        ImageView logoView = root.findViewById(R.id.imageDetailLogo);
        String logoUrl = team.getLogoUrl();
        if (logoUrl == null || logoUrl.isEmpty()) {
            Picasso.get().cancelRequest(logoView);
            logoView.setImageResource(R.drawable.logo_team_placeholder);
            return;
        }
        Picasso.get()
                .load(logoUrl)
                .placeholder(R.drawable.logo_team_placeholder)
                .error(R.drawable.logo_team_placeholder)
                .resize(192, 192)
                .onlyScaleDown()
                .centerInside()
                .into(logoView);
    }

    private String buildMeta(Team team) {
        String region = RegionNames.display(team.getCountry());
        String league = team.getLeague();
        if (league == null || league.isEmpty()) {
            return region;
        }
        return region + " · " + league;
    }

    private void bindPlayers(Team team) {
        LinearLayout container = root.findViewById(R.id.playersContainer);
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        List<String> players = team.getPlayers();
        if (players.isEmpty()) {
            addEmptyRow(container, R.string.team_players_empty);
            return;
        }
        for (int i = 0; i < players.size(); i++) {
            View row = inflater.inflate(R.layout.item_player, container, false);
            ((TextView) row.findViewById(R.id.textPlayerIndex))
                    .setText(String.valueOf(i + 1));
            ((TextView) row.findViewById(R.id.textPlayerNickname))
                    .setText(players.get(i));
            container.addView(row);
        }
    }

    private void bindMatches(List<Match> matches) {
        LinearLayout container = root.findViewById(R.id.matchesContainer);
        container.removeAllViews();
        if (matches.isEmpty()) {
            addEmptyRow(container, R.string.team_matches_empty);
            return;
        }
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (Match match : matches) {
            View row = inflater.inflate(R.layout.item_match_compact, container, false);
            ((TextView) row.findViewById(R.id.textMatchTitle)).setText(
                    match.getHomeTeam().getTag() + " vs " + match.getAwayTeam().getTag());
            String score = Match.STATUS_SCHEDULED.equals(match.getStatus())
                    ? match.getStartTime()
                    : match.getHomeScore() + ":" + match.getAwayScore();
            ((TextView) row.findViewById(R.id.textMatchMeta)).setText(
                    String.format(Locale.getDefault(), "%s · %s · %s",
                            match.getTournamentName(), score, match.getStatus()));
            container.addView(row);
        }
    }

    private void bindInfo(Team team) {
        LinearLayout container = root.findViewById(R.id.infoContainer);
        container.removeAllViews();
        addInfoRow(container, R.drawable.ic_flag, R.string.team_info_country,
                RegionNames.display(team.getCountry()));
        addInfoRow(container, R.drawable.ic_rank, R.string.team_info_league,
                team.getLeague() == null || team.getLeague().isEmpty()
                        ? "—"
                        : team.getLeague());
        addInfoRow(container, R.drawable.ic_image, R.string.team_info_logo,
                getString(R.string.team_info_logo_value));
    }

    private void bindFavoriteButton(TeamDetailsUiState uiState) {
        MaterialButton button = root.findViewById(R.id.buttonFavoriteDetails);
        if (!uiState.isAuthorized()) {
            button.setText(R.string.teams_login_hint);
            button.setIconResource(R.drawable.ic_lock);
            button.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.surface_elevated)));
            button.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            button.setIconTint(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.text_secondary)));
            button.setStrokeColor(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.border)));
            button.setStrokeWidth(getResources().getDimensionPixelSize(R.dimen.stroke_width));
            return;
        }
        if (uiState.isFavorite()) {
            button.setText(R.string.team_in_favorites);
            button.setIconResource(R.drawable.ic_favorite);
            button.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.surface_elevated)));
            button.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
            button.setIconTint(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.primary)));
            button.setStrokeColor(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.primary)));
            button.setStrokeWidth(getResources().getDimensionPixelSize(R.dimen.stroke_width));
        } else {
            button.setText(R.string.team_add_favorite);
            button.setIconResource(R.drawable.ic_favorite_border);
            button.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.primary)));
            button.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            button.setIconTint(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.white)));
            button.setStrokeWidth(0);
        }
    }

    private void addInfoRow(LinearLayout container, int iconRes, int labelRes, String value) {
        View row = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_info_row, container, false);
        ((ImageView) row.findViewById(R.id.imageInfoIcon)).setImageResource(iconRes);
        ((TextView) row.findViewById(R.id.textInfoLabel)).setText(labelRes);
        ((TextView) row.findViewById(R.id.textInfoValue)).setText(value);
        container.addView(row);
    }

    private void addEmptyRow(LinearLayout container, int textRes) {
        TextView textView = new TextView(requireContext());
        textView.setText(textRes);
        textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        textView.setTextSize(14);
        int padding = getResources().getDimensionPixelSize(R.dimen.spacing_12);
        textView.setPadding(0, padding, 0, padding);
        container.addView(textView);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) requireActivity()).setBottomNavVisible(true);
        }
        root = null;
        contentView = null;
        progressView = null;
    }
}

