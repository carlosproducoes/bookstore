package br.com.fatecmogidascruzes.bookstore.checkout.controllers;

import br.com.fatecmogidascruzes.bookstore.checkout.dto.CheckoutSession;
import br.com.fatecmogidascruzes.bookstore.checkout.dto.CheckoutSummaryResponse;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.Cart;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.ExchangeCoupon;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.PromotionalCoupon;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.ExchangeCouponRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.PromotionalCouponRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.usecases.GetCart;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerAddress;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerAddressRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/checkout/api")
public class CheckoutApiController {

    private final GetCart getCart;
    private final ExchangeCouponRepository exchangeCouponRepository;
    private final PromotionalCouponRepository promotionalCouponRepository;
    private final CustomerAddressRepository customerAddressRepository;

    public CheckoutApiController(
        GetCart getCart,
        ExchangeCouponRepository exchangeCouponRepository,
        PromotionalCouponRepository promotionalCouponRepository,
        CustomerAddressRepository customerAddressRepository
    ) {
        this.getCart = getCart;
        this.exchangeCouponRepository = exchangeCouponRepository;
        this.promotionalCouponRepository = promotionalCouponRepository;
        this.customerAddressRepository = customerAddressRepository;
    }

    private CheckoutSession getCheckoutSession(HttpSession session) {
        return (CheckoutSession) session.getAttribute("CHECKOUT_SESSION");
    }

    private CheckoutSummaryResponse calculateSummary(CheckoutSession cs, Long customerId) {
        CheckoutSummaryResponse response = new CheckoutSummaryResponse();
        
        Cart cart = getCart.execute(customerId);
        BigDecimal subtotal = cart.getSubtotal();
        BigDecimal freight = BigDecimal.ZERO;
        if (cs.getSelectedAddressId() != null) {
            CustomerAddress address = customerAddressRepository.findById(cs.getSelectedAddressId()).orElse(null);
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
        if (cs.getPromotionalCouponId() != null) {
            PromotionalCoupon pc = promotionalCouponRepository.findById(cs.getPromotionalCouponId()).orElse(null);
            if (pc != null && (pc.getValidUntil() == null || !pc.getValidUntil().isBefore(LocalDate.now()))) {
                discounts = discounts.add(pc.getDiscountValue());
            } else {
                response.addError("FIELD", "promotionalCouponId", "Cupom promocional inválido ou expirado.");
                cs.setPromotionalCouponId(null);
            }
        }
        
        List<ExchangeCoupon> validExchangeCoupons = new ArrayList<>();
        for (Long ecId : cs.getExchangeCouponIds()) {
            ExchangeCoupon ec = exchangeCouponRepository.findById(ecId).orElse(null);
            if (ec != null && !Boolean.TRUE.equals(ec.getIsUsed())) {
                discounts = discounts.add(ec.getValue());
                validExchangeCoupons.add(ec);
            } else {
                response.addError("FIELD", "exchangeCoupon_" + ecId, "Cupom de troca inválido ou já utilizado.");
            }
        }
        // RN0036: um cupom é desnecessário quando, sem ele, os demais descontos já cobrem a compra.
        // A conferência não depende da ordem de seleção: retira sempre o cupom de menor valor.
        boolean unnecessaryCoupon = false;
        while (!validExchangeCoupons.isEmpty()) {
            ExchangeCoupon smallest = validExchangeCoupons.get(0);
            for (ExchangeCoupon ec : validExchangeCoupons) {
                if (ec.getValue().compareTo(smallest.getValue()) < 0) smallest = ec;
            }
            if (discounts.subtract(smallest.getValue()).compareTo(total) < 0) break;
            discounts = discounts.subtract(smallest.getValue());
            validExchangeCoupons.remove(smallest);
            unnecessaryCoupon = true;
        }
        if (unnecessaryCoupon) {
            response.addError("GLOBAL", null, "Não é permitido o uso desnecessário de cupons além do valor da compra.");
        }
        List<Long> validExchangeIds = new ArrayList<>();
        for (ExchangeCoupon ec : validExchangeCoupons) {
            validExchangeIds.add(ec.getId());
        }
        cs.setExchangeCouponIds(validExchangeIds);

        BigDecimal remainder = total.subtract(discounts);
        if (remainder.compareTo(BigDecimal.ZERO) < 0) {
            remainder = BigDecimal.ZERO;
        }

        // Validação dos cartões (RN0034, RN0035)
        BigDecimal totalCards = BigDecimal.ZERO;
        int cardsUsedCount = 0;
        for (Map.Entry<Long, BigDecimal> entry : cs.getCardPayments().entrySet()) {
            BigDecimal val = entry.getValue();
            if (val != null && val.compareTo(BigDecimal.ZERO) > 0) {
                cardsUsedCount++;
                if (val.compareTo(new BigDecimal("10.00")) < 0 && remainder.compareTo(new BigDecimal("10.00")) >= 0) {
                    response.addError("FIELD", "paymentValue_" + entry.getKey(), "O valor do cartão deve ser no mínimo R$ 10,00.");
                }
                totalCards = totalCards.add(val);
            }
        }
        if (cs.getNewCardPaymentValue() != null && cs.getNewCardPaymentValue().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal val = cs.getNewCardPaymentValue();
            cardsUsedCount++;
            if (val.compareTo(new BigDecimal("10.00")) < 0 && remainder.compareTo(new BigDecimal("10.00")) >= 0) {
                response.addError("FIELD", "paymentValue_0", "O valor do cartão deve ser no mínimo R$ 10,00.");
            }
            totalCards = totalCards.add(val);
        }

        if (remainder.compareTo(new BigDecimal("10.00")) < 0 && cardsUsedCount > 1) {
            response.addError("GLOBAL", null, "Com mais de um cartão, o valor mínimo por cartão é de R$ 10,00.");
        }
        
        if (totalCards.compareTo(remainder) > 0) {
             response.addError("GLOBAL", null, "A soma dos cartões não pode ultrapassar o valor Restante.");
        }

        DecimalFormat df = new DecimalFormat("R$ #,##0.00", new DecimalFormatSymbols(new Locale("pt", "BR")));
        response.getTotals().setSubtotalFormatted(df.format(subtotal));
        response.getTotals().setFreightFormatted(df.format(freight));
        response.getTotals().setDiscountsFormatted("- " + df.format(discounts));
        response.getTotals().setTotalFormatted(df.format(total));
        response.getTotals().setRemainderFormatted(df.format(remainder));
        response.getTotals().setRemainderRaw(remainder);
        BigDecimal balanceDue = remainder.subtract(totalCards);
        if (balanceDue.compareTo(BigDecimal.ZERO) < 0) balanceDue = BigDecimal.ZERO;
        response.getTotals().setCardsTotalFormatted(df.format(totalCards));
        response.getTotals().setBalanceDueFormatted(df.format(balanceDue));
        response.getTotals().setBalanceDueRaw(balanceDue);

        return response;
    }

    @PostMapping("/address/select")
    public CheckoutSummaryResponse selectAddress(@RequestBody Map<String, Long> payload, HttpSession session) {
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        CheckoutSession cs = getCheckoutSession(session);
        if (cs != null && payload.containsKey("addressId")) {
            cs.setSelectedAddressId(payload.get("addressId"));
        }
        return calculateSummary(cs, customerId);
    }

    @PostMapping("/coupons/apply")
    @SuppressWarnings("unchecked")
    public CheckoutSummaryResponse applyCoupons(@RequestBody Map<String, Object> payload, HttpSession session) {
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        CheckoutSession cs = getCheckoutSession(session);
        if (cs != null) {
            if (payload.containsKey("promotionalCouponId")) {
                Object pId = payload.get("promotionalCouponId");
                cs.setPromotionalCouponId(pId == null ? null : Long.valueOf(pId.toString()));
            }
            if (payload.containsKey("exchangeCouponIds")) {
                List<Number> list = (List<Number>) payload.get("exchangeCouponIds");
                List<Long> ecIds = list.stream().map(Number::longValue).toList();
                cs.setExchangeCouponIds(ecIds);
            }
        }
        return calculateSummary(cs, customerId);
    }

    @PostMapping("/cards/update-payment")
    public CheckoutSummaryResponse updateCardPayment(@RequestBody Map<String, Object> payload, HttpSession session) {
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        CheckoutSession cs = getCheckoutSession(session);
        if (cs != null) {
            Long cardId = Long.valueOf(payload.get("cardId").toString());
            String valStr = payload.get("paymentValue").toString();
            BigDecimal paymentValue = valStr.isEmpty() ? BigDecimal.ZERO : new BigDecimal(valStr);
            
            if (cardId == 0L) {
                cs.setNewCardPaymentValue(paymentValue.compareTo(BigDecimal.ZERO) <= 0 ? BigDecimal.ZERO : paymentValue);
            } else if (paymentValue.compareTo(BigDecimal.ZERO) <= 0) {
                cs.getCardPayments().remove(cardId);
            } else {
                cs.getCardPayments().put(cardId, paymentValue);
            }
        }
        return calculateSummary(cs, customerId);
    }
}
