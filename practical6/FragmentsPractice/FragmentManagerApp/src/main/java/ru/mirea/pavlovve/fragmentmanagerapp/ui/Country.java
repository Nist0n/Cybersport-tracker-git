package ru.mirea.pavlovve.fragmentmanagerapp.ui;

/** Модель страны для мастер-детального экрана практики №6. */
public class Country {

    private final String code;
    private final String name;
    private final String capital;
    private final String region;
    private final String population;
    private final String area;
    private final String language;
    private final String currency;
    private final String description;

    public Country(String code, String name, String capital, String region,
                   String population, String area, String language,
                   String currency, String description) {
        this.code = code;
        this.name = name;
        this.capital = capital;
        this.region = region;
        this.population = population;
        this.area = area;
        this.language = language;
        this.currency = currency;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getCapital() {
        return capital;
    }

    public String getRegion() {
        return region;
    }

    public String getPopulation() {
        return population;
    }

    public String getArea() {
        return area;
    }

    public String getLanguage() {
        return language;
    }

    public String getCurrency() {
        return currency;
    }

    public String getDescription() {
        return description;
    }
}
