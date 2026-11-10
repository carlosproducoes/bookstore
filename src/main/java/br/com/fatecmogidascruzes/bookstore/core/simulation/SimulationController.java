package br.com.fatecmogidascruzes.bookstore.core.simulation;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SimulationController {

    public static final String SESSION_ROLE_KEY = "SESSION_ROLE";
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_CUSTOMER = "CUSTOMER";

    @GetMapping("/simulate/start-customer")
    public String startCustomerSimulation(HttpSession session) {
        session.invalidate();
        return "redirect:/customer-home?role=CUSTOMER";
    }

    @GetMapping("/simulate/start-admin")
    public String startAdminSimulation(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/customers?role=ADMIN";
    }

    @PostMapping("/simulate/customer")
    public String simulateCustomer(@RequestParam("customerId") Long customerId, HttpServletRequest request, HttpSession session) {
        session.setAttribute("LOGGED_CUSTOMER_ID", customerId);
        session.setAttribute(SESSION_ROLE_KEY, ROLE_CUSTOMER);
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/customer-home");
    }

    @PostMapping("/simulate/role")
    public String switchRole(@RequestParam("role") String role, HttpServletRequest request, HttpSession session) {
        String normalizedRole = ROLE_ADMIN.equalsIgnoreCase(role) ? ROLE_ADMIN : ROLE_CUSTOMER;
        session.setAttribute(SESSION_ROLE_KEY, normalizedRole);
        String referer = request.getHeader("Referer");
        if (ROLE_CUSTOMER.equals(normalizedRole) && referer != null && referer.contains("/admin/analytics")) {
            return "redirect:/customer-home";
        }
        return "redirect:" + (referer != null ? referer : "/customer-home");
    }
}
