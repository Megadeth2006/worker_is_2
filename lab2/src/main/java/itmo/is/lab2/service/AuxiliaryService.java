package itmo.is.lab2.service;

import itmo.is.lab2.dto.*;
import itmo.is.lab2.exception.AppException;
import itmo.is.lab2.model.*;
import itmo.is.lab2.repository.AuxiliaryRepository;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.ws.rs.core.Response.Status;
import java.util.List;

@Stateless
public class AuxiliaryService {

    @Inject private AuxiliaryRepository repo;
    @Inject private IsolationService isolationService;

    //  location: уникальность (x, y, z)
    public List<Location> getAllLocations() { return repo.findAllLocations(); }
    public Location getLocation(Long id) {
        Location l = repo.findLocation(id);
        if (l == null) throw new AppException(Status.NOT_FOUND, "Локация с ID " + id + " не найдена");
        return l;
    }
    public Location createLocation(LocationRequest req) {
        isolationService.applyCurrentIsolation();
        if (repo.existsLocation(req.getX(), req.getY(), req.getZ())) {
            throw new AppException(Status.CONFLICT,
                    "Локация в точке (" + req.getX() + "; " + req.getY() + "; " + req.getZ() + ") уже существует");
        }
        Location l = new Location();
        applyLocation(l, req);
        return repo.saveLocation(l);
    }
    public Location updateLocation(Long id, LocationRequest req) {
        isolationService.applyCurrentIsolation();
        Location l = getLocation(id);
        if (repo.existsLocationAndIdNot(req.getX(), req.getY(), req.getZ(), id)) {
            throw new AppException(Status.CONFLICT,
                    "Локация в точке (" + req.getX() + "; " + req.getY() + "; " + req.getZ() + ") уже существует");
        }
        applyLocation(l, req);
        return repo.updateLocation(l);
    }
    public void deleteLocation(Long id) {
        isolationService.applyIsolation(IsolationLevel.REPEATABLE_READ);
        Location l = getLocation(id);
        long addrCnt = repo.countAddressesByLocation(id);
        long persCnt = repo.countPersonsByLocation(id);
        if (addrCnt > 0 || persCnt > 0) {
            throw new AppException(Status.CONFLICT,
                    "Невозможно удалить локацию: она используется в адресах (" + addrCnt + ") и/или персонах (" + persCnt + ")");
        }
        repo.deleteLocation(l);
    }
    private void applyLocation(Location l, LocationRequest req) {
        l.setX(req.getX());
        l.setY(req.getY());
        l.setZ(req.getZ());
        l.setName(req.getName().trim());
    }

    // address: уникальность (zipCode, town)
    public List<Address> getAllAddresses() { return repo.findAllAddresses(); }
    public Address getAddress(Long id) {
        Address a = repo.findAddress(id);
        if (a == null) throw new AppException(Status.NOT_FOUND, "Адрес с ID " + id + " не найден");
        return a;
    }
    public Address createAddress(AddressRequest req) {
        isolationService.applyCurrentIsolation();
        if (repo.existsAddress(req.getZipCode(), req.getTownId())) {
            throw new AppException(Status.CONFLICT,
                    "Адрес с индексом '" + req.getZipCode() + "' в этой локации уже существует");
        }
        Address a = new Address();
        applyAddress(a, req);
        return repo.saveAddress(a);
    }
    public Address updateAddress(Long id, AddressRequest req) {
        isolationService.applyCurrentIsolation();
        Address a = getAddress(id);
        if (repo.existsAddressAndIdNot(req.getZipCode(), req.getTownId(), id)) {
            throw new AppException(Status.CONFLICT,
                    "Адрес с индексом '" + req.getZipCode() + "' в этой локации уже существует");
        }
        applyAddress(a, req);
        return repo.updateAddress(a);
    }
    public void deleteAddress(Long id) {
        isolationService.applyIsolation(IsolationLevel.REPEATABLE_READ);
        Address a = getAddress(id);
        long orgCnt = repo.countOrganizationsByAddress(id);
        if (orgCnt > 0) {
            throw new AppException(Status.CONFLICT,
                    "Невозможно удалить адрес: на него ссылаются организации (" + orgCnt + ")");
        }
        repo.deleteAddress(a);
    }
    private void applyAddress(Address a, AddressRequest req) {
        a.setZipCode(req.getZipCode());
        a.setTown(getLocation(req.getTownId()));
    }

    // coordinates: уникальность (x, y)
    public List<Coordinates> getAllCoordinates() { return repo.findAllCoordinates(); }
    public Coordinates getCoordinates(Long id) {
        Coordinates c = repo.findCoordinates(id);
        if (c == null) throw new AppException(Status.NOT_FOUND, "Координаты с ID " + id + " не найдены");
        return c;
    }
    public Coordinates createCoordinates(CoordinatesRequest req) {
        isolationService.applyCurrentIsolation();
        if (repo.existsCoordinates(req.getX(), req.getY())) {
            throw new AppException(Status.CONFLICT,
                    "Координаты (" + req.getX() + "; " + req.getY() + ") уже существуют");
        }
        Coordinates c = new Coordinates();
        c.setX(req.getX());
        c.setY(req.getY());
        return repo.saveCoordinates(c);
    }
    public Coordinates updateCoordinates(Long id, CoordinatesRequest req) {
        isolationService.applyCurrentIsolation();
        Coordinates c = getCoordinates(id);
        if (repo.existsCoordinatesAndIdNot(req.getX(), req.getY(), id)) {
            throw new AppException(Status.CONFLICT,
                    "Координаты (" + req.getX() + "; " + req.getY() + ") уже существуют");
        }
        c.setX(req.getX());
        c.setY(req.getY());
        return repo.updateCoordinates(c);
    }
    public void deleteCoordinates(Long id) {
        isolationService.applyIsolation(IsolationLevel.REPEATABLE_READ);
        Coordinates c = getCoordinates(id);
        long workerCnt = repo.countWorkersByCoordinates(id);
        if (workerCnt > 0) {
            throw new AppException(Status.CONFLICT,
                    "Невозможно удалить координаты: к ним привязаны сотрудники (" + workerCnt + ")");
        }
        repo.deleteCoordinates(c);
    }

    // organization: уникальность (fullName, type)
    public List<Organization> getAllOrganizations() { return repo.findAllOrganizations(); }
    public Organization getOrganization(Long id) {
        Organization o = repo.findOrganization(id);
        if (o == null) throw new AppException(Status.NOT_FOUND, "Организация с ID " + id + " не найдена");
        return o;
    }
    public Organization createOrganization(OrganizationRequest req) {
        isolationService.applyCurrentIsolation();
        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            String fn = req.getFullName().trim();
            if (repo.existsOrgByFullNameAndType(fn, req.getType())) {
                throw new AppException(Status.CONFLICT,
                        "Организация '" + fn + "' с типом " + req.getType() + " уже существует");
            }
        }
        Organization o = new Organization();
        applyOrganization(o, req);
        return repo.saveOrganization(o);
    }
    public Organization updateOrganization(Long id, OrganizationRequest req) {
        isolationService.applyCurrentIsolation();
        Organization o = getOrganization(id);
        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            String fn = req.getFullName().trim();
            if (repo.existsOrgByFullNameAndTypeAndIdNot(fn, req.getType(), id)) {
                throw new AppException(Status.CONFLICT,
                        "Организация '" + fn + "' с типом " + req.getType() + " уже существует");
            }
        }
        applyOrganization(o, req);
        return repo.updateOrganization(o);
    }
    public void deleteOrganization(Long id) {
        isolationService.applyIsolation(IsolationLevel.REPEATABLE_READ);
        Organization o = getOrganization(id);
        long workerCnt = repo.countWorkersByOrganization(id);
        if (workerCnt > 0) {
            throw new AppException(Status.CONFLICT,
                    "Невозможно удалить организацию: в ней числятся сотрудники (" + workerCnt + ")");
        }
        repo.deleteOrganization(o);
    }
    private void applyOrganization(Organization o, OrganizationRequest req) {
        o.setOfficialAddress(getAddress(req.getOfficialAddressId()));
        o.setAnnualTurnover(req.getAnnualTurnover());
        o.setEmployeesCount(req.getEmployeesCount());
        o.setFullName(req.getFullName() != null && !req.getFullName().isBlank() ? req.getFullName().trim() : null);
        o.setType(req.getType());
        o.setPostalAddress(req.getPostalAddressId() != null ? getAddress(req.getPostalAddressId()) : null);
    }

    // person
    public List<Person> getAllPersons() { return repo.findAllPersons(); }
    public Person getPerson(Long id) {
        Person p = repo.findPerson(id);
        if (p == null) throw new AppException(Status.NOT_FOUND, "Персона с ID " + id + " не найдена");
        return p;
    }
    public Person createPerson(PersonRequest req) {
        isolationService.applyIsolation(IsolationLevel.REPEATABLE_READ);
        Person p = new Person();
        applyPerson(p, req);
        return repo.savePerson(p);
    }
    public Person updatePerson(Long id, PersonRequest req) {
        isolationService.applyIsolation(IsolationLevel.REPEATABLE_READ);
        Person p = getPerson(id);
        applyPerson(p, req);
        return repo.updatePerson(p);
    }
    public void deletePerson(Long id) {
        isolationService.applyIsolation(IsolationLevel.REPEATABLE_READ);
        Person p = getPerson(id);
        long workerCnt = repo.countWorkersByPerson(id);
        if (workerCnt > 0) {
            throw new AppException(Status.CONFLICT,
                    "Невозможно удалить персону: с ней связаны сотрудники (" + workerCnt + ")");
        }
        repo.deletePerson(p);
    }
    private void applyPerson(Person p, PersonRequest req) {
        p.setEyeColor(req.getEyeColor());
        p.setHairColor(req.getHairColor());
        p.setLocation(getLocation(req.getLocationId()));
        p.setWeight(req.getWeight());
        p.setNationality(req.getNationality());
    }
}