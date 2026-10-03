package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InactivateCustomer implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<String, Void> {
    private final CustomerRepository customerRepository;
    private final FindCustomerByCode findCustomerByCode;

    public InactivateCustomer(CustomerRepository customerRepository, FindCustomerByCode findCustomerByCode) {
        this.customerRepository = customerRepository;
        this.findCustomerByCode = findCustomerByCode;
    }

    @Override
    @Transactional
    public Void execute(String code) {
        Customer customer = findCustomerByCode.execute(code);
        customer.setStatus("INATIVO");
        customerRepository.save(customer);
        return null;
    }
}
