package br.com.fatecmogidascruzes.bookstore.core.simulation;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Critério 3.b / 4.e / Cenário 7:
 * Restringe o acesso à análise gráfica de vendas somente ao perfil Administrador (ADMIN).
 * Caso outro perfil (ex.: CUSTOMER) tente acessar o gráfico ou sua API, retorna HTTP 403 Forbidden.
 */
@Component
public class AdminRoleInterceptor implements HandlerInterceptor {

    public static final String ACCESS_DENIED_MESSAGE =
            "Acesso negado. O histórico de vendas é restrito ao perfil Administrador.";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(true);

        String roleParam = request.getParameter("role");
        if (roleParam != null && !roleParam.isBlank()) {
            String normalized = SimulationController.ROLE_ADMIN.equalsIgnoreCase(roleParam)
                    ? SimulationController.ROLE_ADMIN
                    : SimulationController.ROLE_CUSTOMER;
            session.setAttribute(SimulationController.SESSION_ROLE_KEY, normalized);
        }

        String headerRole = request.getHeader("X-Simulation-Role");
        String sessionRole = (String) session.getAttribute(SimulationController.SESSION_ROLE_KEY);
        String effectiveRole = (headerRole != null && !headerRole.isBlank()) ? headerRole : sessionRole;

        // Se nenhum perfil foi definido ainda na sessão, assume ADMIN quando acessa diretamente a rota de admin
        if (effectiveRole == null) {
            effectiveRole = SimulationController.ROLE_ADMIN;
            session.setAttribute(SimulationController.SESSION_ROLE_KEY, effectiveRole);
        }

        if (!SimulationController.ROLE_ADMIN.equalsIgnoreCase(effectiveRole)) {
            // A página (templates/error.html) e o JSON das rotas /api/ são montados pelo tratamento de erro padrão.
            response.sendError(HttpServletResponse.SC_FORBIDDEN, ACCESS_DENIED_MESSAGE);
            return false;
        }

        return true;
    }
}
