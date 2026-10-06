package br.com.fatecmogidascruzes.bookstore.checkout.controllers;

import br.com.fatecmogidascruzes.bookstore.checkout.dto.CheckoutSession;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.Cart;
import br.com.fatecmogidascruzes.bookstore.checkout.usecases.GetCart;
import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerAddress;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerAddressRepository;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@Controller
public class CheckoutController {

    private final GetCart getCart;
    private final CustomerRepository customerRepository;
    private final CustomerAddressRepository addressRepository;

    public CheckoutController(GetCart getCart, CustomerRepository customerRepository, CustomerAddressRepository addressRepository) {
        this.getCart = getCart;
        this.customerRepository = customerRepository;
        this.addressRepository = addressRepository;
    }

    private CheckoutSession getCheckoutSession(HttpSession session) {
        CheckoutSession checkoutSession = (CheckoutSession) session.getAttribute("CHECKOUT_SESSION");
        if (checkoutSession == null) {
            checkoutSession = new CheckoutSession();
            session.setAttribute("CHECKOUT_SESSION", checkoutSession);
        }
        return checkoutSession;
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        if (customerId == null) return "redirect:/customer-home";

        Cart cart = getCart.execute(customerId);
        if (cart.getItems().isEmpty()) {
            return "redirect:/cart";
        }

        Customer customer = customerRepository.findById(customerId).orElseThrow();
        CheckoutSession checkoutSession = getCheckoutSession(session);

        if (checkoutSession.getSelectedAddressId() == null && !customer.getAddresses().isEmpty()) {
            checkoutSession.setSelectedAddressId(customer.getAddresses().get(0).getId());
        }

        model.addAttribute("customer", customer);
        model.addAttribute("cart", cart);
        model.addAttribute("checkoutSession", checkoutSession);

        BigDecimal freight = checkoutSession.getSelectedAddressId() != null ? new BigDecimal("15.00") : BigDecimal.ZERO;
        model.addAttribute("freight", freight);
        model.addAttribute("total", cart.getSubtotal().add(freight));

        return "customer-checkout";
    }

    @PostMapping("/checkout/address/select")
    public String selectAddress(@RequestParam("addressId") Long addressId, HttpSession session) {
        CheckoutSession checkoutSession = getCheckoutSession(session);
        checkoutSession.setSelectedAddressId(addressId);
        return "redirect:/checkout";
    }

    @PostMapping("/checkout/address/add")
    public String addAddress(
            @RequestParam("label") String label,
            @RequestParam("street") String street,
            @RequestParam("number") String number,
            @RequestParam("neighborhood") String neighborhood,
            @RequestParam("cep") String cep,
            @RequestParam("city") String city,
            @RequestParam("state") String state,
            @RequestParam(value = "saveToProfile", required = false) boolean saveToProfile,
            HttpSession session) {
        
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        Customer customer = customerRepository.findById(customerId).orElseThrow();

        CustomerAddress address = new CustomerAddress();
        address.setCustomer(customer);
        address.setLabel(label);
        address.setStreet(street);
        address.setNumber(number);
        address.setNeighborhood(neighborhood);
        address.setCep(cep);
        address.setCity(city);
        address.setState(state);
        address.setType("Entrega");
        address.setResidenceType("Casa");
        address.setStreetType("Rua");
        address.setCountry("Brasil");
        address.setNotes("");

        if (saveToProfile) {
            customer.addAddress(address);
            customerRepository.save(customer);

            Long newAddressId = customer.getAddresses().get(customer.getAddresses().size() - 1).getId();
            getCheckoutSession(session).setSelectedAddressId(newAddressId);
        } else {
            address = addressRepository.save(address);
            getCheckoutSession(session).setSelectedAddressId(address.getId());
        }

        return "redirect:/checkout";
    }
}
