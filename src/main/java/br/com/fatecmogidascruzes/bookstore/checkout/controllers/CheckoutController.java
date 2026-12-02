package br.com.fatecmogidascruzes.bookstore.checkout.controllers;

import br.com.fatecmogidascruzes.bookstore.checkout.dto.CheckoutSession;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.Cart;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.ExchangeCoupon;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.PromotionalCoupon;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.ExchangeCouponRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.PromotionalCouponRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.usecases.GetCart;
import br.com.fatecmogidascruzes.bookstore.customer.entities.AddressType;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CardBrand;
import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerAddress;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerCard;
import br.com.fatecmogidascruzes.bookstore.customer.entities.ResidenceType;
import br.com.fatecmogidascruzes.bookstore.customer.entities.StreetType;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CardBrandRepository;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerAddressRepository;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerCardRepository;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import br.com.fatecmogidascruzes.bookstore.customer.usecases.CreateCustomerAddress.AddressData;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Controller
public class CheckoutController {
    private static final BCryptPasswordEncoder CVV_ENCODER = new BCryptPasswordEncoder();

    /** Endereço de entrega novo (campos de fragments/address-fields.html, mesmos nomes de customer_addresses). */
    public record NewAddressForm(String alias, ResidenceType residenceType, StreetType streetType, String street,
                                 String number, String neighborhood, String zipCode, String city, String state,
                                 String observations, Boolean saveToProfile) {
        static NewAddressForm empty() {
            return new NewAddressForm(null, ResidenceType.HOUSE, StreetType.STREET, null, null, null, null, null, null, null, true);
        }

        AddressData toData() {
            return new AddressData(alias, AddressType.DELIVERY, residenceType, streetType, street, number,
                    neighborhood, zipCode, city, state, observations);
        }
    }

    /** Cartão novo (campos de fragments/card-fields.html + valor a pagar). */
    public record NewCardForm(String cardNumber, String printedName, Long brandId, String securityCode,
                              BigDecimal paymentValue, Boolean saveToProfile) {
    }


    private final GetCart getCart;
    private final CustomerRepository customerRepository;
    private final CustomerAddressRepository addressRepository;
    private final ExchangeCouponRepository exchangeCouponRepository;
    private final PromotionalCouponRepository promotionalCouponRepository;
    private final CardBrandRepository cardBrandRepository;
    private final CustomerCardRepository customerCardRepository;

    public CheckoutController(
        GetCart getCart,
        CustomerRepository customerRepository,
        CustomerAddressRepository addressRepository,
        ExchangeCouponRepository exchangeCouponRepository,
        PromotionalCouponRepository promotionalCouponRepository,
        CardBrandRepository cardBrandRepository,
        CustomerCardRepository customerCardRepository
    ) {
        this.getCart = getCart;
        this.customerRepository = customerRepository;
        this.addressRepository = addressRepository;
        this.exchangeCouponRepository = exchangeCouponRepository;
        this.promotionalCouponRepository = promotionalCouponRepository;
        this.cardBrandRepository = cardBrandRepository;
        this.customerCardRepository = customerCardRepository;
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
    public String checkout(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        if (customerId == null) return "redirect:/customer-home";

        List<String> stockAlerts = getCart.revalidateCartStock(customerId);
        Cart cart = getCart.execute(customerId);
        if (cart.getActiveItems().isEmpty() || cart.hasExpiredItems()) {
            if (!stockAlerts.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", String.join(" ", stockAlerts));
            }
            return "redirect:/cart";
        }
        if (!stockAlerts.isEmpty() && !model.containsAttribute("error")) {
            model.addAttribute("error", String.join(" ", stockAlerts));
        }

        Customer customer = customerRepository.findById(customerId).orElseThrow();
        CheckoutSession checkoutSession = getCheckoutSession(session);

        // RF0035: o cliente escolhe entre os endereços de ENTREGA do perfil.
        List<CustomerAddress> deliveryAddresses = customer.getAddresses().stream()
                .filter(a -> a.getType() == AddressType.DELIVERY)
                .toList();
        if (checkoutSession.getSelectedAddressId() == null && !deliveryAddresses.isEmpty()) {
            checkoutSession.setSelectedAddressId(deliveryAddresses.get(0).getId());
        }

        List<ExchangeCoupon> myExchangeCoupons = exchangeCouponRepository.findByCustomerIdAndIsUsedFalse(customerId);
        List<PromotionalCoupon> allPromotionalCoupons = promotionalCouponRepository.findAll();
        List<CardBrand> brands = cardBrandRepository.findAll();

        model.addAttribute("customer", customer);
        model.addAttribute("deliveryAddresses", deliveryAddresses);
        model.addAttribute("cart", cart);
        model.addAttribute("checkoutSession", checkoutSession);
        model.addAttribute("myExchangeCoupons", myExchangeCoupons);
        model.addAttribute("allPromotionalCoupons", allPromotionalCoupons);
        model.addAttribute("cardBrands", brands);
        model.addAttribute("addressForm", NewAddressForm.empty());

        BigDecimal subtotal = cart.getSubtotal();
        BigDecimal freight = BigDecimal.ZERO;
        if (checkoutSession.getSelectedAddressId() != null) {
            CustomerAddress address = addressRepository.findById(checkoutSession.getSelectedAddressId()).orElse(null);
            if (address != null && "SP".equalsIgnoreCase(address.getState())) {
                freight = new BigDecimal("10.00");
            } else if (address != null) {
                freight = new BigDecimal("20.00");
            } else {
                freight = new BigDecimal("15.00");
            }
        }
        BigDecimal total = subtotal.add(freight);

        BigDecimal discounts = BigDecimal.ZERO;
        if (checkoutSession.getPromotionalCouponId() != null) {
            PromotionalCoupon pc = promotionalCouponRepository.findById(checkoutSession.getPromotionalCouponId()).orElse(null);
            if (pc != null) discounts = discounts.add(pc.getDiscountValue());
        }
        for (Long ecId : checkoutSession.getExchangeCouponIds()) {
            ExchangeCoupon ec = exchangeCouponRepository.findById(ecId).orElse(null);
            if (ec != null) discounts = discounts.add(ec.getValue());
        }

        BigDecimal remainder = total.subtract(discounts);
        if (remainder.compareTo(BigDecimal.ZERO) < 0) {
            remainder = BigDecimal.ZERO;
        }

        model.addAttribute("freight", freight);
        model.addAttribute("total", total);
        BigDecimal totalCards = BigDecimal.ZERO;
        for (Map.Entry<Long, BigDecimal> entry : checkoutSession.getCardPayments().entrySet()) {
            if (entry.getValue() != null) totalCards = totalCards.add(entry.getValue());
        }
        if (checkoutSession.getNewCardPaymentValue() != null && checkoutSession.getNewCardPaymentValue().compareTo(BigDecimal.ZERO) > 0) {
            totalCards = totalCards.add(checkoutSession.getNewCardPaymentValue());
        }
        BigDecimal balanceDue = remainder.subtract(totalCards);
        if (balanceDue.compareTo(BigDecimal.ZERO) < 0) balanceDue = BigDecimal.ZERO;
        model.addAttribute("cardsTotal", totalCards);
        model.addAttribute("balanceDue", balanceDue);
        model.addAttribute("discounts", discounts);
        model.addAttribute("remainder", remainder);
        model.addAttribute("cardForm", new NewCardForm(null, null, null, null, balanceDue, true));

        return "customer-checkout";
    }

    @PostMapping("/checkout/address/select")
    public String selectAddress(@RequestParam("addressId") Long addressId, HttpSession session) {
        getCheckoutSession(session).setSelectedAddressId(addressId);
        return "redirect:/checkout";
    }

    @PostMapping("/checkout/address/add")
    public String addAddress(@ModelAttribute NewAddressForm form, HttpSession session, RedirectAttributes redirectAttributes) {
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        if (customerId == null) return "redirect:/customer-home";
        Customer customer = customerRepository.findById(customerId).orElseThrow();

        AddressData data = form.toData();
        try {
            data.validate();
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/checkout";
        }

        CustomerAddress address = new CustomerAddress();
        data.applyTo(address); // tipo DELIVERY, CEP só com dígitos, país Brasil
        address.setCustomer(customer);

        if (Boolean.TRUE.equals(form.saveToProfile())) {
            customer.addAddress(address);
            customerRepository.save(customer);
            Long newAddressId = customer.getAddresses().get(customer.getAddresses().size() - 1).getId();
            getCheckoutSession(session).setSelectedAddressId(newAddressId);
        } else {
            address = addressRepository.save(address);
            getCheckoutSession(session).setSelectedAddressId(address.getId());
        }

        redirectAttributes.addFlashAttribute("success", "Endereço de entrega cadastrado e selecionado.");
        return "redirect:/checkout";
    }

    @PostMapping("/checkout/coupons/apply")
    public String applyCoupons(
            @RequestParam(value = "promotionalCouponId", required = false) Long promotionalCouponId,
            @RequestParam(value = "exchangeCouponIds", required = false) List<Long> exchangeCouponIds,
            HttpSession session) {
        CheckoutSession cs = getCheckoutSession(session);
        cs.setPromotionalCouponId(promotionalCouponId);
        if (exchangeCouponIds != null) {
            cs.setExchangeCouponIds(exchangeCouponIds);
        } else {
            cs.getExchangeCouponIds().clear();
        }
        return "redirect:/checkout";
    }

    @PostMapping("/checkout/cards/add")
    public String addCard(
            @RequestParam("brandId") Long brandId,
            @RequestParam("cardNumber") String cardNumber,
            @RequestParam("printedName") String printedName,
            @RequestParam("securityCode") String securityCode,
            @RequestParam("paymentValue") BigDecimal paymentValue,
            @RequestParam(value = "saveToProfile", required = false) boolean saveToProfile,
            HttpSession session) {
            
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        Customer customer = customerRepository.findById(customerId).orElseThrow();
        CardBrand brand = cardBrandRepository.findById(brandId).orElseThrow();

        if (saveToProfile) {
            CustomerCard card = new CustomerCard();
            card.setCustomer(customer);
            card.setBrand(brand);
            card.setCardNumber(cardNumber.replaceAll("\\D", "")); // só dígitos
            card.setPrintedName(printedName);
            card.setSecurityCode(CVV_ENCODER.encode(securityCode)); // CVV em BCrypt
            card.setIsPreferred(customer.getCards().isEmpty());
            
            customer.addCard(card);
            customerRepository.save(customer);
            
            Long newCardId = customer.getCards().get(customer.getCards().size() - 1).getId();
            getCheckoutSession(session).getCardPayments().put(newCardId, paymentValue);
        } else {
            CheckoutSession cs = getCheckoutSession(session);
            cs.setNewCardBrandId(brandId);
            cs.setNewCardNumber(cardNumber);
            cs.setNewCardPrintedName(printedName);
            cs.setNewCardSecurityCode(securityCode);
            cs.setNewCardPaymentValue(paymentValue);
        }

        return "redirect:/checkout";
    }

    @PostMapping("/checkout/cards/update-payment")
    public String updateCardPayment(
            @RequestParam("cardId") Long cardId,
            @RequestParam("paymentValue") BigDecimal paymentValue,
            HttpSession session) {
        
        CheckoutSession cs = getCheckoutSession(session);
        if (cardId == 0L) {
            cs.setNewCardPaymentValue(paymentValue.compareTo(BigDecimal.ZERO) <= 0 ? BigDecimal.ZERO : paymentValue);
        } else if (paymentValue.compareTo(BigDecimal.ZERO) <= 0) {
            cs.getCardPayments().remove(cardId);
        } else {
            cs.getCardPayments().put(cardId, paymentValue);
        }
        return "redirect:/checkout";
    }
}
