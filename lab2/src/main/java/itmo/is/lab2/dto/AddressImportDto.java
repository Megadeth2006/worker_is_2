package itmo.is.lab2.dto;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

public class AddressImportDto {
    @NotNull(message = "Индекс (zipCode) обязателен")
    private String zipCode;

    @NotNull(message = "Город (town) обязателен")
    @Valid
    private LocationRequest town;

    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }
    public LocationRequest getTown() { return town; }
    public void setTown(LocationRequest town) { this.town = town; }
}