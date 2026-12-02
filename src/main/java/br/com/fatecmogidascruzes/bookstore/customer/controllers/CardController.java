package br.com.fatecmogidascruzes.bookstore.customer.controllers;

import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerCard;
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
        model.addAttribute("cardForm", new CardForm());
        return formView(customerCode, model, null);
    }

    @PostMapping("/admin/customers/{customerCode}/cards")
    public String store(@PathVariable String customerCode, @Valid @ModelAttribute("cardForm") CardForm form,
                        BindingResult bindingResult, Model model, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) return formView(customerCode, model, null);
        try {
            createCustomerCard.execute(new CreateCustomerCard.Input(customerCode, form.toData()));
            redirect.addFlashAttribute("success", "Cartão cadastrado.");
            return "redirect:/admin/customers/" + customerCode + "/cards";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            return formView(customerCode, model, null);
        }
    }

    @GetMapping("/admin/customers/{customerCode}/cards/{id}/edit")
    public String edit(@PathVariable String customerCode, @PathVariable Long id, Model model) {
        model.addAttribute("cardForm", CardForm.from(findCustomerCardById.execute(new FindCustomerCardById.Input(customerCode, id))));
        return formView(customerCode, model, id);
    }

    @PostMapping("/admin/customers/{customerCode}/cards/{id}")
    public String update(@PathVariable String customerCode, @PathVariable Long id, @Valid @ModelAttribute("cardForm") CardForm form,
                         BindingResult bindingResult, Model model, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) return formView(customerCode, model, id);
        try {
            updateCustomerCard.execute(new UpdateCustomerCard.Input(customerCode, id, form.toData()));
            redirect.addFlashAttribute("success", "Cartão atualizado.");
            return "redirect:/admin/customers/" + customerCode + "/cards";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            return formView(customerCode, model, id);
        }
    }

    @PostMapping("/admin/customers/{customerCode}/cards/{id}/preferred")
    public String preferred(@PathVariable String customerCode, @PathVariable Long id, RedirectAttributes redirect) {
        setPreferredCustomerCard.execute(new SetPreferredCustomerCard.Input(customerCode, id));
        redirect.addFlashAttribute("success", "Cartão preferencial atualizado.");
        return "redirect:/admin/customers/" + customerCode + "/cards";
    }

    @PostMapping("/admin/customers/{customerCode}/cards/{id}/delete")
    public String delete(@PathVariable String customerCode, @PathVariable Long id, RedirectAttributes redirect) {
        CustomerCard newPreferred = deleteCustomerCard.execute(new DeleteCustomerCard.Input(customerCode, id));
        redirect.addFlashAttribute("success", newPreferred == null
                ? "Cartão excluído."
                : "Cartão excluído. " + newPreferred.getBrand().getName() + " de " + newPreferred.getPrintedName()
                  + " passou a ser o cartão preferencial.");
        return "redirect:/admin/customers/" + customerCode + "/cards";
    }

    private String formView(String customerCode, Model model, Long id) {
        model.addAttribute("customerCode", customerCode);
        model.addAttribute("cardId", id);
        model.addAttribute("brands", findCardBrands.execute(null));
        return "admin/customers/cards/form";
    }

    /** Nomes das propriedades iguais aos de fragments/card-fields.html. */
    public record CardForm(String cardNumber,
                           @NotBlank(message = "Informe o nome impresso no cartão.") String printedName,
                           @NotNull(message = "Selecione a bandeira.") Long brandId,
                           String securityCode, boolean preferred) {
        public CardForm() { this(null, null, null, null, false); }
        private CreateCustomerCard.CardData toData() {
            return new CreateCustomerCard.CardData(cardNumber, printedName, brandId, securityCode, preferred);
        }
        private static CardForm from(CustomerCard card) {
            return new CardForm("", card.getPrintedName(), card.getBrand().getId(), "", Boolean.TRUE.equals(card.getIsPreferred()));
        }
    }
}
