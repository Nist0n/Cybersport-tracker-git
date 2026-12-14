package ru.mirea.pavlovve.bottomnavigationapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

/**
 * Универсальный экран раздела. Содержимое выбирается по идентификатору
 * текущего destination из навигационного графа.
 */
public class SectionFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_section, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView title = view.findViewById(R.id.textSectionTitle);
        TextView subtitle = view.findViewById(R.id.textSectionSubtitle);
        int id = Navigation.findNavController(view).getCurrentDestination().getId();
        if (id == R.id.matchesFragment) {
            title.setText(R.string.matches_title);
            subtitle.setText(R.string.matches_subtitle);
        } else if (id == R.id.ratingFragment) {
            title.setText(R.string.rating_title);
            subtitle.setText(R.string.rating_subtitle);
        } else if (id == R.id.profileFragment) {
            title.setText(R.string.profile_title);
            subtitle.setText(R.string.profile_subtitle);
        } else {
            title.setText(R.string.home_title);
            subtitle.setText(R.string.home_subtitle);
        }
    }
}
