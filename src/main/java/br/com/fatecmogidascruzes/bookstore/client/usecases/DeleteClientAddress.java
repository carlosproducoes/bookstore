package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.ClientAddress;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientAddressRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteClientAddress implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<DeleteClientAddress.Input, Void> {
    private final ClientAddressRepository addressRepository;
    private final FindClientAddressById findClientAddressById;

    public DeleteClientAddress(ClientAddressRepository addressRepository, FindClientAddressById findClientAddressById) {
        this.addressRepository = addressRepository;
        this.findClientAddressById = findClientAddressById;
    }

    public record Input(String clientCode, Long id) {}

    @Override
    @Transactional
    public Void execute(Input input) {
        ClientAddress address = findClientAddressById.execute(new FindClientAddressById.Input(input.clientCode(), input.id()));
        long sameType = addressRepository.countByClient_CodeAndType(input.clientCode(), address.getType());
        if (sameType <= 1) {
            throw new IllegalArgumentException("O cliente deve manter ao menos um endereço de " + address.getType() + ".");
        }
        addressRepository.delete(address);
        return null;
    }
}
