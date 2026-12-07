package itmo.is.lab2.service;

import itmo.is.lab2.dto.*;
import itmo.is.lab2.exception.AppException;
import itmo.is.lab2.model.*;
import itmo.is.lab2.repository.AuxiliaryRepository;
import itmo.is.lab2.repository.WorkerRepository;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.json.bind.Jsonb;
import javax.json.bind.JsonbBuilder;
import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import javax.ws.rs.core.Response.Status;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Stateless
public class ImportService {

    @Inject private IsolationService isolationService;
    @Inject private WorkerRepository workerRepo;
    @Inject private AuxiliaryRepository auxRepo;
    @Inject private Validator validator;

    public int importFromJson(String jsonContent) {
        isolationService.applyCurrentIsolation();

        WorkerImportDto[] items;
        try (Jsonb jsonb = JsonbBuilder.create()) {
            items = jsonb.fromJson(jsonContent, WorkerImportDto[].class);
        } catch (Exception e) {
            throw new AppException(Status.BAD_REQUEST, "Некорректный JSON файл: " + e.getMessage());
        }

        if (items == null || items.length == 0) {
            throw new AppException(Status.BAD_REQUEST, "Импортируемый файл пуст (ожидается непустой JSON-массив)");
        }

        Set<String> batchWorkerNames = new HashSet<>();
        Set<String> batchOrgNames = new HashSet<>();

        for (int i = 0; i < items.length; i++) {
            WorkerImportDto item = items[i];
            int rowNum = i + 1;

            if (item == null) {
                throw new AppException(Status.BAD_REQUEST, "Запись #" + rowNum + " равна null");
            }

            Set<ConstraintViolation<WorkerImportDto>> violations = validator.validate(item);
            if (!violations.isEmpty()) {
                String details = violations.stream()
                        .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                        .collect(Collectors.joining("; "));
                throw new AppException(Status.BAD_REQUEST, "Ошибка валидации в записи #" + rowNum + ": " + details);
            }

            // Программная уникальность Worker.name (в БД + внутри файла)
            String workerName = item.getName().trim();
            String workerKey = workerName.toLowerCase();
            if (!batchWorkerNames.add(workerKey) || workerRepo.existsByName(workerName)) {
                throw new AppException(Status.CONFLICT, "Запись #" + rowNum + ": сотрудник с именем '" + workerName + "' уже существует");
            }

            // Программная уникальность Organization.fullName (если не null)
            OrganizationImportDto orgDto = item.getOrganization();
            String orgFullName = (orgDto.getFullName() != null && !orgDto.getFullName().isBlank())
                    ? orgDto.getFullName().trim() : null;
            if (orgFullName != null) {
                String orgKey = orgFullName.toLowerCase();
                if (!batchOrgNames.add(orgKey) || auxRepo.existsOrganizationByFullName(orgFullName)) {
                    throw new AppException(Status.CONFLICT, "Запись #" + rowNum + ": организация с названием '" + orgFullName + "' уже существует");
                }
            }

            // Сохраняем граф вложенных объектов в той же транзакции
            Coordinates coords = new Coordinates();
            coords.setX(item.getCoordinates().getX());
            coords.setY(item.getCoordinates().getY());
            auxRepo.saveCoordinates(coords);

            Address officialAddr = saveAddress(orgDto.getOfficialAddress());
            Address postalAddr = orgDto.getPostalAddress() != null ? saveAddress(orgDto.getPostalAddress()) : null;

            Organization org = new Organization();
            org.setOfficialAddress(officialAddr);
            org.setPostalAddress(postalAddr);
            org.setAnnualTurnover(orgDto.getAnnualTurnover());
            org.setEmployeesCount(orgDto.getEmployeesCount());
            org.setFullName(orgFullName);
            org.setType(orgDto.getType());
            auxRepo.saveOrganization(org);

            PersonImportDto pDto = item.getPerson();
            Location pLoc = saveLocation(pDto.getLocation());
            Person person = new Person();
            person.setEyeColor(pDto.getEyeColor());
            person.setHairColor(pDto.getHairColor());
            person.setWeight(pDto.getWeight());
            person.setNationality(pDto.getNationality());
            person.setLocation(pLoc);
            auxRepo.savePerson(person);

            Worker w = new Worker();
            w.setName(workerName);
            w.setCoordinates(coords);
            w.setOrganization(org);
            w.setPerson(person);
            w.setSalary(item.getSalary());
            w.setRating(item.getRating());
            w.setPosition(item.getPosition());
            w.setStatus(item.getStatus());
            workerRepo.save(w);
        }

        return items.length;
    }

    private Address saveAddress(AddressImportDto dto) {
        Location town = saveLocation(dto.getTown());
        Address addr = new Address();
        addr.setZipCode(dto.getZipCode());
        addr.setTown(town);
        return auxRepo.saveAddress(addr);
    }

    private Location saveLocation(LocationRequest req) {
        Location l = new Location();
        l.setX(req.getX());
        l.setY(req.getY());
        l.setZ(req.getZ());
        l.setName(req.getName().trim());
        return auxRepo.saveLocation(l);
    }
}