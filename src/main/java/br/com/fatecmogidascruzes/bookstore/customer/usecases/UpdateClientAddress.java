package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerAddress;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerAddressRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateCustomerAddress implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<UpdateCustomerAddress.Input, CustomerAddress> {
    private final CustomerAddressRepository addressRepository;
    private final FindCustomerAddressById findCustomerAddressById;

    public UpdateCustomerAddress(CustomerAddressRepository addressRepository, FindCustomerAddressById findCustomerAddressById) {
        this.addressRepository = addressRepository;
        this.findCustomerAddressById = findCustomerAddressById;
    }

    public record Input(String customerCode, Long id, CreateCustomerAddress.AddressData data) {}

    @Override
    @Transactional
    public CustomerAddress execute(Input input) {
        CustomerAddress address = findCustomerAddressById.execute(new FindCustomerAddressById.Input(input.customerCode(), input.id()));
        if (!address.getType().equals(input.data().type())
                && addressRepository.countByCustomer_CodeAndType(input.customerCode(), address.getType()) <= 1) {
            throw new IllegalArgumentException("O customere deve manter ao menos um endereço de " + address.getType() + ".");
        }
        
        address.setLabel(input.data().label().trim());
        address.setType(input.data().type());
        address.setResidenceType(input.data().residenceType());
        address.setStreetType(input.data().streetType());
        address.setStreet(input.data().street().trim());
        address.setNumber(input.data().number().trim());
        address.setNeighborhood(input.data().neighborhood().trim());
        address.setCep(input.data().cep().trim());
        address.setCity(input.data().city().trim());
        address.setState(input.data().state().toUpperCase());
        address.setNotes(input.data().notes() == null ? null : input.data().notes().trim());
        
        return addressRepository.save(address);
    }
}
