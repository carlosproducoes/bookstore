package br.com.fatecmogidascruzes.bookstore;

import br.com.fatecmogidascruzes.bookstore.catalog.entities.Book;
import br.com.fatecmogidascruzes.bookstore.catalog.repositories.BookRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.Cart;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.ExchangeCoupon;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.PromotionalCoupon;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.CartItemRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.CartRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.ExchangeCouponRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.PromotionalCouponRepository;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerCard;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerCardRepository;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import br.com.fatecmogidascruzes.bookstore.order.entities.Exchange;
import br.com.fatecmogidascruzes.bookstore.order.entities.Order;
import br.com.fatecmogidascruzes.bookstore.order.repositories.ExchangeRepository;
import br.com.fatecmogidascruzes.bookstore.order.repositories.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Roteiro mínimo de demonstração (11 cenários funcionais automatizados de ponta a ponta).
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SalesAndExchangeFunctionalTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CustomerCardRepository customerCardRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ExchangeRepository exchangeRepository;

    @Autowired
    private ExchangeCouponRepository exchangeCouponRepository;

    @Autowired
    private PromotionalCouponRepository promotionalCouponRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private static Long scenario1OrderId;
    private static Long scenario2OrderId;
    private static Long scenario10ExchangeId;
    private static Long scenario10GeneratedCouponId;

    @BeforeEach
    void cleanCartBeforeScenario() {
        transactionTemplate.executeWithoutResult(status -> {
            cartRepository.findByCustomerId(1L).ifPresent(cart -> {
                cartItemRepository.deleteAll(cart.getItems());
                cart.getItems().clear();
                cartRepository.save(cart);
            });
        });
    }

    private MockHttpSession newCustomerSession(Long customerId) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("LOGGED_CUSTOMER_ID", customerId);
        return session;
    }

    private List<CustomerCard> getCustomerCards(Long customerId) {
        return customerCardRepository.findAll().stream()
                .filter(c -> c.getCustomer().getId().equals(customerId))
                .toList();
    }

    @Test
    @org.junit.jupiter.api.Order(1)
    void cenario01_compraAprovadaComUmCartao() throws Exception {
        MockHttpSession session = newCustomerSession(1L);
        Book bookBefore = bookRepository.findById(1L).orElseThrow();
        int initialPhysicalStock = bookBefore.getPhysicalStock();

        // Adiciona livro 1 ao carrinho (R$ 24,00)
        mockMvc.perform(post("/cart/add")
                        .session(session)
                        .param("bookId", "1")
                        .param("quantity", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));

        // Verifica bloqueio temporário no estoque disponível (RN0044)
        Book bookBlocked = bookRepository.findById(1L).orElseThrow();
        assertEquals(initialPhysicalStock - 1, bookBlocked.getAvailableStock());

        // Acessa checkout (seleciona endereço padrão SP -> frete R$ 10,00 -> total R$ 34,00)
        mockMvc.perform(get("/checkout").session(session))
                .andExpect(status().isOk());

        Long cardId = getCustomerCards(1L).get(0).getId();

        // Define pagamento de R$ 34,00 no cartão 1
        mockMvc.perform(post("/checkout/cards/update-payment")
                        .session(session)
                        .param("cardId", cardId.toString())
                        .param("paymentValue", "34.00"))
                .andExpect(status().is3xxRedirection());

        // Finaliza a compra
        MvcResult result = mockMvc.perform(post("/order/create")
                        .session(session)
                        .param("simulateGatewayResult", "APPROVED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/order/success"))
                .andReturn();

        scenario1OrderId = (Long) result.getFlashMap().get("orderId");
        assertNotNull(scenario1OrderId);

        Order createdOrder = orderRepository.findById(scenario1OrderId).orElseThrow();
        assertEquals("APROVADA", createdOrder.getStatus());

        // Verifica baixa real no estoque (RF0053)
        Book bookAfter = bookRepository.findById(1L).orElseThrow();
        assertEquals(initialPhysicalStock - 1, bookAfter.getPhysicalStock());
    }

    @Test
    @org.junit.jupiter.api.Order(2)
    void cenario02_compraComDoisCartoesETentativaMenorQueDezReaisBloqueada() throws Exception {
        MockHttpSession session = newCustomerSession(1L);

        // Adiciona livro 2 ao carrinho (R$ 24,00 + Frete SP R$ 10,00 = R$ 34,00)
        mockMvc.perform(post("/cart/add")
                        .session(session)
                        .param("bookId", "2")
                        .param("quantity", "1"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/checkout").session(session))
                .andExpect(status().isOk());

        // Cadastra segundo cartão no perfil
        mockMvc.perform(post("/checkout/cards/add")
                        .session(session)
                        .param("brandId", "1")
                        .param("cardNumber", "4111222233334444")
                        .param("printedName", "Carlos Silva")
                        .param("securityCode", "123")
                        .param("paymentValue", "29.00")
                        .param("saveToProfile", "true"))
                .andExpect(status().is3xxRedirection());

        List<CustomerCard> cards = getCustomerCards(1L);
        Long card1Id = cards.get(0).getId();
        Long card2Id = cards.get(cards.size() - 1).getId();

        // Tenta pagar R$ 5,00 no cartão 1 (< R$ 10,00) e R$ 29,00 no cartão 2 -> DEVE SER BLOQUEADO (RN0034)
        mockMvc.perform(post("/checkout/cards/update-payment")
                        .session(session)
                        .param("cardId", card1Id.toString())
                        .param("paymentValue", "5.00"))
                .andExpect(status().is3xxRedirection());

        MvcResult blockedResult = mockMvc.perform(post("/order/create")
                        .session(session)
                        .param("simulateGatewayResult", "APPROVED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/checkout"))
                .andReturn();

        String errorMsg = (String) blockedResult.getFlashMap().get("error");
        assertNotNull(errorMsg);
        assertTrue(errorMsg.contains("R$ 10,00"));

        // Corrige para R$ 10,00 no cartão 1 e R$ 24,00 no cartão 2 -> DEVE APROVAR
        mockMvc.perform(post("/checkout/cards/update-payment")
                        .session(session)
                        .param("cardId", card1Id.toString())
                        .param("paymentValue", "10.00"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/checkout/cards/update-payment")
                        .session(session)
                        .param("cardId", card2Id.toString())
                        .param("paymentValue", "24.00"))
                .andExpect(status().is3xxRedirection());

        MvcResult approvedResult = mockMvc.perform(post("/order/create")
                        .session(session)
                        .param("simulateGatewayResult", "APPROVED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/order/success"))
                .andReturn();

        scenario2OrderId = (Long) approvedResult.getFlashMap().get("orderId");
        assertNotNull(scenario2OrderId);
        assertEquals("APROVADA", orderRepository.findById(scenario2OrderId).orElseThrow().getStatus());
    }

    @Test
    @org.junit.jupiter.api.Order(3)
    void cenario03_compraComCupomPromocionalECartaoMenorQueDezReaisPermitido() throws Exception {
        MockHttpSession session = newCustomerSession(1L);

        PromotionalCoupon promo25 = promotionalCouponRepository.findAll().stream()
                .filter(p -> p.getDiscountValue().compareTo(new BigDecimal("25.00")) == 0)
                .findFirst()
                .orElseGet(() -> {
                    PromotionalCoupon p = new PromotionalCoupon();
                    p.setCode("PROMO25-TEST");
                    p.setDiscountValue(new BigDecimal("25.00"));
                    return promotionalCouponRepository.save(p);
                });

        // Adiciona livro 3 (R$ 24,00 + Frete SP R$ 10,00 = R$ 34,00)
        mockMvc.perform(post("/cart/add")
                        .session(session)
                        .param("bookId", "3")
                        .param("quantity", "1"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/checkout").session(session))
                .andExpect(status().isOk());

        // Aplica cupom promocional de R$ 25,00 -> Restante = R$ 9,00 (< R$ 10,00)
        mockMvc.perform(post("/checkout/coupons/apply")
                        .session(session)
                        .param("promotionalCouponId", promo25.getId().toString()))
                .andExpect(status().is3xxRedirection());

        Long card1Id = getCustomerCards(1L).get(0).getId();

        // Paga R$ 9,00 (< R$ 10,00) no cartão -> PERMITIDO pois o cupom cobriu o restante (RN0035)
        mockMvc.perform(post("/checkout/cards/update-payment")
                        .session(session)
                        .param("cardId", card1Id.toString())
                        .param("paymentValue", "9.00"))
                .andExpect(status().is3xxRedirection());

        MvcResult result = mockMvc.perform(post("/order/create")
                        .session(session)
                        .param("simulateGatewayResult", "APPROVED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/order/success"))
                .andReturn();

        Long orderId = (Long) result.getFlashMap().get("orderId");
        assertNotNull(orderId);
        assertEquals("APROVADA", orderRepository.findById(orderId).orElseThrow().getStatus());
    }

    @Test
    @org.junit.jupiter.api.Order(4)
    void cenario04_compraComCupomDeTrocaSuperiorAoValorComEmissaoDeTroco() throws Exception {
        MockHttpSession session = newCustomerSession(1L);

        // Livro 5 (R$ 24,00 + Frete SP R$ 10,00 = R$ 34,00)
        mockMvc.perform(post("/cart/add")
                        .session(session)
                        .param("bookId", "5")
                        .param("quantity", "1"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/checkout").session(session))
                .andExpect(status().isOk());

        ExchangeCoupon cupom50 = exchangeCouponRepository.findByCode("TROCA50-CLI1")
                .orElseGet(() -> {
                    ExchangeCoupon ec = new ExchangeCoupon();
                    ec.setCustomer(customerRepository.findById(1L).orElseThrow());
                    ec.setCode("TROCA50-CLI1");
                    ec.setValue(new BigDecimal("50.00"));
                    ec.setIsUsed(false);
                    return exchangeCouponRepository.save(ec);
                });
        cupom50.setIsUsed(false);
        exchangeCouponRepository.save(cupom50);

        // Aplica cupom de troca de R$ 50,00 para compra de R$ 34,00 -> Troco esperado = R$ 16,00 (RN0036)
        mockMvc.perform(post("/checkout/coupons/apply")
                        .session(session)
                        .param("exchangeCouponIds", cupom50.getId().toString()))
                .andExpect(status().is3xxRedirection());

        MvcResult result = mockMvc.perform(post("/order/create")
                        .session(session)
                        .param("simulateGatewayResult", "APPROVED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/order/success"))
                .andReturn();

        Long orderId = (Long) result.getFlashMap().get("orderId");
        assertNotNull(orderId);
        assertEquals("APROVADA", orderRepository.findById(orderId).orElseThrow().getStatus());

        // Verifica que o cupom de R$ 50 foi marcado como usado e que o cupom de diferença (R$ 16,00) foi gerado
        assertTrue(exchangeCouponRepository.findById(cupom50.getId()).orElseThrow().getIsUsed());
        List<ExchangeCoupon> activeCoupons = exchangeCouponRepository.findByCustomerIdAndIsUsedFalse(1L);
        assertTrue(activeCoupons.stream().anyMatch(c ->
                c.getCode().startsWith("TROCO-" + orderId) && c.getValue().compareTo(new BigDecimal("16.00")) == 0));
    }

    @Test
    @org.junit.jupiter.api.Order(5)
    void cenario05_compraReprovadaSemBaixaDeEstoqueEItensDesbloqueados() throws Exception {
        MockHttpSession session = newCustomerSession(1L);
        Book bookBefore = bookRepository.findById(7L).orElseThrow();
        int physicalBefore = bookBefore.getPhysicalStock();
        int availableBefore = bookBefore.getAvailableStock();

        // Adiciona 2 unidades do Livro 7 ao carrinho
        mockMvc.perform(post("/cart/add")
                        .session(session)
                        .param("bookId", "7")
                        .param("quantity", "2"))
                .andExpect(status().is3xxRedirection());

        // Enquanto no carrinho, 2 unidades estão bloqueadas
        assertEquals(availableBefore - 2, bookRepository.findById(7L).orElseThrow().getAvailableStock());

        mockMvc.perform(get("/checkout").session(session))
                .andExpect(status().isOk());

        Long card1Id = getCustomerCards(1L).get(0).getId();

        // 2x R$ 24,00 + R$ 10,00 frete = R$ 58,00
        mockMvc.perform(post("/checkout/cards/update-payment")
                        .session(session)
                        .param("cardId", card1Id.toString())
                        .param("paymentValue", "58.00"))
                .andExpect(status().is3xxRedirection());

        // Finaliza simulando reprovação da operadora (RN0038 / RN0028)
        MvcResult result = mockMvc.perform(post("/order/create")
                        .session(session)
                        .param("simulateGatewayResult", "REJECTED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/order/success"))
                .andReturn();

        Long orderId = (Long) result.getFlashMap().get("orderId");
        Order rejectedOrder = orderRepository.findById(orderId).orElseThrow();
        assertEquals("REPROVADA", rejectedOrder.getStatus());

        // Verifica que NÃO houve baixa no estoque físico e os itens foram desbloqueados (RN0028)
        Book bookAfter = bookRepository.findById(7L).orElseThrow();
        assertEquals(physicalBefore, bookAfter.getPhysicalStock());
        assertEquals(availableBefore, bookAfter.getAvailableStock());
    }

    @Test
    @org.junit.jupiter.api.Order(6)
    void cenario06_expiracaoDoBloqueioNoCarrinhoComRemocaoEDesativacaoDoBotaoDeCompra() throws Exception {
        MockHttpSession session = newCustomerSession(1L);
        Book bookBefore = bookRepository.findById(8L).orElseThrow();
        int availableBefore = bookBefore.getAvailableStock();

        // Adiciona Livro 8 ao carrinho
        mockMvc.perform(post("/cart/add")
                        .session(session)
                        .param("bookId", "8")
                        .param("quantity", "1"))
                .andExpect(status().is3xxRedirection());

        assertEquals(availableBefore - 1, bookRepository.findById(8L).orElseThrow().getAvailableStock());

        // Simula a expiração do bloqueio do carrinho (RN0044 / RNF0042 / RNF0045)
        mockMvc.perform(post("/cart/expire").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));

        // Verifica que o estoque foi desbloqueado
        assertEquals(availableBefore, bookRepository.findById(8L).orElseThrow().getAvailableStock());

        // Verifica que na página do carrinho os itens expirados são apresentados e o botão de compra está desabilitado
        String html = mockMvc.perform(get("/cart").session(session))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("id=\"expired-items-section\""));
        assertTrue(html.contains("id=\"btn-checkout-disabled\""));

        // Limpa item expirado para os próximos testes
        mockMvc.perform(post("/cart/remove").session(session).param("bookId", "8"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @org.junit.jupiter.api.Order(7)
    void cenario07_fluxoDoAdministradorAprovadaEmTransporteEntregue() throws Exception {
        assertNotNull(scenario1OrderId);
        assertEquals("APROVADA", orderRepository.findById(scenario1OrderId).orElseThrow().getStatus());

        // Administrador despacha: APROVADA -> EM TRANSPORTE (RF0038 / RN0039)
        mockMvc.perform(post("/admin/orders/" + scenario1OrderId + "/dispatch"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/orders"));
        assertEquals("EM TRANSPORTE", orderRepository.findById(scenario1OrderId).orElseThrow().getStatus());

        // Administrador confirma entrega: EM TRANSPORTE -> ENTREGUE (RF0039 / RN0040)
        mockMvc.perform(post("/admin/orders/" + scenario1OrderId + "/deliver"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/orders"));
        assertEquals("ENTREGUE", orderRepository.findById(scenario1OrderId).orElseThrow().getStatus());
    }

    @Test
    @org.junit.jupiter.api.Order(8)
    void cenario08_tentativaDeSolicitarTrocaDePedidoNaoEntregueBloqueada() throws Exception {
        MockHttpSession session = newCustomerSession(1L);
        assertNotNull(scenario2OrderId);
        // O pedido do cenário 2 está APROVADA (não ENTREGUE)
        assertEquals("APROVADA", orderRepository.findById(scenario2OrderId).orElseThrow().getStatus());

        MvcResult result = mockMvc.perform(post("/order/exchange")
                        .session(session)
                        .param("orderId", scenario2OrderId.toString())
                        .param("fullOrder", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andReturn();

        String errorMsg = (String) result.getFlashMap().get("error");
        assertNotNull(errorMsg);
        assertTrue(errorMsg.contains("ENTREGUE"));
        assertEquals("APROVADA", orderRepository.findById(scenario2OrderId).orElseThrow().getStatus());
    }

    @Test
    @org.junit.jupiter.api.Order(9)
    void cenario09_trocaDeUmItemDeUmPedidoETrocaDeUmaCompraInteira() throws Exception {
        MockHttpSession session = newCustomerSession(1L);

        // Parte A: Despacha e entrega o pedido do Cenário 2 e solicita troca de APENAS 1 ITEM
        mockMvc.perform(post("/admin/orders/" + scenario2OrderId + "/dispatch"));
        mockMvc.perform(post("/admin/orders/" + scenario2OrderId + "/deliver"));

        Long singleOrderItemId = transactionTemplate.execute(status -> {
            Order order2 = orderRepository.findById(scenario2OrderId).orElseThrow();
            return order2.getItems().get(0).getId();
        });

        mockMvc.perform(post("/order/exchange")
                        .session(session)
                        .param("orderId", scenario2OrderId.toString())
                        .param("fullOrder", "false")
                        .param("orderItemId", singleOrderItemId.toString())
                        .param("quantity", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));

        assertEquals("EM TROCA", orderRepository.findById(scenario2OrderId).orElseThrow().getStatus());

        // Parte B: Solicita troca da COMPRA INTEIRA no pedido do Cenário 1 (que já está ENTREGUE do Cenário 7)
        mockMvc.perform(post("/order/exchange")
                        .session(session)
                        .param("orderId", scenario1OrderId.toString())
                        .param("fullOrder", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));

        assertEquals("EM TROCA", orderRepository.findById(scenario1OrderId).orElseThrow().getStatus());

        List<Exchange> exchanges = exchangeRepository.findByStatusOrderByIdDesc("EM TROCA");
        assertTrue(exchanges.size() >= 2);
        scenario10ExchangeId = exchanges.get(0).getId();
    }

    @Test
    @org.junit.jupiter.api.Order(10)
    void cenario10_fluxoCompletoDaTrocaVisualizacaoAutorizacaoNotificacaoRecebimentoCupomEEstoque() throws Exception {
        MockHttpSession session = newCustomerSession(1L);
        assertNotNull(scenario10ExchangeId);

        // 1. Administrador visualiza pedidos com status EM TROCA (RF0042)
        String adminHtml = mockMvc.perform(get("/admin/orders").param("exchangeFilter", "EM TROCA"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(adminHtml.contains("EM TROCA"));

        // 2. Administrador autoriza a troca -> TROCA AUTORIZADA (RF0041)
        mockMvc.perform(post("/admin/exchanges/" + scenario10ExchangeId + "/authorize"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/orders"));

        Exchange authorizedEx = exchangeRepository.findById(scenario10ExchangeId).orElseThrow();
        assertEquals("TROCA AUTORIZADA", authorizedEx.getStatus());

        // 3. Cliente visualiza a notificação de autorização para a troca (RNF0046)
        String customerOrdersHtml = mockMvc.perform(get("/orders").session(session))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(customerOrdersHtml.contains("id=\"exchange-authorized-notification\""));

        // Estoque antes da confirmação do recebimento
        Long exchangedBookId = authorizedEx.getItems().get(0).getOrderItem().getBook().getId();
        int exchangedQty = authorizedEx.getItems().get(0).getQuantity();
        int physicalStockBeforeReceipt = bookRepository.findById(exchangedBookId).orElseThrow().getPhysicalStock();

        // 4. Administrador confirma o recebimento dos itens -> TROCADO, gera cupom e retorna ao estoque (RF0043, RN0042, RF0044, RF0054)
        mockMvc.perform(post("/admin/exchanges/" + scenario10ExchangeId + "/confirm-receipt")
                        .param("returnToInventory", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/orders"));

        Exchange completedEx = exchangeRepository.findById(scenario10ExchangeId).orElseThrow();
        assertEquals("TROCADO", completedEx.getStatus());
        assertEquals("TROCADO", orderRepository.findById(completedEx.getOrder().getId()).orElseThrow().getStatus());

        // Verifica reentrada no estoque (RF0054)
        int physicalStockAfterReceipt = bookRepository.findById(exchangedBookId).orElseThrow().getPhysicalStock();
        assertEquals(physicalStockBeforeReceipt + exchangedQty, physicalStockAfterReceipt);

        // Verifica cupom de troca gerado (RF0044)
        List<ExchangeCoupon> customerCoupons = exchangeCouponRepository.findByCustomerIdAndIsUsedFalse(1L);
        ExchangeCoupon generatedCoupon = customerCoupons.stream()
                .filter(c -> c.getCode().startsWith("TROCA-" + completedEx.getOrder().getId() + "-"))
                .findFirst()
                .orElseThrow();
        scenario10GeneratedCouponId = generatedCoupon.getId();
    }

    @Test
    @org.junit.jupiter.api.Order(11)
    void cenario11_usoDoCupomDeTrocaGeradoEmUmaNovaCompra() throws Exception {
        MockHttpSession session = newCustomerSession(1L);
        assertNotNull(scenario10GeneratedCouponId);

        // Adiciona livro 9 (R$ 24,00 + Frete SP R$ 10,00 = R$ 34,00)
        mockMvc.perform(post("/cart/add")
                        .session(session)
                        .param("bookId", "9")
                        .param("quantity", "1"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/checkout").session(session))
                .andExpect(status().isOk());

        // Aplica o cupom de troca gerado no Cenário 10 (valor R$ 24,00) -> Restante R$ 10,00
        mockMvc.perform(post("/checkout/coupons/apply")
                        .session(session)
                        .param("exchangeCouponIds", scenario10GeneratedCouponId.toString()))
                .andExpect(status().is3xxRedirection());

        Long card1Id = getCustomerCards(1L).get(0).getId();

        // Paga os R$ 10,00 restantes no cartão
        mockMvc.perform(post("/checkout/cards/update-payment")
                        .session(session)
                        .param("cardId", card1Id.toString())
                        .param("paymentValue", "10.00"))
                .andExpect(status().is3xxRedirection());

        MvcResult result = mockMvc.perform(post("/order/create")
                        .session(session)
                        .param("simulateGatewayResult", "APPROVED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/order/success"))
                .andReturn();

        Long newOrderId = (Long) result.getFlashMap().get("orderId");
        assertNotNull(newOrderId);
        assertEquals("APROVADA", orderRepository.findById(newOrderId).orElseThrow().getStatus());

        // Verifica que o cupom de troca gerado na devolução foi consumido
        assertTrue(exchangeCouponRepository.findById(scenario10GeneratedCouponId).orElseThrow().getIsUsed());
    }
}
