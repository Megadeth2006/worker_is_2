package itmo.is.lab2.service;

import itmo.is.lab2.dto.*;
import itmo.is.lab2.exception.AppException;
import itmo.is.lab2.model.*;
import itmo.is.lab2.repository.AuxiliaryRepository;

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
    @Inject private itmo.is.lab2.repository.WorkerRepository workerRepo;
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

        Set<String> batchWorkerKeys = new HashSet<>();
        Set<String> batchOrgKeys = new HashSet<>();
        Set<String> batchCoordKeys = new HashSet<>();
        Set<String> batchLocationKeys = new HashSet<>();
        Set<String> batchAddressKeys = new HashSet<>();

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

            // 1. Уникальность Coordinates (x, y)
            CoordinatesRequest cDto = item.getCoordinates();
            String coordKey = cDto.getX() + "|" + cDto.getY();
            if (!batchCoordKeys.add(coordKey) || auxRepo.existsCoordinates(cDto.getX(), cDto.getY())) {
                throw new AppException(Status.CONFLICT,
                        "Запись #" + rowNum + ": координаты (" + cDto.getX() + "; " + cDto.getY() + ") уже существуют");
            }

            // 2. Уникальность Organization (fullName, type) при fullName != null
            OrganizationImportDto orgDto = item.getOrganization();
            String orgFullName = (orgDto.getFullName() != null && !orgDto.getFullName().isBlank())
                    ? orgDto.getFullName().trim() : null;
            if (orgFullName != null) {
                String orgKey = orgFullName.toLowerCase() + "|" + orgDto.getType().name();
                if (!batchOrgKeys.add(orgKey) || auxRepo.existsOrgByFullNameAndType(orgFullName, orgDto.getType())) {
                    throw new AppException(Status.CONFLICT,
                            "Запись #" + rowNum + ": организация '" + orgFullName + "' с типом " + orgDto.getType() + " уже существует");
                }
            }

            // 3. Комплексная уникальность Worker (name, position, organization) внутри файла
            String workerName = item.getName().trim();
            String workerKey = workerName.toLowerCase() + "|" + item.getPosition().name() + "|"
                    + (orgFullName != null ? orgFullName.toLowerCase() : "") + "|" + orgDto.getType().name();
            if (!batchWorkerKeys.add(workerKey)) {
                throw new AppException(Status.CONFLICT,
                        "Запись #" + rowNum + ": дубликат сотрудника '" + workerName + "' на должности " + item.getPosition() + " в файле");
            }

            Coordinates coords = new Coordinates();
            coords.setX(cDto.getX());
            coords.setY(cDto.getY());
            auxRepo.saveCoordinates(coords);

            Address officialAddr = saveUniqueAddress(orgDto.getOfficialAddress(), rowNum, batchLocationKeys, batchAddressKeys);
            Address postalAddr = orgDto.getPostalAddress() != null
                    ? saveUniqueAddress(orgDto.getPostalAddress(), rowNum, batchLocationKeys, batchAddressKeys) : null;

            Organization org = new Organization();
            org.setOfficialAddress(officialAddr);
            org.setPostalAddress(postalAddr);
            org.setAnnualTurnover(orgDto.getAnnualTurnover());
            org.setEmployeesCount(orgDto.getEmployeesCount());
            org.setFullName(orgFullName);
            org.setType(orgDto.getType());
            auxRepo.saveOrganization(org);

            PersonImportDto pDto = item.getPerson();
            Location pLoc = saveUniqueLocation(pDto.getLocation(), rowNum, batchLocationKeys);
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

    private Address saveUniqueAddress(AddressImportDto dto, int rowNum, Set<String> batchLocs, Set<String> batchAddrs) {
        Location town = saveUniqueLocation(dto.getTown(), rowNum, batchLocs);
        String addrKey = dto.getZipCode().toLowerCase() + "|" + town.getX() + "|" + town.getY() + "|" + town.getZ();
        if (!batchAddrs.add(addrKey)) {
            throw new AppException(Status.CONFLICT, "Запись #" + rowNum + ": дубликат адреса " + dto.getZipCode() + " в файле");
        }
        Address addr = new Address();
        addr.setZipCode(dto.getZipCode());
        addr.setTown(town);
        return auxRepo.saveAddress(addr);
    }

    private Location saveUniqueLocation(LocationRequest req, int rowNum, Set<String> batchLocs) {
        String locKey = req.getX() + "|" + req.getY() + "|" + req.getZ();
        if (!batchLocs.add(locKey) || auxRepo.existsLocation(req.getX(), req.getY(), req.getZ())) {
            throw new AppException(Status.CONFLICT,
                    "Запись #" + rowNum + ": локация в точке (" + req.getX() + "; " + req.getY() + "; " + req.getZ() + ") уже существует");
        }
        Location l = new Location();
        l.setX(req.getX());
        l.setY(req.getY());
        l.setZ(req.getZ());
        l.setName(req.getName().trim());
        return auxRepo.saveLocation(l);
    }
}