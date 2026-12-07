package itmo.is.lab2.dto;

import itmo.is.lab2.model.OrganizationType;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

public class OrganizationImportDto {
    @NotNull(message = "Официальный адрес (officialAddress) обязателен")
    @Valid
    private AddressImportDto officialAddress;

    @NotNull(message = "Годовой оборот обязателен")
    @Positive(message = "Годовой оборот должен быть > 0")
    private Double annualTurnover;

    @NotNull(message = "Количество сотрудников обязательно")
    @Positive(message = "Количество сотрудников должно быть > 0")
    private Long employeesCount;

    private String fullName;

    @NotNull(message = "Тип организации обязателен")
    private OrganizationType type;

    @Valid
    private AddressImportDto postalAddress;

    public AddressImportDto getOfficialAddress() { return officialAddress; }
    public void setOfficialAddress(AddressImportDto officialAddress) { this.officialAddress = officialAddress; }
    public Double getAnnualTurnover() { return annualTurnover; }
    public void setAnnualTurnover(Double annualTurnover) { this.annualTurnover = annualTurnover; }
    public Long getEmployeesCount() { return employeesCount; }
    public void setEmployeesCount(Long employeesCount) { this.employeesCount = employeesCount; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public OrganizationType getType() { return type; }
    public void setType(OrganizationType type) { this.type = type; }
    public AddressImportDto getPostalAddress() { return postalAddress; }
    public void setPostalAddress(AddressImportDto postalAddress) { this.postalAddress = postalAddress; }
}