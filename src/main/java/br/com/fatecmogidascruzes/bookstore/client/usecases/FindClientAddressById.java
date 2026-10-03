package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.ClientAddress;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientAddressRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindClientAddressById implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<FindClientAddressById.Input, ClientAddress> {
    private final ClientAddressRepository addressRepository;

    public FindClientAddressById(ClientAddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    public record Input(String clientCode, Long id) {}

    @Override
    @Transactional(readOnly = true)
    public ClientAddress execute(Input input) {
        return addressRepository.findByIdAndClient_Code(input.id(), input.clientCode())
                .orElseThrow(() -> new IllegalArgumentException("Endereço não encontrado."));
    }
}
