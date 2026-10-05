package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerAddress;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerAddressRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FindCustomerAddresses implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<String, List<CustomerAddress>> {
    private final CustomerAddressRepository addressRepository;
    private final FindCustomerByCode findCustomerByCode;

    public FindCustomerAddresses(CustomerAddressRepository addressRepository, FindCustomerByCode findCustomerByCode) {
        this.addressRepository = addressRepository;
        this.findCustomerByCode = findCustomerByCode;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerAddress> execute(String customerCode) {
        findCustomerByCode.execute(customerCode);
        return addressRepository.findByCustomer_CodeOrderById(customerCode);
    }
}
