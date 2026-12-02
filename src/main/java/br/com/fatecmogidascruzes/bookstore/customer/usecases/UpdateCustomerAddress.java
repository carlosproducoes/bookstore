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
        if (input.data() == null) throw new IllegalArgumentException("Preencha todos os campos obrigatórios do endereço.");
        input.data().validate();
        // RN0021/RN0022/RN0026: não pode deixar o cliente sem nenhum endereço do tipo atual.
        if (address.getType() != input.data().type()
                && addressRepository.countByCustomer_CodeAndType(input.customerCode(), address.getType()) <= 1) {
            throw new IllegalArgumentException("O cliente deve manter ao menos um endereço "
                    + address.getType().getLabel().toLowerCase() + ".");
        }
        input.data().applyTo(address);
        return addressRepository.save(address);
    }
}
