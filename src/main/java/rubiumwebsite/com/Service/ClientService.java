package rubiumwebsite.com.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import rubiumwebsite.com.Entity.Client;
import rubiumwebsite.com.Repo.ClientRepository;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository contactRepository;
    private final EmailService emailService;

    public Client saveContact(Client client) {
        if (client.getCompany() == null || client.getCompany().isBlank()) {
            client.setCompany("N/A");
        }
        if (client.getService() == null || client.getService().isBlank()) {
            client.setService("N/A");
        }
        if (client.getIndustry() == null || client.getIndustry().isBlank()) {
            client.setIndustry("General");
        }
        if (client.getCreatedAt() == null) {
            client.setCreatedAt(Instant.now());
        }

        Client savedClient = contactRepository.save(client);
        emailService.sendMailToClient(savedClient);
        return savedClient;
    }
}
