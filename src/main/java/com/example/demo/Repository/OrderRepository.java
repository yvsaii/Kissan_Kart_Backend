package com.example.demo.Repository;

import com.example.demo.Entity.Order;
import com.example.demo.Entity.Customer;
import com.example.demo.Entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomer(Customer customer);

    List<Order> findByStatus(OrderStatus status);

    List<Order> findByCustomerId(Long customerId);
}
