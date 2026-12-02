package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.core.exceptions.NotFoundException;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerAddress;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerAddressRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindCustomerAddressById implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<FindCustomerAddressById.Input, CustomerAddress> {
    private final CustomerAddressRepository addressRepository;

    public FindCustomerAddressById(CustomerAddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    public record Input(String customerCode, Long id) {}

    @Override
    @Transactional(readOnly = true)
    public CustomerAddress execute(Input input) {
        return addressRepository.findByIdAndCustomer_Code(input.id(), input.customerCode())
                .orElseThrow(() -> new NotFoundException("Endereço não encontrado."));
    }
}
