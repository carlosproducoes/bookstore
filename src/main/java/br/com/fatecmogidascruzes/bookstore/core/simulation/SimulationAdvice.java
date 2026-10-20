package br.com.fatecmogidascruzes.bookstore.core.simulation;

import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import br.com.fatecmogidascruzes.bookstore.order.repositories.ExchangeRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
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

    @ModelAttribute("authorizedExchangeNotifications")
    public Object getAuthorizedExchangeNotifications(HttpSession session) {
        Long loggedId = getLoggedCustomerId(session);
        return exchangeRepository.findByOrderCustomerIdAndStatusOrderByIdDesc(loggedId, "TROCA AUTORIZADA");
    }
}
