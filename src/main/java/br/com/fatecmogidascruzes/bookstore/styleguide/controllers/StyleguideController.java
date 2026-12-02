package br.com.fatecmogidascruzes.bookstore.styleguide.controllers;

import br.com.fatecmogidascruzes.bookstore.customer.entities.AddressType;
import br.com.fatecmogidascruzes.bookstore.customer.entities.Gender;
import br.com.fatecmogidascruzes.bookstore.customer.entities.PhoneType;
import br.com.fatecmogidascruzes.bookstore.customer.entities.ResidenceType;
import br.com.fatecmogidascruzes.bookstore.customer.entities.StreetType;
import br.com.fatecmogidascruzes.bookstore.catalog.entities.Book;
import br.com.fatecmogidascruzes.bookstore.catalog.repositories.BookRepository;
import br.com.fatecmogidascruzes.bookstore.core.exceptions.NotFoundException;
import br.com.fatecmogidascruzes.bookstore.core.web.BookCoverStyle;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CardBrandRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.IOException;
import java.util.List;

/**
 * Catálogo visual dos componentes (fragments/layout.html, fragments/ui.html, address-fields, card-fields).
 * Referência para quem cria ou altera telas — humano ou IA. Regras em docs/UI_GUIDELINES.md.
 */
@Controller
public class StyleguideController {

    private final BookRepository bookRepository;
    private final CardBrandRepository cardBrandRepository;

    public StyleguideController(BookRepository bookRepository, CardBrandRepository cardBrandRepository) {
        this.bookRepository = bookRepository;
        this.cardBrandRepository = cardBrandRepository;
    }

    @GetMapping("/styleguide")
    public String index(Model model) {
        List<Book> books = bookRepository.findByIsActiveTrue();
        model.addAttribute("books", books.stream().limit(8).toList());
        model.addAttribute("sampleBook", books.isEmpty() ? new Book() : books.get(0));
        model.addAttribute("palettes", BookCoverStyle.PALETTES);
        model.addAttribute("variants", List.of(0, 1, 2, 3));
        model.addAttribute("statuses", List.of("EM PROCESSAMENTO", "APROVADA", "REPROVADA", "EM TRANSPORTE",
                "ENTREGUE", "EM TROCA", "TROCA AUTORIZADA", "TROCADO", "ATIVO", "INATIVO"));
        model.addAttribute("brands", cardBrandRepository.findAllByOrderByName());
        model.addAttribute("today", java.time.LocalDate.now());
        DemoForm demoForm = new DemoForm();
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(demoForm, "demoForm");
        errors.rejectValue("email", "Email", "Informe um e-mail válido.");
        model.addAttribute("demoForm", demoForm);
        model.addAttribute(BindingResult.MODEL_KEY_PREFIX + "demoForm", errors);
        model.addAttribute("success", "Cliente cadastrado com sucesso.");
        model.addAttribute("warning", "O bloqueio dos itens do carrinho expira em 5 minutos.");
        return "styleguide/index";
    }

    /** Prévia das páginas de erro padrão (templates/error.html). */
    @GetMapping("/styleguide/erro/{status}")
    public void errorPreview(@PathVariable int status, HttpServletResponse response) throws IOException {
        switch (status) {
            case 404 -> throw new NotFoundException("Livro não encontrado");
            case 400 -> throw new IllegalArgumentException("A data final deve ser posterior à data inicial.");
            case 403 -> response.sendError(403, "Acesso negado. O histórico de vendas é restrito ao perfil Administrador.");
            case 405 -> response.sendError(405);
            default -> throw new IllegalStateException("Erro de demonstração gerado pelo /styleguide");
        }
    }

    /** Objeto de formulário só para exibir os fragmentos de campo (mesmos nomes dos formulários reais). */
    public static class DemoForm {
        private String name = "Maria da Silva";
        private String email = "email-invalido";
        private String cpf = "12345678901";
        private String alias = "Casa";
        private AddressType type = AddressType.DELIVERY;
        private ResidenceType residenceType = ResidenceType.HOUSE;
        private StreetType streetType = StreetType.STREET;
        private String street = "das Flores";
        private String number = "123";
        private String neighborhood = "Centro";
        private String zipCode = "08780000";
        private String state = "SP";
        private String city = "Mogi das Cruzes";
        private String observations;
        private String cardNumber;
        private String printedName = "MARIA DA SILVA";
        private Long brandId;
        private String securityCode;
        private boolean preferred = true;
        private Gender gender = Gender.FEMALE;
        private java.time.LocalDate birthDate = java.time.LocalDate.of(1990, 5, 20);
        private PhoneType phoneType = PhoneType.MOBILE;
        private String ddd = "11";
        private String phoneNumber = "912345678";
        private String password;
        private String passwordConfirmation;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getCpf() { return cpf; }
        public void setCpf(String cpf) { this.cpf = cpf; }
        public String getAlias() { return alias; }
        public void setAlias(String alias) { this.alias = alias; }
        public AddressType getType() { return type; }
        public void setType(AddressType type) { this.type = type; }
        public ResidenceType getResidenceType() { return residenceType; }
        public void setResidenceType(ResidenceType residenceType) { this.residenceType = residenceType; }
        public StreetType getStreetType() { return streetType; }
        public void setStreetType(StreetType streetType) { this.streetType = streetType; }
        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }
        public String getNumber() { return number; }
        public void setNumber(String number) { this.number = number; }
        public String getNeighborhood() { return neighborhood; }
        public void setNeighborhood(String neighborhood) { this.neighborhood = neighborhood; }
        public String getZipCode() { return zipCode; }
        public void setZipCode(String zipCode) { this.zipCode = zipCode; }
        public String getState() { return state; }
        public void setState(String state) { this.state = state; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public String getObservations() { return observations; }
        public void setObservations(String observations) { this.observations = observations; }
        public String getCardNumber() { return cardNumber; }
        public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
        public String getPrintedName() { return printedName; }
        public void setPrintedName(String printedName) { this.printedName = printedName; }
        public Long getBrandId() { return brandId; }
        public void setBrandId(Long brandId) { this.brandId = brandId; }
        public String getSecurityCode() { return securityCode; }
        public void setSecurityCode(String securityCode) { this.securityCode = securityCode; }
        public boolean isPreferred() { return preferred; }
        public void setPreferred(boolean preferred) { this.preferred = preferred; }
        public Gender getGender() { return gender; }
        public void setGender(Gender gender) { this.gender = gender; }
        public java.time.LocalDate getBirthDate() { return birthDate; }
        public void setBirthDate(java.time.LocalDate birthDate) { this.birthDate = birthDate; }
        public PhoneType getPhoneType() { return phoneType; }
        public void setPhoneType(PhoneType phoneType) { this.phoneType = phoneType; }
        public String getDdd() { return ddd; }
        public void setDdd(String ddd) { this.ddd = ddd; }
        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getPasswordConfirmation() { return passwordConfirmation; }
        public void setPasswordConfirmation(String passwordConfirmation) { this.passwordConfirmation = passwordConfirmation; }
    }
}
