package br.com.fatecmogidascruzes.bookstore.core.exceptions;

import br.com.fatecmogidascruzes.bookstore.core.simulation.SimulationController;
import jakarta.servlet.RequestDispatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.webmvc.error.DefaultErrorAttributes;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;
import java.util.UUID;

/**
 * Atributos enviados para templates/error.html (e para o JSON de erro das rotas de API).
 * Gera um código de referência por erro e registra no log com o mesmo código,
 * para que o erro visto na tela possa ser localizado no log.
 */
@Component
public class AppErrorAttributes extends DefaultErrorAttributes {

    private static final Logger log = LoggerFactory.getLogger(AppErrorAttributes.class);

    private final boolean showDetails;

    public AppErrorAttributes(@Value("${app.errors.show-details:false}") boolean showDetails) {
        this.showDetails = showDetails;
    }

    @Override
    public Map<String, Object> getErrorAttributes(WebRequest webRequest, ErrorAttributeOptions options) {
        Map<String, Object> attributes = super.getErrorAttributes(webRequest, options);
        String reference = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        attributes.put("reference", reference);

        int status = attributes.get("status") instanceof Integer s ? s : 500;
        Throwable error = getError(webRequest);
        Object path = attributes.get("path");

        if (status >= 500) {
            log.error("[ERRO {}] {} {}", reference, status, path, error);
        } else {
            log.warn("[ERRO {}] {} {} - {}", reference, status, path,
                    error != null ? error.getMessage() : webRequest.getAttribute(RequestDispatcher.ERROR_MESSAGE, RequestAttributes.SCOPE_REQUEST));
        }

        String accept = webRequest.getHeader("Accept");
        boolean isHtml = accept != null && accept.contains("text/html");
        if (isHtml) {
            attributes.put("role", webRequest.getAttribute(SimulationController.SESSION_ROLE_KEY, RequestAttributes.SCOPE_SESSION));
            attributes.put("userMessage", resolveUserMessage(status, error, webRequest));
            attributes.put("showDetails", showDetails);
            if (showDetails && error != null) {
                Throwable root = rootCause(error);
                attributes.put("exceptionType", root.getClass().getName());
                attributes.put("exceptionMessage", root.getMessage());
            }
        }
        return attributes;
    }

    /** Causa mais interna (ex.: o erro de SpEL dentro do ServletException de um template quebrado). */
    private static Throwable rootCause(Throwable error) {
        Throwable current = error;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current;
    }

    /** Mensagem exibida ao usuário: só mensagens do próprio sistema (regras de negócio), nunca mensagens técnicas. */
    private String resolveUserMessage(int status, Throwable error, WebRequest webRequest) {
        if (error instanceof IllegalArgumentException && status < 500) {
            return error.getMessage();
        }
        if (status == 403) {
            Object servletMessage = webRequest.getAttribute(RequestDispatcher.ERROR_MESSAGE, RequestAttributes.SCOPE_REQUEST);
            return servletMessage != null ? servletMessage.toString() : null;
        }
        return null;
    }
}
