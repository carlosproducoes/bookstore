package br.com.fatecmogidascruzes.bookstore.core.simulation;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.PrintWriter;

/**
 * Critério 3.b / 4.e / Cenário 7:
 * Restringe o acesso à análise gráfica de vendas somente ao perfil Administrador (ADMIN).
 * Caso outro perfil (ex.: CUSTOMER) tente acessar o gráfico ou sua API, retorna HTTP 403 Forbidden.
 */
@Component
public class AdminRoleInterceptor implements HandlerInterceptor {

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
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            String uri = request.getRequestURI();
            if (uri != null && uri.startsWith("/api/")) {
                response.setContentType("application/json;charset=UTF-8");
                try (PrintWriter writer = response.getWriter()) {
                    writer.write("{\"error\":\"Acesso negado. O histórico de vendas é restrito ao perfil Administrador.\"}");
                }
            } else {
                response.setContentType("text/html;charset=UTF-8");
                try (PrintWriter writer = response.getWriter()) {
                    writer.write("""
                            <!doctype html>
                            <html lang="pt-BR">
                            <head>
                                <meta charset="utf-8">
                                <title>403 - Acesso Restrito ao Administrador</title>
                                <script src="https://cdn.tailwindcss.com"></script>
                            </head>
                            <body class="min-h-screen bg-slate-50 flex items-center justify-center p-4">
                                <div id="access-denied-admin" class="max-w-lg w-full rounded-2xl border border-rose-200 bg-white p-8 text-center shadow-sm space-y-4">
                                    <div class="mx-auto flex h-14 w-14 items-center justify-center rounded-full bg-rose-100 text-rose-700 font-black text-xl">
                                        403
                                    </div>
                                    <h1 class="text-2xl font-black text-slate-900">Acesso Negado (Perfil Não Autorizado)</h1>
                                    <p class="text-sm text-slate-600">
                                        A análise gráfica do histórico de vendas é restrita exclusivamente ao <b>perfil Administrador</b> (RF0055).
                                    </p>
                                    <div class="pt-4 flex justify-center gap-3">
                                        <a href="/customer-home" class="rounded-xl border px-4 py-2 text-sm font-bold text-slate-700 hover:bg-slate-100">
                                            Voltar ao Catálogo (Cliente)
                                        </a>
                                        <a href="/admin/analytics/sales?role=ADMIN" id="btn-switch-to-admin" class="rounded-xl bg-slate-900 px-4 py-2 text-sm font-bold text-white hover:bg-slate-800">
                                            Entrar como Administrador
                                        </a>
                                    </div>
                                </div>
                            </body>
                            </html>
                            """);
                }
            }
            return false;
        }

        return true;
    }
}
