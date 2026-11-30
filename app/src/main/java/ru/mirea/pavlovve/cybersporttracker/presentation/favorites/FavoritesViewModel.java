package ru.mirea.pavlovve.cybersporttracker.presentation.favorites;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ru.mirea.pavlovve.cybersporttracker.domain.models.Team;
import ru.mirea.pavlovve.cybersporttracker.domain.models.User;
import ru.mirea.pavlovve.cybersporttracker.domain.usecase.GetUserProfileUseCase;
import ru.mirea.pavlovve.cybersporttracker.domain.usecase.RemoveTeamFromFavoritesUseCase;

/**
 * Состояние экрана «Избранное»: список команд из Room и удаление из избранного.
 */
public class FavoritesViewModel extends ViewModel {

    private final User user;
    private final LiveData<List<Team>> favoriteTeams;
    private final RemoveTeamFromFavoritesUseCase removeTeamFromFavoritesUseCase;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public FavoritesViewModel(GetUserProfileUseCase getUserProfileUseCase,
                              RemoveTeamFromFavoritesUseCase removeTeamFromFavoritesUseCase,
                              LiveData<List<Team>> favoriteTeams) {
        this.user = getUserProfileUseCase.execute();
        this.removeTeamFromFavoritesUseCase = removeTeamFromFavoritesUseCase;
        this.favoriteTeams = favoriteTeams;
    }

    public User getUser() {
        return user;
    }

    public boolean isAuthorized() {
        return user != null;
    }

    public LiveData<List<Team>> getFavoriteTeams() {
        return favoriteTeams;
    }

    public void remove(Team team) {
        if (team == null || user == null) {
            return;
        }
        executor.execute(() -> removeTeamFromFavoritesUseCase.execute(team.getId()));
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdownNow();
    }
}
