package br.com.fatecmogidascruzes.bookstore.customer.controllers;

import br.com.fatecmogidascruzes.bookstore.customer.usecases.*;
import org.springframework.stereotype.Controller;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.ui.Model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Controller
public class CustomerController {
    private final FindCustomers findCustomers;
    private final CreateCustomer createCustomer;
    private final FindCustomerByCode findCustomerByCode;
    private final InactivateCustomer inactivateCustomer;
    private final DeleteCustomer deleteCustomer;
    private final ChangeCustomerPassword changeCustomerPassword;
    private final UpdateCustomer updateCustomer;

    public CustomerController(FindCustomers findCustomers, CreateCustomer createCustomer,
                            FindCustomerByCode findCustomerByCode, InactivateCustomer inactivateCustomer,
                            DeleteCustomer deleteCustomer, ChangeCustomerPassword changeCustomerPassword,
                            UpdateCustomer updateCustomer) {
        this.findCustomers = findCustomers;
        this.createCustomer = createCustomer;
        this.findCustomerByCode = findCustomerByCode;
        this.inactivateCustomer = inactivateCustomer;
        this.deleteCustomer = deleteCustomer;
        this.changeCustomerPassword = changeCustomerPassword;
        this.updateCustomer = updateCustomer;
    }

    @GetMapping("/admin/customers")
    public String index(String code, String name, String cpf, String email, String status, Model model) {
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
                        BindingResult bindingResult, Model model) {
        if (form.billingAddress() == null) {
            model.addAttribute("customerForm", new CustomerForm(form.name(), form.gender(), form.birth(),
                    form.cpf(), form.email(), form.phoneType(), form.ddd(), form.phoneNumber(),
                    form.password(), form.passwordConfirmation(), form.deliveryAddress(),
                    new CustomerForm.AddressForm(), form.sameAddress()));
        }
        if (bindingResult.hasErrors()) {
            return "admin/customers/new";
        }

        try {
            var deliveryData = form.deliveryAddress() != null ? form.deliveryAddress().toData() : null;
            var billingData = form.sameAddress() ? deliveryData : (form.billingAddress() != null ? form.billingAddress().toData() : deliveryData);
            
            createCustomer.execute(new CreateCustomer.Input(
                    form.name(), form.gender(), form.birth(), form.cpf(), form.email(),
                    form.phoneType(), form.ddd(), form.phoneNumber(), form.password(), form.passwordConfirmation(),
                    deliveryData, billingData));
        } catch (IllegalArgumentException exception) {
            model.addAttribute("formError", exception.getMessage());
            return "admin/customers/new";
        }
        return "redirect:/admin/customers";
    }

    @GetMapping("/admin/customers/{id}")
    public String details(@PathVariable String id, Model model) {
        model.addAttribute("customer", findCustomerByCode.execute(id));
        model.addAttribute("passwordForm", new PasswordForm(null, null));
        return "admin/customers/details";
    }

    @PostMapping("/admin/customers/{id}/inactivate")
    public String inactivate(@PathVariable String id) {
        inactivateCustomer.execute(id);
        return "redirect:/admin/customers/" + id;
    }

    @PostMapping("/admin/customers/{id}/delete")
    public String delete(@PathVariable String id) {
        deleteCustomer.execute(id);
        return "redirect:/admin/customers";
    }

    @PostMapping("/admin/customers/{id}/password")
    public String changePassword(@PathVariable String id, @Valid @ModelAttribute("passwordForm") PasswordForm form,
                                 BindingResult bindingResult, Model model) {
        if (!bindingResult.hasErrors()) {
            try {
                changeCustomerPassword.execute(new ChangeCustomerPassword.Input(id, form.password(), form.confirmation()));
                return "redirect:/admin/customers/" + id;
            } catch (IllegalArgumentException exception) {
                model.addAttribute("passwordError", exception.getMessage());
            }
        }
        model.addAttribute("customer", findCustomerByCode.execute(id));
        return "admin/customers/details";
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
                         BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("customerCode", id);
            return "admin/customers/edit";
        }
        try {
            updateCustomer.execute(new UpdateCustomer.Input(id, form.name(), form.gender(), form.birth(), form.cpf(), form.email(),
                    form.phoneType(), form.ddd(), form.phoneNumber()));
        } catch (IllegalArgumentException exception) {
            model.addAttribute("formError", exception.getMessage());
            return "admin/customers/edit";
        }
        return "redirect:/admin/customers/" + id;
    }

    public record CustomerForm(
            @NotBlank String name,
            @NotBlank String gender,
            @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birth,
            @NotBlank String cpf,
            @NotBlank @Email String email,
            @NotBlank String phoneType,
            @NotBlank String ddd,
            @NotBlank String phoneNumber,
            @NotBlank String password,
            @NotBlank String passwordConfirmation,
            @Valid AddressForm deliveryAddress,
            @Valid AddressForm billingAddress,
            boolean sameAddress) {
        public record AddressForm(
                String label,
                String residenceType,
                String streetType,
                String street,
                String number,
                String neighborhood,
                String cep,
                String city,
                String state,
                String notes) {
            public AddressForm() {
                this(null, null, null, null, null, null, null, null, null, null);
            }

            private CreateCustomer.AddressData toData() {
                return new CreateCustomer.AddressData(label, residenceType, streetType, street, number,
                    neighborhood, cep, city, state, notes);
            }
        }

        public CustomerForm() {
            this(null, null, null, null, null, null, null, null, null, null,
                    new AddressForm(null, null, null, null, null, null, null, null, null, null),
                    new AddressForm(null, null, null, null, null, null, null, null, null, null), false);
        }
    }

    public record EditForm(@NotBlank String name, @NotBlank String gender,
                           @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birth,
                           @NotBlank String cpf, @NotBlank @Email String email, @NotBlank String phoneType,
                           @NotBlank String ddd, @NotBlank String phoneNumber) {}

    public record PasswordForm(@NotBlank String password, @NotBlank String confirmation) {}
}
