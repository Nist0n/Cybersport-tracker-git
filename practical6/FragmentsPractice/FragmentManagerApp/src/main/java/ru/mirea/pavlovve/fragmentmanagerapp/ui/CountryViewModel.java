package ru.mirea.pavlovve.fragmentmanagerapp.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

/**
 * Общий ViewModel для двух фрагментов.
 *
 * <p>Список и детали живут в одной Activity, поэтому ViewModel берётся
 * с уровнем Activity: выбранная страна переживает поворот экрана и
 * обновляет оба фрагмента.</p>
 */
public class CountryViewModel extends ViewModel {

    private final MutableLiveData<Country> selectedCountry =
            new MutableLiveData<>(CountryCatalog.all().get(0));

    public LiveData<Country> getSelectedCountry() {
        return selectedCountry;
    }

    public void select(Country country) {
        selectedCountry.setValue(country);
    }
}
