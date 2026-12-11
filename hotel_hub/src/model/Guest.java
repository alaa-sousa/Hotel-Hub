package model;

import java.util.Objects;
import java.util.Optional;

public class Guest {
	private int id;
	private final String name;
	private final Email email;
	private final String phone;
	private final MembershipLevel membership;
	
	public Guest(int id, String name, Email email, String phone, MembershipLevel membership) {
		if(name == null || name.isBlank()) {
			throw new IllegalArgumentException("Guest name is required");
		}
		this.name = name.trim();
		this.email = Objects.requireNonNull(email, "email");
		this.phone = (phone == null || phone.isBlank()) ? null : phone.trim();
		this.membership = Objects.requireNonNull(membership, "membership");
	}
	
	public void assignId(int id) {
		if (this.id != 0) {
			throw new IllegalStateException("Guest id already assigned");
		}
		this.id = id;
	}
	
	public int getId() {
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
	
	public boolean hasPhone() {
		return phone != null;
	}
	
	public MembershipLevel getMembership() {
		return membership;
	}
}
