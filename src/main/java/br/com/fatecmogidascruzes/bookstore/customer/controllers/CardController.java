package br.com.fatecmogidascruzes.bookstore.customer.controllers;

import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerCard;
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
public class CardController {
    private final FindCustomerCards findCustomerCards;
    private final FindCardBrands findCardBrands;
    private final FindCustomerCardById findCustomerCardById;
    private final CreateCustomerCard createCustomerCard;
    private final UpdateCustomerCard updateCustomerCard;
    private final SetPreferredCustomerCard setPreferredCustomerCard;
    private final DeleteCustomerCard deleteCustomerCard;

    public CardController(FindCustomerCards findCustomerCards, FindCardBrands findCardBrands,
                          FindCustomerCardById findCustomerCardById, CreateCustomerCard createCustomerCard,
                          UpdateCustomerCard updateCustomerCard, SetPreferredCustomerCard setPreferredCustomerCard,
                          DeleteCustomerCard deleteCustomerCard) {
        this.findCustomerCards = findCustomerCards;
        this.findCardBrands = findCardBrands;
        this.findCustomerCardById = findCustomerCardById;
        this.createCustomerCard = createCustomerCard;
        this.updateCustomerCard = updateCustomerCard;
        this.setPreferredCustomerCard = setPreferredCustomerCard;
        this.deleteCustomerCard = deleteCustomerCard;
    }

    @GetMapping("/admin/customers/{customerCode}/cards")
    public String index(@PathVariable String customerCode, Model model) {
        model.addAttribute("customerCode", customerCode);
        model.addAttribute("cards", findCustomerCards.execute(customerCode));
        return "admin/customers/cards/index";
    }

    @GetMapping("/admin/customers/{customerCode}/cards/new")
    public String create(@PathVariable String customerCode, Model model) {
        findCustomerCards.execute(customerCode);
        model.addAttribute("customerCode", customerCode);
        model.addAttribute("brands", findCardBrands.execute(null));
        model.addAttribute("cardForm", new CardForm());
        return "admin/customers/cards/form";
    }

    @PostMapping("/admin/customers/{customerCode}/cards")
    public String store(@PathVariable String customerCode, @Valid @ModelAttribute("cardForm") CardForm form,
                        BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) return formView(customerCode, form, model);
        try {
            createCustomerCard.execute(new CreateCustomerCard.Input(customerCode, form.toData()));
            return "redirect:/admin/customers/" + customerCode + "/cards";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("formError", exception.getMessage());
            return formView(customerCode, form, model);
        }
    }

    @GetMapping("/admin/customers/{customerCode}/cards/{id}/edit")
    public String edit(@PathVariable String customerCode, @PathVariable Long id, Model model) {
        model.addAttribute("customerCode", customerCode);
        model.addAttribute("cardId", id);
        model.addAttribute("brands", findCardBrands.execute(null));
        model.addAttribute("cardForm", CardForm.from(findCustomerCardById.execute(new FindCustomerCardById.Input(customerCode, id))));
        return "admin/customers/cards/form";
    }

    @PostMapping("/admin/customers/{customerCode}/cards/{id}")
    public String update(@PathVariable String customerCode, @PathVariable Long id, @Valid @ModelAttribute("cardForm") CardForm form,
                         BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) return formView(customerCode, form, model, id);
        try {
            updateCustomerCard.execute(new UpdateCustomerCard.Input(customerCode, id, form.toData()));
            return "redirect:/admin/customers/" + customerCode + "/cards";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("formError", exception.getMessage());
            return formView(customerCode, form, model, id);
        }
    }

    @PostMapping("/admin/customers/{customerCode}/cards/{id}/preferred")
    public String preferred(@PathVariable String customerCode, @PathVariable Long id) {
        setPreferredCustomerCard.execute(new SetPreferredCustomerCard.Input(customerCode, id));
        return "redirect:/admin/customers/" + customerCode + "/cards";
    }

    @PostMapping("/admin/customers/{customerCode}/cards/{id}/delete")
    public String delete(@PathVariable String customerCode, @PathVariable Long id) {
        deleteCustomerCard.execute(new DeleteCustomerCard.Input(customerCode, id));
        return "redirect:/admin/customers/" + customerCode + "/cards";
    }

    private String formView(String customerCode, CardForm form, Model model) { return formView(customerCode, form, model, null); }
    private String formView(String customerCode, CardForm form, Model model, Long id) {
        model.addAttribute("customerCode", customerCode);
        model.addAttribute("cardId", id);
        model.addAttribute("brands", findCardBrands.execute(null));
        return "admin/customers/cards/form";
    }

    public record CardForm(String number, @NotBlank String holderName, @NotBlank String brand,
                           String securityCode, boolean preferred) {
        public CardForm() { this(null, null, null, null, false); }
        private CreateCustomerCard.CardData toData() { return new CreateCustomerCard.CardData(number, holderName, brand, securityCode, preferred); }
        private static CardForm from(CustomerCard card) {
            return new CardForm("", card.getPrintedName(), card.getBrand().getName(), "", card.isPreferred());
        }
    }
}
