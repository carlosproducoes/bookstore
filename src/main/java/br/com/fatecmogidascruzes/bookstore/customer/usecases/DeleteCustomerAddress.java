package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerAddress;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerAddressRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteCustomerAddress implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<DeleteCustomerAddress.Input, Void> {
    private final CustomerAddressRepository addressRepository;
    private final FindCustomerAddressById findCustomerAddressById;

    public DeleteCustomerAddress(CustomerAddressRepository addressRepository, FindCustomerAddressById findCustomerAddressById) {
        this.addressRepository = addressRepository;
        this.findCustomerAddressById = findCustomerAddressById;
    }

    public record Input(String customerCode, Long id) {}

    @Override
    @Transactional
    public Void execute(Input input) {
        CustomerAddress address = findCustomerAddressById.execute(new FindCustomerAddressById.Input(input.customerCode(), input.id()));
        long sameType = addressRepository.countByCustomer_CodeAndType(input.customerCode(), address.getType());
        if (sameType <= 1) {
            throw new IllegalArgumentException("O cliente deve manter ao menos um endereço "
                    + address.getType().getLabel().toLowerCase() + ".");
        }
        addressRepository.delete(address);
        return null;
    }
}
