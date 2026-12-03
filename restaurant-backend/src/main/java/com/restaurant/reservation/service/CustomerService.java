package com.restaurant.reservation.service;

import com.restaurant.reservation.entity.Customer;
import com.restaurant.reservation.entity.ReservationStatus;
import com.restaurant.reservation.exception.BusinessRuleException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.CustomerRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;

    public CustomerService(CustomerRepository customerRepository, ReservationRepository reservationRepository) {
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional(readOnly = true)
    public List<Customer> findAll(String search) {
        if (search != null && !search.isBlank()) {
            String term = search.trim();
            return customerRepository.findByCustomerNameContainingIgnoreCaseOrPhoneContaining(term, term);
        }
        return customerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    public Customer create(Customer customer) {
        customer.setCustomerId(null);
        customer.setCustomerName(customer.getCustomerName().trim());
        if (customerRepository.existsByPhone(customer.getPhone())) {
            throw new BusinessRuleException("A customer with phone " + customer.getPhone() + " already exists",
                    HttpStatus.CONFLICT);
        }
        return customerRepository.save(customer);
    }

    public Customer update(Long id, Customer input) {
        Customer existing = findById(id);
        if (customerRepository.existsByPhoneAndCustomerIdNot(input.getPhone(), id)) {
            throw new BusinessRuleException("A customer with phone " + input.getPhone() + " already exists",
                    HttpStatus.CONFLICT);
        }
        existing.setCustomerName(input.getCustomerName().trim());
        existing.setPhone(input.getPhone());
        existing.setEmail(input.getEmail());
        existing.setNotes(input.getNotes());
        return customerRepository.save(existing);
    }

    /**
     * Delete rules:
     *  1. Customer with upcoming (BOOKED / CHECKED_IN, today or later) reservations -> rejected, cancel them first.
     *  2. Customer with any reservation history -> rejected, history must be preserved.
     *  3. Customer with no reservations -> deleted.
     */
    public void delete(Long id) {
        Customer customer = findById(id);
        boolean upcoming = reservationRepository
                .existsByCustomerCustomerIdAndStatusInAndReservationDateGreaterThanEqual(
                        id, List.of(ReservationStatus.BOOKED, ReservationStatus.CHECKED_IN), LocalDate.now());
        if (upcoming) {
            throw new BusinessRuleException(
                    "Customer has upcoming reservations and cannot be deleted. Cancel them first.",
                    HttpStatus.CONFLICT);
        }
        if (reservationRepository.existsByCustomerCustomerId(id)) {
            throw new BusinessRuleException(
                    "Customer has reservation history and cannot be deleted.",
                    HttpStatus.CONFLICT);
        }
        customerRepository.delete(customer);
    }
}
