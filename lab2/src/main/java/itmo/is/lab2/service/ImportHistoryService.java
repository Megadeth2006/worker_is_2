package itmo.is.lab2.service;

import itmo.is.lab2.dto.ImportHistoryDto;
import itmo.is.lab2.model.AppUser;
import itmo.is.lab2.model.ImportHistory;
import itmo.is.lab2.model.ImportStatus;
import itmo.is.lab2.model.UserRole;
import itmo.is.lab2.repository.ImportHistoryRepository;
import itmo.is.lab2.repository.UserRepository;

import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;

@Stateless
public class ImportHistoryService {

    @Inject private ImportHistoryRepository historyRepo;
    @Inject private UserRepository userRepo;

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public ImportHistoryDto recordSuccess(Long userId, int addedCount) {
        ImportHistory h = new ImportHistory();
        h.setUser(userRepo.findById(userId));
        h.setStatus(ImportStatus.SUCCESS);
        h.setAddedCount(addedCount);
        historyRepo.save(h);
        return ImportHistoryDto.from(h);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public ImportHistoryDto recordFailure(Long userId, String errorMessage) {
        ImportHistory h = new ImportHistory();
        h.setUser(userRepo.findById(userId));
        h.setStatus(ImportStatus.FAILED);
        h.setAddedCount(null); // только для успешно завершённых!
        if (errorMessage != null && errorMessage.length() > 1900) {
            errorMessage = errorMessage.substring(0, 1900);
        }
        h.setErrorMessage(errorMessage);
        historyRepo.save(h);
        return ImportHistoryDto.from(h);
    }

    public List<ImportHistoryDto> getHistory(AppUser user) {
        List<ImportHistory> list = (user.getRole() == UserRole.ADMIN)
                ? historyRepo.findAll()
                : historyRepo.findByUserId(user.getId());
        return list.stream().map(ImportHistoryDto::from).collect(Collectors.toList());
    }
}