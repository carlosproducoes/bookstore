package br.com.fatecmogidascruzes.bookstore.customer.controllers;

import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.usecases.*;
import br.com.fatecmogidascruzes.bookstore.order.usecases.FindOrdersByCustomer;
import org.springframework.stereotype.Controller;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class CustomerController {
    private final FindCustomers findCustomers;
    private final CreateCustomer createCustomer;
    private final FindCustomerByCode findCustomerByCode;
    private final InactivateCustomer inactivateCustomer;
    private final DeleteCustomer deleteCustomer;
    private final ChangeCustomerPassword changeCustomerPassword;
    private final UpdateCustomer updateCustomer;
    private final FindOrdersByCustomer findOrdersByCustomer;

    public CustomerController(FindCustomers findCustomers, CreateCustomer createCustomer,
                            FindCustomerByCode findCustomerByCode, InactivateCustomer inactivateCustomer,
                            DeleteCustomer deleteCustomer, ChangeCustomerPassword changeCustomerPassword,
                            UpdateCustomer updateCustomer, FindOrdersByCustomer findOrdersByCustomer) {
        this.findCustomers = findCustomers;
        this.createCustomer = createCustomer;
        this.findCustomerByCode = findCustomerByCode;
        this.inactivateCustomer = inactivateCustomer;
        this.deleteCustomer = deleteCustomer;
        this.changeCustomerPassword = changeCustomerPassword;
        this.updateCustomer = updateCustomer;
        this.findOrdersByCustomer = findOrdersByCustomer;
    }

    @GetMapping("/admin/customers")
    public String index(String code, String name, String cpf, String email, String status, Model model) {
        Map<String, String> filter = new LinkedHashMap<>();
        filter.put("code", trim(code));
        filter.put("name", trim(name));
        filter.put("cpf", trim(cpf));
        filter.put("email", trim(email));
        filter.put("status", trim(status));
        model.addAttribute("filter", filter);
        model.addAttribute("filtered", filter.values().stream().anyMatch(v -> !v.isEmpty()));
        model.addAttribute("customers", findCustomers.execute(new FindCustomers.Input(code, name, cpf, email, status)));
        return "admin/customers/index";
    }

    @GetMapping("/admin/customers/new")
    public String create(Model model) {
        model.addAttribute("customerForm", new CustomerForm());
        return "admin/customers/new";
    }

    @PostMapping("/admin/customers")
    public String store(@Valid @ModelAttribute("customerForm") CustomerForm form,
                        BindingResult bindingResult, Model model, RedirectAttributes redirect) {
        // Com "usar também para cobrança" marcado, os campos de cobrança vêm vazios e não são validados.
        boolean hasErrors = bindingResult.hasGlobalErrors() || bindingResult.getFieldErrors().stream()
                .anyMatch(e -> !(form.sameAddress() && e.getField().startsWith("billingAddress")));
        if (hasErrors) {
            return "admin/customers/new";
        }

        try {
            var deliveryData = form.deliveryAddress().toData();
            var billingData = form.sameAddress() ? deliveryData : form.billingAddress().toData();

            createCustomer.execute(new CreateCustomer.Input(
                    form.name(), form.gender(), form.birth(), form.cpf(), form.email(),
                    form.phoneType(), form.ddd(), form.phoneNumber(), form.password(), form.passwordConfirmation(),
                    deliveryData, billingData));
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            return "admin/customers/new";
        }
        redirect.addFlashAttribute("success", "Cliente " + form.name() + " cadastrado.");
        return "redirect:/admin/customers";
    }

    @GetMapping("/admin/customers/{id}")
    public String details(@PathVariable String id, Model model) {
        model.addAttribute("passwordForm", new PasswordForm(null, null));
        return detailsView(id, model);
    }

    @PostMapping("/admin/customers/{id}/inactivate")
    public String inactivate(@PathVariable String id, RedirectAttributes redirect) {
        inactivateCustomer.execute(id);
        redirect.addFlashAttribute("success", "Cliente inativado.");
        return "redirect:/admin/customers/" + id;
    }

    @PostMapping("/admin/customers/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes redirect) {
        deleteCustomer.execute(id);
        redirect.addFlashAttribute("success", "Cliente " + id + " excluído.");
        return "redirect:/admin/customers";
    }

    @PostMapping("/admin/customers/{id}/password")
    public String changePassword(@PathVariable String id, @Valid @ModelAttribute("passwordForm") PasswordForm form,
                                 BindingResult bindingResult, Model model, RedirectAttributes redirect) {
        if (!bindingResult.hasErrors()) {
            try {
                changeCustomerPassword.execute(new ChangeCustomerPassword.Input(id, form.password(), form.confirmation()));
                redirect.addFlashAttribute("success", "Senha alterada.");
                return "redirect:/admin/customers/" + id;
            } catch (IllegalArgumentException exception) {
                model.addAttribute("error", exception.getMessage());
            }
        }
        return detailsView(id, model);
    }

    @GetMapping("/admin/customers/{id}/edit")
    public String edit(@PathVariable String id, Model model) {
        var customer = findCustomerByCode.execute(id);
        model.addAttribute("customerCode", id);
        model.addAttribute("customerForm", new EditForm(customer.getName(), customer.getGender(), customer.getBirth(),
                customer.getCpf(), customer.getEmail(), customer.getPhoneType(), customer.getDdd(), customer.getPhoneNumber()));
        return "admin/customers/edit";
    }

    @PostMapping("/admin/customers/{id}/edit")
    public String update(@PathVariable String id, @Valid @ModelAttribute("customerForm") EditForm form,
                         BindingResult bindingResult, Model model, RedirectAttributes redirect) {
        model.addAttribute("customerCode", id);
        if (bindingResult.hasErrors()) {
            return "admin/customers/edit";
        }
        try {
            updateCustomer.execute(new UpdateCustomer.Input(id, form.name(), form.gender(), form.birth(), form.cpf(), form.email(),
                    form.phoneType(), form.ddd(), form.phoneNumber()));
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            return "admin/customers/edit";
        }
        redirect.addFlashAttribute("success", "Dados atualizados.");
        return "redirect:/admin/customers/" + id;
    }

    private String detailsView(String code, Model model) {
        Customer customer = findCustomerByCode.execute(code);
        model.addAttribute("customer", customer);
        model.addAttribute("orders", findOrdersByCustomer.execute(customer.getId()));
        return "admin/customers/details";
    }

    private static String trim(String value) { return value == null ? "" : value.trim(); }

    public record CustomerForm(
            @NotBlank(message = "Informe o nome.") String name,
            @NotBlank(message = "Selecione o gênero.") String gender,
            @NotNull(message = "Informe a data de nascimento.") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birth,
            @NotBlank(message = "Informe o CPF.") String cpf,
            @NotBlank(message = "Informe o e-mail.") @Email(message = "E-mail inválido.") String email,
            @NotBlank(message = "Selecione o tipo de telefone.") String phoneType,
            @NotBlank(message = "Informe o DDD.") String ddd,
            @NotBlank(message = "Informe o número do telefone.") String phoneNumber,
            @NotBlank(message = "Informe a senha.") String password,
            @NotBlank(message = "Confirme a senha.") String passwordConfirmation,
            @Valid AddressForm deliveryAddress,
            @Valid AddressForm billingAddress,
            boolean sameAddress) {
        public record AddressForm(
                @NotBlank(message = "Informe a identificação do endereço.") String label,
                @NotBlank(message = "Selecione o tipo de residência.") String residenceType,
                @NotBlank(message = "Selecione o tipo de logradouro.") String streetType,
                @NotBlank(message = "Informe o logradouro.") String street,
                @NotBlank(message = "Informe o número.") String number,
                @NotBlank(message = "Informe o bairro.") String neighborhood,
                @NotBlank(message = "Informe o CEP.") String cep,
                @NotBlank(message = "Selecione a cidade.") String city,
                @NotBlank(message = "Selecione o estado.") String state,
                String notes) {
            public AddressForm() {
                this(null, null, null, null, null, null, null, null, null, null);
            }

            private CreateCustomer.AddressData toData() {
                return new CreateCustomer.AddressData(label, residenceType, streetType, street, number,
                    neighborhood, cep, city, state, notes);
            }
        }

        /** Endereços nunca nulos: a seção de cobrança desativada não envia campos, e o template lê billingAddress.*. */
        public CustomerForm {
            if (deliveryAddress == null) deliveryAddress = new AddressForm();
            if (billingAddress == null) billingAddress = new AddressForm();
        }

        public CustomerForm() {
            this(null, null, null, null, null, null, null, null, null, null,
                    new AddressForm(), new AddressForm(), false);
        }
    }

    public record EditForm(@NotBlank(message = "Informe o nome.") String name,
                           @NotBlank(message = "Selecione o gênero.") String gender,
                           @NotNull(message = "Informe a data de nascimento.") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birth,
                           @NotBlank(message = "Informe o CPF.") String cpf,
                           @NotBlank(message = "Informe o e-mail.") @Email(message = "E-mail inválido.") String email,
                           @NotBlank(message = "Selecione o tipo de telefone.") String phoneType,
                           @NotBlank(message = "Informe o DDD.") String ddd,
                           @NotBlank(message = "Informe o número do telefone.") String phoneNumber) {}

    public record PasswordForm(@NotBlank(message = "Informe a nova senha.") String password,
                               @NotBlank(message = "Confirme a nova senha.") String confirmation) {}
}
