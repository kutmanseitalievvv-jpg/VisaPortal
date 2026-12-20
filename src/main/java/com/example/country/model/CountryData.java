package com.example.country.model;

public class CountryData {
    private String id;
    private String name;
    private String capital;
    private String continent;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCapital() { return capital; }
    public void setCapital(String capital) { this.capital = capital; }
    public String getContinent() { return continent; }
    public void setContinent(String continent) { this.continent = continent; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof CountryData)) return false;
        CountryData other = (CountryData) obj;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}
