package br.com.fatecmogidascruzes.bookstore;

import br.com.fatecmogidascruzes.bookstore.analytics.dtos.SalesAnalyticsResponseDTO;
import br.com.fatecmogidascruzes.bookstore.analytics.dtos.SalesSeriesDTO;
import br.com.fatecmogidascruzes.bookstore.analytics.usecases.AnalyzeSalesHistory;
import br.com.fatecmogidascruzes.bookstore.core.simulation.SimulationController;
import br.com.fatecmogidascruzes.bookstore.order.entities.Order;
import br.com.fatecmogidascruzes.bookstore.order.entities.OrderItem;
import br.com.fatecmogidascruzes.bookstore.order.repositories.OrderRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Roteiro mínimo de demonstração (8 cenários funcionais automatizados) para
 * Análise Gráfica do Histórico de Vendas por Categoria (RF0055, RNF0043, RNF0011).
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SalesAnalyticsFunctionalTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AnalyzeSalesHistory analyzeSalesHistory;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private MockHttpSession adminSession;
    private MockHttpSession customerSession;

    @BeforeEach
    void setUpSessionsAndEnsureOrder18InTransport() {
        adminSession = new MockHttpSession();
        adminSession.setAttribute(SimulationController.SESSION_ROLE_KEY, SimulationController.ROLE_ADMIN);

        customerSession = new MockHttpSession();
        customerSession.setAttribute(SimulationController.SESSION_ROLE_KEY, SimulationController.ROLE_CUSTOMER);
        customerSession.setAttribute("LOGGED_CUSTOMER_ID", 1L);

        // Garante que o Pedido #18 (de 2026-06-20, categoria Fantasia, R$ 200,00) inicie EM TRANSPORTE antes de cada teste
        transactionTemplate.executeWithoutResult(status -> {
            orderRepository.findById(18L).ifPresent(order -> {
                if (!"EM TRANSPORTE".equals(order.getStatus())) {
                    order.setStatus("EM TRANSPORTE");
                    for (OrderItem item : order.getItems()) {
                        item.setStatus("EM TRANSPORTE");
                    }
                    orderRepository.save(order);
                }
            });
        });
    }

    @AfterEach
    void restoreOrder18StatusAfterTest() {
        transactionTemplate.executeWithoutResult(status -> {
            orderRepository.findById(18L).ifPresent(order -> {
                if (!"EM TRANSPORTE".equals(order.getStatus())) {
                    order.setStatus("EM TRANSPORTE");
                    for (OrderItem item : order.getItems()) {
                        item.setStatus("EM TRANSPORTE");
                    }
                    orderRepository.save(order);
                }
            });
        });
    }

    /**
     * CENÁRIO 1:
     * Consulta de uma categoria em um período válido, com valores mensais iguais
     * à soma das vendas ENTREGUE registradas na base.
     */
    @Test
    @org.junit.jupiter.api.Order(1)
    void cenario01_consultaDeUmaCategoriaEmPeriodoValidoComValoresIguaisASomaDasVendasEntregue() throws Exception {
        LocalDate start = LocalDate.of(2026, 1, 1);
        LocalDate end = LocalDate.of(2026, 6, 30);

        // Categoria 1 = Ficção Científica
        SalesAnalyticsResponseDTO result = analyzeSalesHistory.execute(start, end, List.of(1L));

        assertEquals(1, result.getSeries().size());
        SalesSeriesDTO ficcao = result.getSeries().get(0);
        assertEquals("Ficção Científica", ficcao.getCategoryName());

        // Valores mensais esperados de vendas ENTREGUE para Ficção Científica (01/2026 a 06/2026):
        // Jan: 100.00 | Fev: 180.00 | Mar: 220.00 | Abr: 0.00 (RN0073) | Mai: 250.00 | Jun: 300.00
        List<BigDecimal> expectedMonthly = List.of(
                new BigDecimal("100.00"),
                new BigDecimal("180.00"),
                new BigDecimal("220.00"),
                new BigDecimal("0.00"),
                new BigDecimal("250.00"),
                new BigDecimal("300.00")
        );
        assertEquals(expectedMonthly, ficcao.getData());
        assertEquals(new BigDecimal("1050.00"), ficcao.getTotalCategoryAmount());

        // Verifica também via endpoint HTTP da tela administrativa
        String html = mockMvc.perform(get("/admin/analytics/sales")
                        .session(adminSession)
                        .param("startDate", "2026-01-01")
                        .param("endDate", "2026-06-30")
                        .param("categoryIds", "1"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("Ficção Científica"));
        assertTrue(html.contains("R$ 1.050,00"));
    }

    /**
     * CENÁRIO 2:
     * Comparação entre duas ou mais categorias no período.
     */
    @Test
    @org.junit.jupiter.api.Order(2)
    void cenario02_comparacaoEntreDuasOuMaisCategoriasNoPeriodo() throws Exception {
        // Compara simultaneamente 3 categorias: Ficção Científica (1), Fantasia (2) e Romance (8)
        mockMvc.perform(get("/api/admin/analytics/sales")
                        .session(adminSession)
                        .param("startDate", "2026-01-01")
                        .param("endDate", "2026-06-30")
                        .param("categoryIds", "1", "2", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.series.length()").value(3))
                .andExpect(jsonPath("$.series[0].categoryName").value("Ficção Científica"))
                .andExpect(jsonPath("$.series[0].totalCategoryAmount").value(1050.00))
                .andExpect(jsonPath("$.series[1].categoryName").value("Fantasia"))
                .andExpect(jsonPath("$.series[1].totalCategoryAmount").value(690.00))
                .andExpect(jsonPath("$.series[2].categoryName").value("Romance"))
                .andExpect(jsonPath("$.series[2].totalCategoryAmount").value(340.00))
                .andExpect(jsonPath("$.grandTotal").value(2080.00));
    }

    /**
     * CENÁRIO 3:
     * Apresentação do resultado em gráfico de linhas, com valores em reais agrupados por mês.
     */
    @Test
    @org.junit.jupiter.api.Order(3)
    void cenario03_apresentacaoDoResultadoEmGraficoDeLinhasComValoresEmReaisAgrupadosPorMes() throws Exception {
        String html = mockMvc.perform(get("/admin/analytics/sales")
                        .session(adminSession)
                        .param("startDate", "2026-01-01")
                        .param("endDate", "2026-06-30")
                        .param("categoryIds", "1", "2"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // Verifica que o canvas do gráfico de linhas e a configuração type: 'line' estão presentes (RNF0043)
        assertTrue(html.contains("id=\"salesLineChart\""));
        assertTrue(html.contains("type: 'line'"));
        assertTrue(html.contains("currency: 'BRL'"));

        // Verifica que os meses estão agrupados no formato MM/yyyy (Critério 3.c)
        assertTrue(html.contains("01/2026"));
        assertTrue(html.contains("02/2026"));
        assertTrue(html.contains("03/2026"));
        assertTrue(html.contains("04/2026"));
        assertTrue(html.contains("05/2026"));
        assertTrue(html.contains("06/2026"));

        // Verifica formatação em Reais (Critério 3.e / RNF0044)
        assertTrue(html.contains("R$ 100,00"));
        assertTrue(html.contains("R$ 150,00"));
    }

    /**
     * CENÁRIO 4:
     * Alteração da data de início ou de fim resultando em um novo resultado no gráfico.
     */
    @Test
    @org.junit.jupiter.api.Order(4)
    void cenario04_alteracaoDaDataDeInicioOuDeFimResultandoEmNovoResultadoNoGrafico() throws Exception {
        // Consulta inicial de 6 meses (01/2026 a 06/2026) -> Total Ficção Científica = R$ 1.050,00
        SalesAnalyticsResponseDTO fullPeriod = analyzeSalesHistory.execute(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                List.of(1L, 2L)
        );
        assertEquals(6, fullPeriod.getLabels().size());
        assertEquals(new BigDecimal("1740.00"), fullPeriod.getGrandTotal());

        // Altera o período para 01/03/2026 a 31/05/2026 (3 meses: 03/2026, 04/2026 e 05/2026)
        // Ficção Científica: 220.00 + 0.00 + 250.00 = 470.00
        // Fantasia: 200.00 + 250.00 + 0.00 = 450.00 -> Grand Total = 920.00
        mockMvc.perform(get("/api/admin/analytics/sales")
                        .session(adminSession)
                        .param("startDate", "2026-03-01")
                        .param("endDate", "2026-05-31")
                        .param("categoryIds", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.labels.length()").value(3))
                .andExpect(jsonPath("$.labels[0]").value("03/2026"))
                .andExpect(jsonPath("$.labels[1]").value("04/2026"))
                .andExpect(jsonPath("$.labels[2]").value("05/2026"))
                .andExpect(jsonPath("$.series[0].totalCategoryAmount").value(470.00))
                .andExpect(jsonPath("$.series[1].totalCategoryAmount").value(450.00))
                .andExpect(jsonPath("$.grandTotal").value(920.00));
    }

    /**
     * CENÁRIO 5:
     * Compra com status diferente de ENTREGUE não contabilizada no gráfico.
     */
    @Test
    @org.junit.jupiter.api.Order(5)
    void cenario05_compraComStatusDiferenteDeEntregueNaoContabilizadaNoGrafico() throws Exception {
        // Em 06/2026 existem na base:
        // - Pedido #15 (ENTREGUE, Ficção Científica, R$ 300,00) -> DEVE entrar
        // - Pedido #16 (APROVADA, Ficção Científica, R$ 200,00) -> NÃO deve entrar
        // - Pedido #17 (REPROVADA, Fantasia, R$ 150,00) -> NÃO deve entrar
        // - Pedido #18 (EM TRANSPORTE, Fantasia, R$ 200,00) -> NÃO deve entrar
        assertEquals("APROVADA", orderRepository.findById(16L).orElseThrow().getStatus());
        assertEquals("REPROVADA", orderRepository.findById(17L).orElseThrow().getStatus());
        assertEquals("EM TRANSPORTE", orderRepository.findById(18L).orElseThrow().getStatus());

        mockMvc.perform(get("/api/admin/analytics/sales")
                        .session(adminSession)
                        .param("startDate", "2026-06-01")
                        .param("endDate", "2026-06-30")
                        .param("categoryIds", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.labels[0]").value("06/2026"))
                // Ficção Científica contabiliza apenas os R$ 300,00 do Pedido #15 (ignora os R$ 200,00 APROVADA do #16)
                .andExpect(jsonPath("$.series[0].data[0]").value(300.00))
                // Fantasia contabiliza R$ 0,00 (ignora os R$ 150,00 REPROVADA do #17 e os R$ 200,00 EM TRANSPORTE do #18)
                .andExpect(jsonPath("$.series[1].data[0]").value(0.00));
    }

    /**
     * CENÁRIO 6:
     * Compra que passa a ENTREGUE dentro do período refletida na consulta seguinte.
     */
    @Test
    @org.junit.jupiter.api.Order(6)
    void cenario06_compraQuePassaAEntregueDentroDoPeriodoRefletidaNaConsultaSeguinte() throws Exception {
        // 1. Consulta antes da entrega do Pedido #18: Fantasia em 06/2026 = R$ 0,00 (Total no semestre = R$ 690,00)
        mockMvc.perform(get("/api/admin/analytics/sales")
                        .session(adminSession)
                        .param("startDate", "2026-01-01")
                        .param("endDate", "2026-06-30")
                        .param("categoryIds", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.series[0].data[5]").value(0.00))
                .andExpect(jsonPath("$.series[0].totalCategoryAmount").value(690.00));

        // 2. Administrador confirma a entrega do Pedido #18 (EM TRANSPORTE -> ENTREGUE, R$ 200,00 em 2026-06-20)
        mockMvc.perform(post("/admin/orders/18/deliver").session(adminSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/orders"));

        Order deliveredOrder = orderRepository.findById(18L).orElseThrow();
        assertEquals("ENTREGUE", deliveredOrder.getStatus());

        // 3. Consulta seguinte no gráfico: Fantasia em 06/2026 passa imediatamente para R$ 200,00 (Total = R$ 890,00)!
        mockMvc.perform(get("/api/admin/analytics/sales")
                        .session(adminSession)
                        .param("startDate", "2026-01-01")
                        .param("endDate", "2026-06-30")
                        .param("categoryIds", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.series[0].data[5]").value(200.00))
                .andExpect(jsonPath("$.series[0].totalCategoryAmount").value(890.00));
    }

    /**
     * CENÁRIO 7:
     * Acesso ao gráfico permitido ao administrador e negado a outros perfis.
     */
    @Test
    @org.junit.jupiter.api.Order(7)
    void cenario07_acessoAoGraficoPermitidoAoAdministradorENegadoAOutrosPerfis() throws Exception {
        // 1. Perfil Cliente tenta acessar a página do gráfico -> NEGADO (HTTP 403 Forbidden)
        String deniedHtml = mockMvc.perform(get("/admin/analytics/sales").session(customerSession))
                .andExpect(status().isForbidden())
                .andReturn().getResponse().getContentAsString();
        assertTrue(deniedHtml.contains("id=\"access-denied-admin\""));

        // 2. Perfil Cliente tenta acessar a API do gráfico -> NEGADO (HTTP 403 Forbidden)
        mockMvc.perform(get("/api/admin/analytics/sales")
                        .session(customerSession)
                        .param("startDate", "2026-01-01")
                        .param("endDate", "2026-06-30")
                        .param("categoryIds", "1"))
                .andExpect(status().isForbidden());

        // 3. Perfil Administrador acessa a página e a API do gráfico -> PERMITIDO (HTTP 200 OK)
        mockMvc.perform(get("/admin/analytics/sales").session(adminSession))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/analytics/sales")
                        .session(adminSession)
                        .param("startDate", "2026-01-01")
                        .param("endDate", "2026-06-30")
                        .param("categoryIds", "1"))
                .andExpect(status().isOk());
    }

    /**
     * CENÁRIO 8:
     * Tempo de resposta da consulta de até 1 segundo (RNF0011).
     */
    @Test
    @org.junit.jupiter.api.Order(8)
    void cenario08_tempoDeRespostaDaConsultaDeAteUmSegundo() throws Exception {
        long startWallClock = System.currentTimeMillis();

        SalesAnalyticsResponseDTO response = analyzeSalesHistory.execute(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                List.of(1L, 2L, 3L, 8L)
        );

        long totalWallClockMs = System.currentTimeMillis() - startWallClock;

        assertTrue(response.getElapsedMs() <= 1000L,
                "Tempo interno da consulta deve ser <= 1000 ms (RNF0011), mas foi: " + response.getElapsedMs() + " ms");
        assertTrue(totalWallClockMs <= 1000L,
                "Tempo total de resposta deve ser <= 1000 ms (RNF0011), mas foi: " + totalWallClockMs + " ms");
    }
}
