package ru.mirea.pavlovve.fragmentmanagerapp.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ru.mirea.pavlovve.fragmentmanagerapp.R;

/** Список стран с подсветкой выбранного элемента. */
public class CountryAdapter extends RecyclerView.Adapter<CountryAdapter.CountryHolder> {

    public interface Listener {
        void onCountryClick(Country country);
    }

    private final List<Country> countries = new ArrayList<>();
    private final Listener listener;
    private Country selected;

    public CountryAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<Country> newCountries) {
        countries.clear();
        countries.addAll(newCountries);
        notifyDataSetChanged();
    }

    public void setSelected(Country country) {
        selected = country;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CountryHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_country, parent, false);
        return new CountryHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CountryHolder holder, int position) {
        Country country = countries.get(position);
        holder.name.setText(country.getName());
        holder.capital.setText(country.getCapital());
        holder.code.setText(country.getCode());
        holder.itemView.setSelected(selected == country);
        holder.itemView.setOnClickListener(v -> listener.onCountryClick(country));
    }

    @Override
    public int getItemCount() {
        return countries.size();
    }

    static class CountryHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView capital;
        final TextView code;

        CountryHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.textCountryName);
            capital = itemView.findViewById(R.id.textCountryCapital);
            code = itemView.findViewById(R.id.textCountryCode);
        }
    }
}
