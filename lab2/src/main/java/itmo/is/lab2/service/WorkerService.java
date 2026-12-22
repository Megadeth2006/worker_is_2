package itmo.is.lab2.service;

import itmo.is.lab2.dto.PageResponse;
import itmo.is.lab2.dto.RatingGroupDto;
import itmo.is.lab2.dto.WorkerRequest;
import itmo.is.lab2.exception.AppException;
import itmo.is.lab2.model.Worker;
import itmo.is.lab2.repository.WorkerRepository;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.ws.rs.core.Response.Status;
import java.util.List;
import java.util.Map;

@Stateless
public class WorkerService {

    @Inject private WorkerRepository workerRepo;
    @Inject private AuxiliaryService auxService;
    @Inject private IsolationService isolationService;

   // чтение у нас по дефолту read uncommited
    public PageResponse<Worker> getWorkers(int page, int size, String sortBy, String sortDir, Map<String, String> filters) {
        if (page < 0) page = 0;
        if (size <= 0 || size > 100) size = 10;
        return workerRepo.findAll(page, size, sortBy, sortDir, filters);
    }

    public Worker getWorkerById(Long id) {
        Worker w = workerRepo.findById(id);
        if (w == null) {
            throw new AppException(Status.NOT_FOUND, "Сотрудник с ID " + id + " не найден");
        }
        return w;
    }

    // создание с программной уникальностью (name, position, organization) - SERIALIZABLE (переключается через IsolationConfig для JMeter)
    public Worker createWorker(WorkerRequest req) {
        isolationService.applyCurrentIsolation();
        String trimmedName = req.getName().trim();
        if (workerRepo.existsByComposite(trimmedName, req.getPosition(), req.getOrganizationId())) {
            throw new AppException(Status.CONFLICT,
                    "Сотрудник '" + trimmedName + "' на должности " + req.getPosition() + " в этой организации уже существует");
        }
        Worker w = new Worker();
        applyRequest(w, req);
        return workerRepo.save(w);
    }

    // обновление с проверкой уникальности - SERIALIZABLE (переключается через IsolationConfig для JMeter)
    public Worker updateWorker(Long id, WorkerRequest req) {
        isolationService.applyCurrentIsolation();
        Worker w = getWorkerById(id);
        String trimmedName = req.getName().trim();
        if (workerRepo.existsByCompositeAndIdNot(trimmedName, req.getPosition(), req.getOrganizationId(), id)) {
            throw new AppException(Status.CONFLICT,
                    "Сотрудник '" + trimmedName + "' на должности " + req.getPosition() + " в этой организации уже существует");
        }
        applyRequest(w, req);
        return workerRepo.update(w);
    }

    // удаление существующей строки по id - REPEATABLE_READ (защита от lost update)
    public void deleteWorker(Long id) {
        isolationService.applyIsolation(IsolationLevel.REPEATABLE_READ);
        Worker w = getWorkerById(id);
        workerRepo.delete(w);
    }

    private void applyRequest(Worker w, WorkerRequest req) {
        w.setName(req.getName().trim());
        w.setCoordinates(auxService.getCoordinates(req.getCoordinatesId()));
        w.setOrganization(auxService.getOrganization(req.getOrganizationId()));
        w.setSalary(req.getSalary());
        w.setRating(req.getRating());
        w.setPosition(req.getPosition());
        w.setStatus(req.getStatus());
        w.setPerson(auxService.getPerson(req.getPersonId()));
    }

    // читающие спец-функции - READ_COMMITTED
    public List<RatingGroupDto> groupByRating() { return workerRepo.groupByRating(); }
    public long countByRating(int rating) { return workerRepo.countByRating(rating); }
    public List<Integer> getUniqueRatings() { return workerRepo.getUniqueRatings(); }

    // модификация существующей строки по ID - REPEATABLE_READ
    public void moveWorker(long workerId, long newOrgId) {
        isolationService.applyIsolation(IsolationLevel.REPEATABLE_READ);
        Worker worker = getWorkerById(workerId);
        if (worker.getOrganization().getId().equals(newOrgId)) {
            throw new AppException(Status.BAD_REQUEST, "Сотрудник уже состоит в этой организации");
        }
        auxService.getOrganization(newOrgId);
        workerRepo.moveWorkerToOrganization(workerId, newOrgId);
    }

    public double indexSalary(long workerId, double coeff) {
        isolationService.applyIsolation(IsolationLevel.REPEATABLE_READ);
        if (coeff <= 0) {
            throw new AppException(Status.BAD_REQUEST, "Коэффициент индексации должен быть больше 0");
        }
        getWorkerById(workerId);
        return workerRepo.indexWorkerSalary(workerId, coeff);
    }
}