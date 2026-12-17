package com.example.store.repository;

import com.example.store.entity.Customer;
import com.example.store.entity.Order;

import jakarta.persistence.EntityManager;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(
        properties = {
            "spring.liquibase.enabled=false",
            "spring.jpa.hibernate.ddl-auto=create-drop",
            "spring.jpa.properties.hibernate.generate_statistics=true"
        })
class CustomerRepositoryTests {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private EntityManager entityManager;

    private Statistics statistics() {
        return entityManager
                .getEntityManagerFactory()
                .unwrap(SessionFactory.class)
                .getStatistics();
    }

    @Test
    void findAll_fetchesOrdersWithoutNPlusOne() {
        Customer c = new Customer();
        c.setName("John Doe");
        Order o1 = new Order();
        o1.setDescription("A");
        o1.setCustomer(c);
        Order o2 = new Order();
        o2.setDescription("B");
        o2.setCustomer(c);
        c.setOrders(List.of(o1, o2));
        customerRepository.save(c);
        entityManager.flush();
        entityManager.clear();

        statistics().clear();
        List<Customer> result = customerRepository.findAll();

        // @EntityGraph(attributePaths = "orders") -> orders loaded in the same query
        // (2 customers would be 1 + 2 queries without the graph)
        assertThat(statistics().getPrepareStatementCount()).isEqualTo(1);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOrders()).hasSize(2);
    }

    @Test
    void searchByNameWordSubstring_matchesWithinWordOnly() {
        Customer john = new Customer();
        john.setName("John Doe");
        Customer jane = new Customer();
        jane.setName("Jane Smith");
        customerRepository.saveAll(List.of(john, jane));
        entityManager.flush();

        assertThat(customerRepository.searchByNameWordSubstring("oh"))
                .extracting(Customer::getName)
                .containsExactly("John Doe");
        assertThat(customerRepository.searchByNameWordSubstring("DO"))
                .extracting(Customer::getName)
                .containsExactly("John Doe");
        assertThat(customerRepository.searchByNameWordSubstring("hn d")).isEmpty();
    }

    @Test
    void findAll_returnsEachCustomerOnceEvenWithMultipleOrders() {
        Customer c = new Customer();
        c.setName("John Doe");
        Order o1 = new Order();
        o1.setDescription("A");
        o1.setCustomer(c);
        Order o2 = new Order();
        o2.setDescription("B");
        o2.setCustomer(c);
        c.setOrders(List.of(o1, o2));
        customerRepository.save(c);
        entityManager.flush();
        entityManager.clear();

        List<Customer> result = customerRepository.findAll();

        assertThat(result).hasSize(1); // not 2 (duplicate from the join)
    }
}
