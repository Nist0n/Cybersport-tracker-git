package ru.mirea.pavlovve.cybersporttracker.presentation.profile;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ru.mirea.pavlovve.cybersporttracker.domain.models.Team;
import ru.mirea.pavlovve.cybersporttracker.domain.models.User;
import ru.mirea.pavlovve.cybersporttracker.domain.usecase.GetUserProfileUseCase;
import ru.mirea.pavlovve.cybersporttracker.domain.usecase.LogoutUseCase;
import ru.mirea.pavlovve.cybersporttracker.presentation.common.SingleLiveEvent;

public class ProfileViewModel extends ViewModel {

    private final User user;
    private final LogoutUseCase logoutUseCase;
    private final MediatorLiveData<Integer> favoritesCount = new MediatorLiveData<>();
    private final SingleLiveEvent<Boolean> loggedOut = new SingleLiveEvent<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public ProfileViewModel(GetUserProfileUseCase getUserProfileUseCase,
                            LogoutUseCase logoutUseCase,
                            LiveData<List<Team>> favoriteTeams) {
        this.user = getUserProfileUseCase.execute();
        this.logoutUseCase = logoutUseCase;
        favoritesCount.setValue(0);
        favoritesCount.addSource(favoriteTeams, teams ->
                favoritesCount.setValue(teams == null ? 0 : teams.size()));
    }

    public User getUser() {
        return user;
    }

    public boolean isAuthorized() {
        return user != null;
    }

    public LiveData<Integer> getFavoritesCount() {
        return favoritesCount;
    }

    public LiveData<Boolean> getLoggedOut() {
        return loggedOut;
    }

    public void logout() {
        executor.execute(() -> {
            logoutUseCase.execute();
            loggedOut.postValue(true);
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdownNow();
    }
}
