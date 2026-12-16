
package com.bank_project.custumer;

import com.bank_project.exception.CpfAlreadyExistsException;
import com.bank_project.exception.ResourceNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@PreAuthorize("hasRole('ADMIN')")
public class CustomerService {

    private static final Logger log =
            LoggerFactory.getLogger(CustomerService.class);

    private final CustumerRepository custumerRepository;

    public CustomerService(CustumerRepository custumerRepository) {
        this.custumerRepository = custumerRepository;
    }

    public List<Custumer> findAll() {

        log.debug("Fetching all customers");

        List<Custumer> customers = custumerRepository.findAll();

        log.info("Customers retrieved. count={}", customers.size());

        return customers;
    }

    public Optional<Custumer> findById(Long id) {

        log.debug("Searching customer. customerId={}", id);

        Optional<Custumer> customer = custumerRepository.findById(id);

        if (customer.isEmpty()) {
            log.warn("Customer not found. customerId={}", id);
        }

        return customer;
    }

    public Custumer save(Custumer custumer) {

        if (custumerRepository.existsByCpf(custumer.getCpf())) {

            log.warn("Customer creation rejected: CPF already exists");

            throw new CpfAlreadyExistsException();
        }

        Custumer savedCustomer = custumerRepository.save(custumer);

        log.info(
                "Customer created successfully. customerId={}",
                savedCustomer.getId()
        );

        return savedCustomer;
    }

    @Transactional
    public void delete(Long id) {

        if (!custumerRepository.existsById(id)) {

            log.warn("Customer deletion failed: customer not found. customerId={}", id);

            throw new ResourceNotFoundException(
                    "Customer not found with id: " + id
            );
        }

        custumerRepository.deleteById(id);

        log.info("Customer deleted successfully. customerId={}", id);
    }

    @Transactional
    public Custumer update(Long id, Custumer custumer) {

        if (!custumerRepository.existsById(id)) {

            log.warn("Customer update failed: customer not found. customerId={}", id);

            throw new ResourceNotFoundException("Customer not found");
        }

        if (custumerRepository.existsByCpfAndIdNot(custumer.getCpf(), id)) {

            log.warn("Customer update rejected: CPF already exists. customerId={}", id);

            throw new CpfAlreadyExistsException();
        }

        custumer.setId(id);

        Custumer updatedCustomer = custumerRepository.save(custumer);

        log.info("Customer updated successfully. customerId={}", id);

        return updatedCustomer;
    }
}
