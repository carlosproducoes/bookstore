package br.com.fatecmogidascruzes.bookstore.core.simulation;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SimulationController {

    @GetMapping("/simulate/start-customer")
    public String startCustomerSimulation(HttpSession session) {
        session.invalidate();
        return "redirect:/customer-home";
    }

    @GetMapping("/simulate/start-admin")
    public String startAdminSimulation(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/customers";
    }

    @PostMapping("/simulate/customer")
    public String simulateCustomer(@RequestParam("customerId") Long customerId, HttpServletRequest request, HttpSession session) {
        session.setAttribute("LOGGED_CUSTOMER_ID", customerId);
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/customer-home");
    }
}
