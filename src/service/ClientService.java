package service;

import exception.ClientNotFoundException;
import model.Client;
import util.IdGenerator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Manages the client lifecycle.
 * Clients are stored in-memory in a Map keyed by client ID.
 */
public class ClientService {

    private final Map<Long, Client> clients = new HashMap<>();

    public Client createClient(String firstName, String lastName, String email, String phone) {
        long id = IdGenerator.generateId();
        Client client = new Client(id, firstName, lastName, email, phone);
        clients.put(id, client);
        return client;
    }

    public Optional<Client> getClientById(long id) {
        return Optional.ofNullable(clients.get(id));
    }

    public void deleteClient(long id) {
        if (!clients.containsKey(id)) {
            throw new ClientNotFoundException("Client with id " + id + " not found");
        }
        clients.remove(id);
    }

    public List<Client> getAllClients() {
        return new ArrayList<>(clients.values());
    }
}
