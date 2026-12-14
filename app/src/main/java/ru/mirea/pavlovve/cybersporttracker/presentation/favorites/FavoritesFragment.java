package ru.mirea.pavlovve.cybersporttracker.presentation.favorites;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ru.mirea.pavlovve.cybersporttracker.MainActivity;
import ru.mirea.pavlovve.cybersporttracker.R;
import ru.mirea.pavlovve.cybersporttracker.domain.models.Team;
import ru.mirea.pavlovve.cybersporttracker.presentation.AppContainer;
import ru.mirea.pavlovve.cybersporttracker.presentation.teams.TeamListItem;
import ru.mirea.pavlovve.cybersporttracker.presentation.teams.TeamsAdapter;

/**
 * Экран избранных команд. Показывает, что разные вкладки — это разные
 * фрагменты, работающие с собственными ViewModel.
 */
public class FavoritesFragment extends Fragment implements TeamsAdapter.Listener {

    private FavoritesViewModel viewModel;
    private TeamsAdapter adapter;
    private RecyclerView recyclerView;
    private View emptyView;
    private MaterialCardView guestCard;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        AppContainer container = AppContainer.get(requireContext());
        viewModel = new ViewModelProvider(requireActivity(),
                new FavoritesViewModelFactory(container)).get(FavoritesViewModel.class);

        recyclerView = view.findViewById(R.id.recyclerFavorites);
        emptyView = view.findViewById(R.id.emptyFavorites);
        guestCard = view.findViewById(R.id.cardFavoritesGuest);

        adapter = new TeamsAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        view.findViewById(R.id.buttonFavoritesLogin).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) requireActivity()).openLogin();
            }
        });

        guestCard.setVisibility(viewModel.isAuthorized() ? View.GONE : View.VISIBLE);
        if (!viewModel.isAuthorized()) {
            recyclerView.setVisibility(View.INVISIBLE);
            emptyView.setVisibility(View.GONE);
        }

        viewModel.getFavoriteTeams().observe(getViewLifecycleOwner(), this::render);
    }

    private void render(List<Team> teams) {
        if (!viewModel.isAuthorized()) {
            return;
        }
        List<TeamListItem> items = new ArrayList<>();
        if (teams != null) {
            for (Team team : teams) {
                items.add(new TeamListItem(team, true, true));
            }
        } else {
            items = Collections.emptyList();
        }
        adapter.submitList(items);
        boolean empty = items.isEmpty();
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(empty ? View.INVISIBLE : View.VISIBLE);
    }

    @Override
    public void onTeamClick(Team team) {
        NavController navController = Navigation.findNavController(requireView());
        Bundle arguments = new Bundle();
        arguments.putInt("teamId", team.getId());
        navController.navigate(R.id.action_favorites_to_details, arguments);
    }

    @Override
    public void onFavoriteClick(Team team) {
        viewModel.remove(team);
    }
}
