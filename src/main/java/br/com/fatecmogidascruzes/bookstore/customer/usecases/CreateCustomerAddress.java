package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerAddress;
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
    public record AddressData(String label, String type, String residenceType, String streetType,
                              String street, String number, String neighborhood, String cep,
                              String city, String state, String notes) {}

    @Override
    @Transactional
    public CustomerAddress execute(Input input) {
        Customer customer = findCustomerByCode.execute(input.customerCode());
        validate(input.data());
        CustomerAddress address = new CustomerAddress();
        apply(address, input.data());
        address.setCustomer(customer);
        return addressRepository.save(address);
    }

    private void validate(AddressData data) {
        if (data == null || blank(data.label()) || blank(data.type()) || blank(data.residenceType())
                || blank(data.streetType()) || blank(data.street()) || blank(data.number())
                || blank(data.neighborhood()) || blank(data.cep()) || blank(data.city()) || blank(data.state())) {
            throw new IllegalArgumentException("Preencha todos os campos obrigatórios do endereço.");
        }
    }

    private void apply(CustomerAddress address, AddressData data) {
        address.setLabel(data.label().trim());
        address.setType(data.type());
        address.setResidenceType(data.residenceType());
        address.setStreetType(data.streetType());
        address.setStreet(data.street().trim());
        address.setNumber(data.number().trim());
        address.setNeighborhood(data.neighborhood().trim());
        address.setCep(data.cep().trim());
        address.setCity(data.city().trim());
        address.setState(data.state().toUpperCase());
        address.setCountry("Brasil");
        address.setNotes(data.notes() == null ? null : data.notes().trim());
    }

    private boolean blank(String value) { return value == null || value.isBlank(); }
}
