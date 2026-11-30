package ru.mirea.pavlovve.fragmentmanagerapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import ru.mirea.pavlovve.fragmentmanagerapp.R;

/**
 * Первый фрагмент — список стран. При выборе пишет значение в общий
 * {@link CountryViewModel}, который слушает фрагмент деталей.
 */
public class CountryListFragment extends Fragment {

    private CountryAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_country_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        CountryViewModel viewModel = new ViewModelProvider(requireActivity())
                .get(CountryViewModel.class);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerCountries);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CountryAdapter(viewModel::select);
        recyclerView.setAdapter(adapter);
        adapter.submitList(CountryCatalog.all());

        viewModel.getSelectedCountry().observe(getViewLifecycleOwner(),
                adapter::setSelected);
    }
}
