package model;

import java.util.Objects;
import java.util.Optional;

public class Guest {

    private final String id;
    private final String name;
    private final Email email;
    private final String phone;
    private final MembershipLevel membership;

    public Guest(String id, String name, Email email, String phone, MembershipLevel membership) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Guest name is required.");
        }
        this.id = Objects.requireNonNull(id, "id");
        this.name = name.trim();
        this.email = Objects.requireNonNull(email, "email");
        this.phone = (phone == null || phone.isBlank()) ? null : phone.trim();
        this.membership = Objects.requireNonNull(membership, "membership");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Email getEmail() {
        return email;
    }

    public Optional<String> getPhone() {
        return Optional.ofNullable(phone);
    }

    public MembershipLevel getMembership() {
        return membership;
    }

    @Override
    public String toString() {
        return name + " <" + email + "> " + membership;
    }
}
