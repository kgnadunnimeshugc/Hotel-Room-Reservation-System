package com.hotel.reservation.person;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import com.hotel.reservation.reservation.ReservationRepository;

@Service
public class CustomerService {

    private final CustomerRepository repository;
    private final ReservationRepository reservationRepository;

    public CustomerService(CustomerRepository repository, ReservationRepository reservationRepository) {
        this.repository = repository;
        this.reservationRepository = reservationRepository;
    }

    public List<Customer> getAll() {
        return repository.findAll();
    }

    public Customer getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + id));
    }

    public Customer register(Customer customer) {
        if (repository.existsByEmail(customer.getEmail())) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        return repository.save(customer);
    }

    public Customer save(Customer customer) {
        return repository.save(customer);
    }

    public Optional<Customer> authenticate(String email, String password) {
        Optional<Customer> customer = repository.findByEmail(email);
        if (customer.isPresent() && customer.get().login(email, password)) {
            return customer;
        }
        return Optional.empty();
    }

    public void delete(Long id) {
        Customer customer = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found."));

        // Only block deletion if there are ACTIVE reservations
        if (!reservationRepository.findActiveByCustomer(customer).isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot delete " + customer.getName() +
                            " — they have active reservations. Wait until completion or cancel them first."
            );
        }

        // Detach historical reservations (set customer to null OR delete them)
        // Option A: delete historical reservations too
        reservationRepository.deleteAll(reservationRepository.findByCustomer(customer));

        repository.deleteById(id);
    }


}