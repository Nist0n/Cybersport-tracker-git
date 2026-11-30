package ru.mirea.pavlovve.cybersporttracker.presentation.favorites;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import ru.mirea.pavlovve.cybersporttracker.presentation.AppContainer;

public class FavoritesViewModelFactory implements ViewModelProvider.Factory {

    private final AppContainer container;

    public FavoritesViewModelFactory(AppContainer container) {
        this.container = container;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(FavoritesViewModel.class)) {
            return (T) new FavoritesViewModel(
                    container.profile(),
                    container.removeFromFavorites(),
                    container.observeFavoriteTeams()
            );
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}
