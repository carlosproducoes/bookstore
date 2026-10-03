package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.ClientAddress;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientAddressRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateClientAddress implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<UpdateClientAddress.Input, ClientAddress> {
    private final ClientAddressRepository addressRepository;
    private final FindClientAddressById findClientAddressById;

    public UpdateClientAddress(ClientAddressRepository addressRepository, FindClientAddressById findClientAddressById) {
        this.addressRepository = addressRepository;
        this.findClientAddressById = findClientAddressById;
    }

    public record Input(String clientCode, Long id, CreateClientAddress.AddressData data) {}

    @Override
    @Transactional
    public ClientAddress execute(Input input) {
        ClientAddress address = findClientAddressById.execute(new FindClientAddressById.Input(input.clientCode(), input.id()));
        if (!address.getType().equals(input.data().type())
                && addressRepository.countByClient_CodeAndType(input.clientCode(), address.getType()) <= 1) {
            throw new IllegalArgumentException("O cliente deve manter ao menos um endereço de " + address.getType() + ".");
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
