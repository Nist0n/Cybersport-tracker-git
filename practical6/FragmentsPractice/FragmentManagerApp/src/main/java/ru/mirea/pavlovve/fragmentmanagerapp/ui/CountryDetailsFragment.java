package ru.mirea.pavlovve.fragmentmanagerapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import ru.mirea.pavlovve.fragmentmanagerapp.R;

/**
 * Второй фрагмент — детали выбранной страны. Получает данные из того же
 * Activity-scoped {@link CountryViewModel} и перерисовывается при выборе.
 */
public class CountryDetailsFragment extends Fragment {

    private View hintView;
    private View contentView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_country_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        hintView = view.findViewById(R.id.textDetailsHint);
        contentView = view.findViewById(R.id.detailsContent);

        CountryViewModel viewModel = new ViewModelProvider(requireActivity())
                .get(CountryViewModel.class);
        viewModel.getSelectedCountry().observe(getViewLifecycleOwner(), this::render);
    }

    private void render(Country country) {
        if (country == null) {
            hintView.setVisibility(View.VISIBLE);
            contentView.setVisibility(View.GONE);
            return;
        }
        hintView.setVisibility(View.GONE);
        contentView.setVisibility(View.VISIBLE);

        View view = requireView();
        ((TextView) view.findViewById(R.id.textDetailCode)).setText(country.getCode());
        ((TextView) view.findViewById(R.id.textDetailName)).setText(country.getName());
        ((TextView) view.findViewById(R.id.textDetailCapital))
                .setText(getString(R.string.details_capital, country.getCapital()));

        bindRow(view, R.id.rowRegion, R.string.info_region, country.getRegion());
        bindRow(view, R.id.rowPopulation, R.string.info_population,
                getString(R.string.value_population, country.getPopulation()));
        bindRow(view, R.id.rowArea, R.string.info_area,
                getString(R.string.value_area, country.getArea()));
        bindRow(view, R.id.rowLanguage, R.string.info_language, country.getLanguage());
        bindRow(view, R.id.rowCurrency, R.string.info_currency, country.getCurrency());

        ((TextView) view.findViewById(R.id.textDetailDescription))
                .setText(country.getDescription());
    }

    private void bindRow(View parent, int rowId, int labelRes, String value) {
        View row = parent.findViewById(rowId);
        ((TextView) row.findViewById(R.id.textInfoLabel)).setText(labelRes);
        ((TextView) row.findViewById(R.id.textInfoValue)).setText(value);
    }
}
