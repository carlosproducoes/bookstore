package br.com.fatecmogidascruzes.bookstore.customer.controllers;

import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerAddress;
import br.com.fatecmogidascruzes.bookstore.customer.usecases.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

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
                        BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return formView(customerCode, form, model);
        }
        try {
            createCustomerAddress.execute(new CreateCustomerAddress.Input(customerCode, form.toData()));
            return "redirect:/admin/customers/" + customerCode + "/addresses";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("formError", exception.getMessage());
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
                         BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("customerCode", customerCode);
            model.addAttribute("addressId", id);
            return formView(customerCode, form, model);
        }
        try {
            updateCustomerAddress.execute(new UpdateCustomerAddress.Input(customerCode, id, form.toData()));
            return "redirect:/admin/customers/" + customerCode + "/addresses";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("formError", exception.getMessage());
            model.addAttribute("customerCode", customerCode);
            model.addAttribute("addressId", id);
            return formView(customerCode, form, model);
        }
    }

    @PostMapping("/admin/customers/{customerCode}/addresses/{id}/delete")
    public String delete(@PathVariable String customerCode, @PathVariable Long id, Model model) {
        try {
            deleteCustomerAddress.execute(new DeleteCustomerAddress.Input(customerCode, id));
            return "redirect:/admin/customers/" + customerCode + "/addresses";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("customerCode", customerCode);
            model.addAttribute("addresses", findCustomerAddresses.execute(customerCode));
            model.addAttribute("formError", exception.getMessage());
            return "admin/customers/addresses/index";
        }
    }

    private String formView(String customerCode, AddressForm form, Model model) {
        model.addAttribute("customerCode", customerCode);
        return "admin/customers/addresses/form";
    }

    public record AddressForm(
            @NotBlank String label,
            @NotBlank String type,
            @NotBlank String residenceType,
            @NotBlank String streetType,
            @NotBlank String street,
            @NotBlank String number,
            @NotBlank String neighborhood,
            @NotBlank String cep,
            @NotBlank String city,
            @NotBlank String state,
            String notes) {
        public AddressForm() {
            this(null, null, null, null, null, null, null, null, null, null, null);
        }

        private CreateCustomerAddress.AddressData toData() {
            return new CreateCustomerAddress.AddressData(label, type, residenceType, streetType, street, number,
                    neighborhood, cep, city, state, notes);
        }

        private static AddressForm from(CustomerAddress address) {
            return new AddressForm(address.getLabel(), address.getType(), address.getResidenceType(),
                    address.getStreetType(), address.getStreet(), address.getNumber(), address.getNeighborhood(),
                    address.getCep(), address.getCity(), address.getState(), address.getNotes());
        }
    }
}
