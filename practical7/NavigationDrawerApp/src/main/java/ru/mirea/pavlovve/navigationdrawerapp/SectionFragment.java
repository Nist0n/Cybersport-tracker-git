package ru.mirea.pavlovve.navigationdrawerapp;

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
        if (id == R.id.tournamentsFragment) {
            title.setText(R.string.tournaments_title);
            subtitle.setText(R.string.tournaments_subtitle);
        } else if (id == R.id.teamsFragment) {
            title.setText(R.string.teams_title);
            subtitle.setText(R.string.teams_subtitle);
        } else if (id == R.id.aboutFragment) {
            title.setText(R.string.about_title);
            subtitle.setText(R.string.about_subtitle);
        } else {
            title.setText(R.string.home_title);
            subtitle.setText(R.string.home_subtitle);
        }
    }
}
