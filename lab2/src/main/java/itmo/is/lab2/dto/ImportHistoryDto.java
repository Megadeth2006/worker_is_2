package itmo.is.lab2.dto;

import itmo.is.lab2.model.ImportHistory;
import itmo.is.lab2.model.ImportStatus;
import java.util.Date;

public class ImportHistoryDto {
    private Long id;
    private ImportStatus status;
    private String username;
    private Integer addedCount;
    private String errorMessage;
    private Date createdAt;

    public ImportHistoryDto() {}
    public static ImportHistoryDto from(ImportHistory h) {
        ImportHistoryDto dto = new ImportHistoryDto();
        dto.id = h.getId();
        dto.status = h.getStatus();
        dto.username = h.getUser().getUsername();
        dto.addedCount = h.getAddedCount();
        dto.errorMessage = h.getErrorMessage();
        dto.createdAt = h.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ImportStatus getStatus() { return status; }
    public void setStatus(ImportStatus status) { this.status = status; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public Integer getAddedCount() { return addedCount; }
    public void setAddedCount(Integer addedCount) { this.addedCount = addedCount; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}