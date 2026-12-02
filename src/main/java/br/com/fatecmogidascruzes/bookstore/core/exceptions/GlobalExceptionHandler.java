package br.com.fatecmogidascruzes.bookstore.core.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.io.IOException;
import java.util.NoSuchElementException;

/**
 * Tratamento global das exceções que escapam dos controllers.
 *
 * - Recurso inexistente            -> 404 (página de erro padrão ou JSON nas rotas de API)
 * - Regra de negócio em POST de tela -> volta para a tela de origem com a mensagem em "error"
 * - Regra de negócio em GET ou API -> 400
 * - Demais exceções seguem para o Spring Boot, que renderiza templates/error.html (500)
 *
 * Os códigos 400/404/405 de requisições mal formadas continuam com o tratamento padrão do Spring.
 */
@ControllerAdvice(basePackages = "br.com.fatecmogidascruzes.bookstore")
public class GlobalExceptionHandler {

    @ExceptionHandler({NotFoundException.class, NoSuchElementException.class})
    public void handleNotFound(RuntimeException exception, HttpServletResponse response) throws IOException {
        String message = exception instanceof NotFoundException ? exception.getMessage() : "Registro não encontrado.";
        response.sendError(HttpStatus.NOT_FOUND.value(), message);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleBusinessRule(IllegalArgumentException exception, HttpServletRequest request,
                                     HttpServletResponse response) throws IOException {
        boolean isApi = request.getRequestURI().contains("/api/");
        if ("POST".equalsIgnoreCase(request.getMethod()) && !isApi) {
            RequestContextUtils.getOutputFlashMap(request).put("error", exception.getMessage());
            String referer = request.getHeader("Referer");
            return "redirect:" + (referer != null && !referer.isBlank() ? referer : "/");
        }
        response.sendError(HttpStatus.BAD_REQUEST.value(), exception.getMessage());
        return null;
    }
}
