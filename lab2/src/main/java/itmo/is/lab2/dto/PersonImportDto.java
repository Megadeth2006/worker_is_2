package itmo.is.lab2.dto;

import itmo.is.lab2.model.Color;
import itmo.is.lab2.model.Country;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

public class PersonImportDto {
    @NotNull(message = "Цвет глаз обязателен")
    private Color eyeColor;

    private Color hairColor;

    @NotNull(message = "Локация персоны обязательна")
    @Valid
    private LocationRequest location;

    @NotNull(message = "Вес обязателен")
    @Positive(message = "Вес должен быть > 0")
    private Double weight;

    private Country nationality;

    public Color getEyeColor() { return eyeColor; }
    public void setEyeColor(Color eyeColor) { this.eyeColor = eyeColor; }
    public Color getHairColor() { return hairColor; }
    public void setHairColor(Color hairColor) { this.hairColor = hairColor; }
    public LocationRequest getLocation() { return location; }
    public void setLocation(LocationRequest location) { this.location = location; }
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
    public Country getNationality() { return nationality; }
    public void setNationality(Country nationality) { this.nationality = nationality; }
}