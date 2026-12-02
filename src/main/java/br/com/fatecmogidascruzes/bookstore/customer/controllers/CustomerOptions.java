package br.com.fatecmogidascruzes.bookstore.customer.controllers;

import br.com.fatecmogidascruzes.bookstore.customer.entities.AddressType;
import br.com.fatecmogidascruzes.bookstore.customer.entities.Gender;
import br.com.fatecmogidascruzes.bookstore.customer.entities.PhoneType;
import br.com.fatecmogidascruzes.bookstore.customer.entities.ResidenceType;
import br.com.fatecmogidascruzes.bookstore.customer.entities.StreetType;
import org.springframework.stereotype.Component;

/**
 * Opções dos selects de cliente para os templates (T(...) é bloqueado no Thymeleaf).
 * Uso: th:each="o : ${@customerOptions.genders()}" th:value="${o}" th:text="${o.label}".
 * O valor enviado é o código em inglês (gravado no banco); o texto é o rótulo em português.
 */
@Component("customerOptions")
public class CustomerOptions {
    public Gender[] genders() { return Gender.values(); }
    public PhoneType[] phoneTypes() { return PhoneType.values(); }
    public AddressType[] addressTypes() { return AddressType.values(); }
    public ResidenceType[] residenceTypes() { return ResidenceType.values(); }
    public StreetType[] streetTypes() { return StreetType.values(); }
}
