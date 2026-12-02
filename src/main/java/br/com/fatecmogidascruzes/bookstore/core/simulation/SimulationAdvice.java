package br.com.fatecmogidascruzes.bookstore.core.simulation;

import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import br.com.fatecmogidascruzes.bookstore.order.repositories.ExchangeRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(basePackages = "br.com.fatecmogidascruzes.bookstore")
public class SimulationAdvice {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ExchangeRepository exchangeRepository;

    @ModelAttribute("simulationCustomers")
    public Object getSimulationCustomers() {
        return customerRepository.findAll();
    }

    @ModelAttribute("loggedCustomerId")
    public Long getLoggedCustomerId(HttpSession session) {
        Long loggedId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        if (loggedId == null) {
            loggedId = 1L;
            session.setAttribute("LOGGED_CUSTOMER_ID", loggedId);
        }
        return loggedId;
    }

    @ModelAttribute("currentRole")
    public String getCurrentRole(HttpServletRequest request, HttpSession session) {
        String roleParam = request.getParameter("role");
        if (roleParam != null && !roleParam.isBlank()) {
            String normalized = SimulationController.ROLE_ADMIN.equalsIgnoreCase(roleParam)
                    ? SimulationController.ROLE_ADMIN
                    : SimulationController.ROLE_CUSTOMER;
            session.setAttribute(SimulationController.SESSION_ROLE_KEY, normalized);
            return normalized;
        }
        String sessionRole = (String) session.getAttribute(SimulationController.SESSION_ROLE_KEY);
        if (sessionRole == null) {
            String uri = request.getRequestURI();
            sessionRole = (uri != null && uri.startsWith("/admin"))
                    ? SimulationController.ROLE_ADMIN
                    : SimulationController.ROLE_CUSTOMER;
            session.setAttribute(SimulationController.SESSION_ROLE_KEY, sessionRole);
        }
        return sessionRole;
    }

    @ModelAttribute("authorizedExchangeNotifications")
    public Object getAuthorizedExchangeNotifications(HttpSession session) {
        Long loggedId = getLoggedCustomerId(session);
        return exchangeRepository.findByOrderCustomerIdAndStatusOrderByIdDesc(loggedId, "TROCA AUTORIZADA");
    }
}
