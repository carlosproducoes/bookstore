package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.ClientAddress;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientAddressRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FindClientAddresses implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<String, List<ClientAddress>> {
    private final ClientAddressRepository addressRepository;
    private final FindClientByCode findClientByCode;

    public FindClientAddresses(ClientAddressRepository addressRepository, FindClientByCode findClientByCode) {
        this.addressRepository = addressRepository;
        this.findClientByCode = findClientByCode;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientAddress> execute(String clientCode) {
        findClientByCode.execute(clientCode);
        return addressRepository.findByClient_CodeOrderById(clientCode);
    }
}
