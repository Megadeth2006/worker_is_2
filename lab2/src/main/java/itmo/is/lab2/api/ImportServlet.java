package itmo.is.lab2.api;

import itmo.is.lab2.dto.ErrorResponse;
import itmo.is.lab2.dto.ImportHistoryDto;
import itmo.is.lab2.exception.AppException;
import itmo.is.lab2.exception.GlobalExceptionMapper;
import itmo.is.lab2.model.AppUser;
import itmo.is.lab2.service.AuthService;
import itmo.is.lab2.service.ImportHistoryService;
import itmo.is.lab2.service.ImportService;
import itmo.is.lab2.websocket.UpdatesWebSocket;

import javax.inject.Inject;
import javax.json.bind.Jsonb;
import javax.json.bind.JsonbBuilder;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

@WebServlet("/import-file")
@MultipartConfig(maxFileSize = 10 * 1024 * 1024, maxRequestSize = 12 * 1024 * 1024)
public class ImportServlet extends HttpServlet {

    @Inject private AuthService authService;
    @Inject private ImportService importService;
    @Inject private ImportHistoryService historyService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");

        AppUser user;
        try {
            user = authService.authenticate(req.getHeader("Authorization"));
        } catch (AppException e) {
            writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED, new ErrorResponse(e.getMessage(), Collections.emptyList()));
            return;
        }

        try {
            Part filePart = req.getPart("file");
            if (filePart == null || filePart.getSize() == 0) {
                throw new AppException(javax.ws.rs.core.Response.Status.BAD_REQUEST, "Файл не прикреплён или пуст");
            }
            String jsonContent = new String(filePart.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

            int addedCount = importService.importFromJson(jsonContent);
            ImportHistoryDto history = historyService.recordSuccess(user.getId(), addedCount);
            UpdatesWebSocket.broadcast("workers");
            writeJson(resp, HttpServletResponse.SC_OK, history);

        } catch (Exception e) {
            int status = HttpServletResponse.SC_BAD_REQUEST;
            String message;
            Throwable root = GlobalExceptionMapper.unwrap(e);
            if (GlobalExceptionMapper.isSerializationFailure(e)) {
                status = HttpServletResponse.SC_CONFLICT;
                message = "Конфликт параллельного импорта (ошибка сериализации 40001), повторите операцию";
            } else if (root instanceof AppException) {
                status = ((AppException) root).getStatus().getStatusCode();
                message = root.getMessage();
            } else {
                message = root.getMessage() != null ? root.getMessage() : "Ошибка импорта файла";
            }

            historyService.recordFailure(user.getId(), message);
            UpdatesWebSocket.broadcast("import");
            writeJson(resp, status, new ErrorResponse(message, Collections.emptyList()));
        }
    }

    private void writeJson(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        try (Jsonb jsonb = JsonbBuilder.create()) {
            resp.getWriter().write(jsonb.toJson(body));
        } catch (Exception e) {
            resp.getWriter().write("{\"error\":\"JSON serialization error\"}");
        }
    }
}