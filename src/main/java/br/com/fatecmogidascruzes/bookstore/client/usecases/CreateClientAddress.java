package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.Client;
import br.com.fatecmogidascruzes.bookstore.client.entities.ClientAddress;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientAddressRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;

@Service
public class CreateClientAddress implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<CreateClientAddress.Input, ClientAddress> {
    private final ClientAddressRepository addressRepository;
    private final FindClientByCode findClientByCode;

    public CreateClientAddress(ClientAddressRepository addressRepository, FindClientByCode findClientByCode) {
        this.addressRepository = addressRepository;
        this.findClientByCode = findClientByCode;
    }

    public record Input(String clientCode, AddressData data) {}
    public record AddressData(String label, String type, String residenceType, String streetType,
                              String street, String number, String neighborhood, String cep,
                              String city, String state, String notes) {}

    @Override
    @Transactional
    public ClientAddress execute(Input input) {
        Client client = findClientByCode.execute(input.clientCode());
        validate(input.data());
        ClientAddress address = new ClientAddress();
        apply(address, input.data());
        address.setClient(client);
        return addressRepository.save(address);
    }

    private void validate(AddressData data) {
        if (data == null || blank(data.label()) || blank(data.type()) || blank(data.residenceType())
                || blank(data.streetType()) || blank(data.street()) || blank(data.number())
                || blank(data.neighborhood()) || blank(data.cep()) || blank(data.city()) || blank(data.state())) {
            throw new IllegalArgumentException("Preencha todos os campos obrigatórios do endereço.");
        }
    }

    private void apply(ClientAddress address, AddressData data) {
        address.setLabel(data.label().trim());
        address.setType(data.type());
        address.setResidenceType(data.residenceType());
        address.setStreetType(data.streetType());
        address.setStreet(data.street().trim());
        address.setNumber(data.number().trim());
        address.setNeighborhood(data.neighborhood().trim());
        address.setCep(data.cep().trim());
        address.setCity(data.city().trim());
        address.setState(data.state().toUpperCase());
        address.setCountry("Brasil");
        address.setNotes(data.notes() == null ? null : data.notes().trim());
    }

    private boolean blank(String value) { return value == null || value.isBlank(); }
}
