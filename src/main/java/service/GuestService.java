package service;

import java.util.List;

import model.Email;
import model.Guest;
import model.MembershipLevel;
import repository.Repository;

public class GuestService {

    private final Repository<Guest, String> guestRepository;
    private int nextId = 1;

    public GuestService(Repository<Guest, String> guestRepository) {
        this.guestRepository = guestRepository;
    }

    public Guest register(String name, String email, String phone, MembershipLevel membership) {
        Email validEmail = Email.of(email);
        Guest guest = new Guest("G" + nextId, name, validEmail, phone, membership);
        nextId++;
        guestRepository.save(guest);
        return guest;
    }

    public List<Guest> getAllGuests() {
        return guestRepository.findAll();
    }
}
