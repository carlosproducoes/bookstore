package br.com.fatecmogidascruzes.bookstore.customer.controllers;

import br.com.fatecmogidascruzes.bookstore.customer.entities.AddressType;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerAddress;
import br.com.fatecmogidascruzes.bookstore.customer.entities.ResidenceType;
import br.com.fatecmogidascruzes.bookstore.customer.entities.StreetType;
import br.com.fatecmogidascruzes.bookstore.customer.usecases.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AddressController {
    private final FindCustomerAddresses findCustomerAddresses;
    private final FindCustomerAddressById findCustomerAddressById;
    private final CreateCustomerAddress createCustomerAddress;
    private final UpdateCustomerAddress updateCustomerAddress;
    private final DeleteCustomerAddress deleteCustomerAddress;

    public AddressController(FindCustomerAddresses findCustomerAddresses,
                             FindCustomerAddressById findCustomerAddressById,
                             CreateCustomerAddress createCustomerAddress,
                             UpdateCustomerAddress updateCustomerAddress,
                             DeleteCustomerAddress deleteCustomerAddress) {
        this.findCustomerAddresses = findCustomerAddresses;
        this.findCustomerAddressById = findCustomerAddressById;
        this.createCustomerAddress = createCustomerAddress;
        this.updateCustomerAddress = updateCustomerAddress;
        this.deleteCustomerAddress = deleteCustomerAddress;
    }

    @GetMapping("/admin/customers/{customerCode}/addresses")
    public String index(@PathVariable String customerCode, Model model) {
        model.addAttribute("customerCode", customerCode);
        model.addAttribute("addresses", findCustomerAddresses.execute(customerCode));
        return "admin/customers/addresses/index";
    }

    @GetMapping("/admin/customers/{customerCode}/addresses/new")
    public String create(@PathVariable String customerCode, Model model) {
        model.addAttribute("customerCode", customerCode);
        model.addAttribute("addressForm", new AddressForm());
        return "admin/customers/addresses/form";
    }

    @PostMapping("/admin/customers/{customerCode}/addresses")
    public String store(@PathVariable String customerCode, @Valid @ModelAttribute("addressForm") AddressForm form,
                        BindingResult bindingResult, Model model, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return formView(customerCode, form, model);
        }
        try {
            createCustomerAddress.execute(new CreateCustomerAddress.Input(customerCode, form.toData()));
            redirect.addFlashAttribute("success", "Endereço cadastrado.");
            return "redirect:/admin/customers/" + customerCode + "/addresses";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            return formView(customerCode, form, model);
        }
    }

    @GetMapping("/admin/customers/{customerCode}/addresses/{id}/edit")
    public String edit(@PathVariable String customerCode, @PathVariable Long id, Model model) {
        model.addAttribute("customerCode", customerCode);
        model.addAttribute("addressId", id);
        model.addAttribute("addressForm", AddressForm.from(findCustomerAddressById.execute(new FindCustomerAddressById.Input(customerCode, id))));
        return "admin/customers/addresses/form";
    }

    @PostMapping("/admin/customers/{customerCode}/addresses/{id}")
    public String update(@PathVariable String customerCode, @PathVariable Long id,
                         @Valid @ModelAttribute("addressForm") AddressForm form,
                         BindingResult bindingResult, Model model, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("customerCode", customerCode);
            model.addAttribute("addressId", id);
            return formView(customerCode, form, model);
        }
        try {
            updateCustomerAddress.execute(new UpdateCustomerAddress.Input(customerCode, id, form.toData()));
            redirect.addFlashAttribute("success", "Endereço atualizado.");
            return "redirect:/admin/customers/" + customerCode + "/addresses";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("customerCode", customerCode);
            model.addAttribute("addressId", id);
            return formView(customerCode, form, model);
        }
    }

    @PostMapping("/admin/customers/{customerCode}/addresses/{id}/delete")
    public String delete(@PathVariable String customerCode, @PathVariable Long id, RedirectAttributes redirect) {
        try {
            deleteCustomerAddress.execute(new DeleteCustomerAddress.Input(customerCode, id));
            redirect.addFlashAttribute("success", "Endereço excluído.");
        } catch (IllegalArgumentException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/customers/" + customerCode + "/addresses";
    }

    private String formView(String customerCode, AddressForm form, Model model) {
        model.addAttribute("customerCode", customerCode);
        return "admin/customers/addresses/form";
    }

    /** Nomes iguais às colunas de customer_addresses (alias, zipCode, observations). */
    public record AddressForm(
            @NotBlank(message = "Informe a identificação do endereço.") String alias,
            @NotNull(message = "Selecione o tipo de endereço.") AddressType type,
            @NotNull(message = "Selecione o tipo de residência.") ResidenceType residenceType,
            @NotNull(message = "Selecione o tipo de logradouro.") StreetType streetType,
            @NotBlank(message = "Informe o logradouro.") String street,
            @NotBlank(message = "Informe o número.") String number,
            @NotBlank(message = "Informe o bairro.") String neighborhood,
            @NotBlank(message = "Informe o CEP.") String zipCode,
            @NotBlank(message = "Selecione a cidade.") String city,
            @NotBlank(message = "Selecione o estado.") String state,
            String observations) {
        public AddressForm() {
            this(null, null, null, null, null, null, null, null, null, null, null);
        }

        private CreateCustomerAddress.AddressData toData() {
            return new CreateCustomerAddress.AddressData(alias, type, residenceType, streetType, street, number,
                    neighborhood, zipCode, city, state, observations);
        }

        private static AddressForm from(CustomerAddress address) {
            return new AddressForm(address.getAlias(), address.getType(), address.getResidenceType(),
                    address.getStreetType(), address.getStreet(), address.getNumber(), address.getNeighborhood(),
                    address.getZipCode(), address.getCity(), address.getState(), address.getObservations());
        }
    }
}
