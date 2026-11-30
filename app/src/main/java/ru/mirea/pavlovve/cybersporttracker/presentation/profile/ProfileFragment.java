package ru.mirea.pavlovve.cybersporttracker.presentation.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.util.Locale;

import ru.mirea.pavlovve.cybersporttracker.MainActivity;
import ru.mirea.pavlovve.cybersporttracker.R;
import ru.mirea.pavlovve.cybersporttracker.domain.models.User;
import ru.mirea.pavlovve.cybersporttracker.presentation.AppContainer;
import ru.mirea.pavlovve.cybersporttracker.presentation.LoginActivity;

public class ProfileFragment extends Fragment {

    private ProfileViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        AppContainer container = AppContainer.get(requireContext());
        viewModel = new ViewModelProvider(requireActivity(),
                new ProfileViewModelFactory(container)).get(ProfileViewModel.class);

        view.findViewById(R.id.buttonProfileSignIn).setOnClickListener(v -> openLogin());
        view.findViewById(R.id.buttonProfileLogout).setOnClickListener(v -> viewModel.logout());

        View guestCard = view.findViewById(R.id.cardProfileGuest);
        View authorizedContent = view.findViewById(R.id.profileAuthorizedContent);
        guestCard.setVisibility(viewModel.isAuthorized() ? View.GONE : View.VISIBLE);
        authorizedContent.setVisibility(viewModel.isAuthorized() ? View.VISIBLE : View.GONE);

        User user = viewModel.getUser();
        if (user != null) {
            bindUser(view, user);
        }

        viewModel.getFavoritesCount().observe(getViewLifecycleOwner(), count ->
                setRow(view, R.id.rowFavorites,
                        getString(R.string.profile_row_favorites),
                        String.valueOf(count == null ? 0 : count)));

        viewModel.getLoggedOut().observe(getViewLifecycleOwner(), loggedOut -> {
            if (Boolean.TRUE.equals(loggedOut)) {
                openLogin();
                requireActivity().finish();
            }
        });
    }

    private void bindUser(View view, User user) {
        TextView avatar = view.findViewById(R.id.textProfileAvatar);
        String nickname = user.getNickname() == null || user.getNickname().isEmpty()
                ? "?"
                : user.getNickname();
        avatar.setText(nickname.substring(0, 1).toUpperCase(Locale.getDefault()));

        ((TextView) view.findViewById(R.id.textProfileNickname)).setText(nickname);
        ((TextView) view.findViewById(R.id.textProfileEmail)).setText(user.getEmail());

        setRow(view, R.id.rowLogin, getString(R.string.profile_row_login), user.getLogin());
        setRow(view, R.id.rowEmail, getString(R.string.profile_row_email), user.getEmail());
    }

    private void setRow(View parent, int rowId, String label, String value) {
        View row = parent.findViewById(rowId);
        ((TextView) row.findViewById(R.id.textProfileRowLabel)).setText(label);
        ((TextView) row.findViewById(R.id.textProfileRowValue)).setText(value);
    }

    private void openLogin() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) requireActivity()).openLogin();
        } else {
            startActivity(new Intent(requireContext(), LoginActivity.class));
        }
    }
}
