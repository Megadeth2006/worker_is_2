package itmo.is.lab2.dto;

import itmo.is.lab2.model.Position;
import itmo.is.lab2.model.Status;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

public class WorkerImportDto {
    @NotNull(message = "Имя сотрудника не может быть null")
    @NotBlank(message = "Имя сотрудника не может быть пустым")
    private String name;

    @NotNull(message = "Координаты обязательны")
    @Valid
    private CoordinatesRequest coordinates;

    @NotNull(message = "Организация обязательна")
    @Valid
    private OrganizationImportDto organization;

    @NotNull(message = "Зарплата обязательна")
    @Positive(message = "Зарплата должна быть > 0")
    private Double salary;

    @NotNull(message = "Рейтинг обязателен")
    @Positive(message = "Рейтинг должен быть > 0")
    private Integer rating;

    @NotNull(message = "Должность обязательна")
    private Position position;

    private Status status;

    @NotNull(message = "Персона обязательна")
    @Valid
    private PersonImportDto person;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public CoordinatesRequest getCoordinates() { return coordinates; }
    public void setCoordinates(CoordinatesRequest coordinates) { this.coordinates = coordinates; }
    public OrganizationImportDto getOrganization() { return organization; }
    public void setOrganization(OrganizationImportDto organization) { this.organization = organization; }
    public Double getSalary() { return salary; }
    public void setSalary(Double salary) { this.salary = salary; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public Position getPosition() { return position; }
    public void setPosition(Position position) { this.position = position; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public PersonImportDto getPerson() { return person; }
    public void setPerson(PersonImportDto person) { this.person = person; }
}