package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.entities.AddressType;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerAddress;
import br.com.fatecmogidascruzes.bookstore.customer.entities.ResidenceType;
import br.com.fatecmogidascruzes.bookstore.customer.entities.StreetType;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerAddressRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;

@Service
public class CreateCustomerAddress implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<CreateCustomerAddress.Input, CustomerAddress> {
    private final CustomerAddressRepository addressRepository;
    private final FindCustomerByCode findCustomerByCode;

    public CreateCustomerAddress(CustomerAddressRepository addressRepository, FindCustomerByCode findCustomerByCode) {
        this.addressRepository = addressRepository;
        this.findCustomerByCode = findCustomerByCode;
    }

    public record Input(String customerCode, AddressData data) {}

    /** Dados de um endereço (RN0023). Nomes iguais às colunas de customer_addresses. */
    public record AddressData(String alias, AddressType type, ResidenceType residenceType, StreetType streetType,
                              String street, String number, String neighborhood, String zipCode,
                              String city, String state, String observations) {

        /** Mesmo endereço com outra finalidade (ex.: residencial reaproveitado como entrega). */
        public AddressData withType(AddressType newType) {
            return new AddressData(alias, newType, residenceType, streetType, street, number, neighborhood,
                    zipCode, city, state, observations);
        }

        public void validate() {
            if (blank(alias) || type == null || residenceType == null || streetType == null || blank(street)
                    || blank(number) || blank(neighborhood) || blank(zipCode) || blank(city) || blank(state)) {
                throw new IllegalArgumentException("Preencha todos os campos obrigatórios do endereço.");
            }
        }

        public void applyTo(CustomerAddress address) {
            address.setAlias(alias.trim());
            address.setType(type);
            address.setResidenceType(residenceType);
            address.setStreetType(streetType);
            address.setStreet(street.trim());
            address.setNumber(number.trim());
            address.setNeighborhood(neighborhood.trim());
            address.setZipCode(zipCode.replaceAll("\\D", "")); // só dígitos, como no banco
            address.setCity(city.trim());
            address.setState(state.trim().toUpperCase());
            address.setCountry("Brasil");
            address.setObservations(blank(observations) ? null : observations.trim());
        }

        private static boolean blank(String value) { return value == null || value.isBlank(); }
    }

    @Override
    @Transactional
    public CustomerAddress execute(Input input) {
        Customer customer = findCustomerByCode.execute(input.customerCode());
        if (input.data() == null) throw new IllegalArgumentException("Preencha todos os campos obrigatórios do endereço.");
        input.data().validate();
        CustomerAddress address = new CustomerAddress();
        input.data().applyTo(address);
        address.setCustomer(customer);
        return addressRepository.save(address);
    }
}
