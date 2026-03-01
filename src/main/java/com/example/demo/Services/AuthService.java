package com.example.demo.Services;

import com.example.demo.Entity.Customer;
import com.example.demo.Entity.Farmer;
import com.example.demo.Repository.CustomerRepository;
import com.example.demo.Repository.FarmerRepository;
import com.example.demo.Security.JwtUtil;
import com.example.demo.Services.DTO.AuthResponse;
import com.example.demo.Services.DTO.CustomerDTO;
import com.example.demo.Services.DTO.FarmerDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private FarmerRepository farmerRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Hash password
    public String hashPassword(String plainPassword) {
        return passwordEncoder.encode(plainPassword);
    }

    // Verify password
    public boolean verifyPassword(String plainPassword, String hashedPassword) {
        return passwordEncoder.matches(plainPassword, hashedPassword);
    }

    // Farmer Registration
    @Transactional
    public AuthResponse registerFarmer(FarmerDTO farmerDTO) {
        if (farmerRepository.existsByEmail(farmerDTO.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        Farmer farmer = new Farmer();
        farmer.setName(farmerDTO.getName());
        farmer.setEmail(farmerDTO.getEmail());
        farmer.setPassword(hashPassword(farmerDTO.getPassword()));
        farmer.setPhone(farmerDTO.getPhone());
        farmer.setAddress(farmerDTO.getAddress());
        farmer.setCity(farmerDTO.getCity());
        farmer.setState(farmerDTO.getState());
        farmer.setPincode(farmerDTO.getPincode());
        farmer.setFarmDescription(farmerDTO.getFarmDescription());

        Farmer savedFarmer = farmerRepository.save(farmer);
        String token = jwtUtil.generateToken(savedFarmer.getEmail(), "FARMER", savedFarmer.getId());

        return new AuthResponse(token, "FARMER", savedFarmer.getId(), "Farmer registered successfully");
    }

    // Farmer Login
    public AuthResponse loginFarmer(String email, String password) {
        Optional<Farmer> farmer = farmerRepository.findByEmail(email);
        if (farmer.isEmpty()) {
            throw new RuntimeException("Invalid email or password");
        }
        if (!verifyPassword(password, farmer.get().getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }
        String token = jwtUtil.generateToken(email, "FARMER", farmer.get().getId());
        return new AuthResponse(token, "FARMER", farmer.get().getId(), "Login successful");
    }

    // Customer Registration
    @Transactional
    public AuthResponse registerCustomer(CustomerDTO customerDTO) {
        if (customerRepository.existsByEmail(customerDTO.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        Customer customer = new Customer();
        customer.setName(customerDTO.getName());
        customer.setEmail(customerDTO.getEmail());
        customer.setPassword(hashPassword(customerDTO.getPassword()));
        customer.setPhone(customerDTO.getPhone());
        customer.setAddress(customerDTO.getAddress());
        customer.setCity(customerDTO.getCity());
        customer.setState(customerDTO.getState());
        customer.setPincode(customerDTO.getPincode());

        Customer savedCustomer = customerRepository.save(customer);
        String token = jwtUtil.generateToken(savedCustomer.getEmail(), "CUSTOMER", savedCustomer.getId());

        return new AuthResponse(token, "CUSTOMER", savedCustomer.getId(), "Customer registered successfully");
    }

    // Customer Login
    public AuthResponse loginCustomer(String email, String password) {
        Optional<Customer> customer = customerRepository.findByEmail(email);
        if (customer.isEmpty()) {
            throw new RuntimeException("Invalid email or password");
        }
        if (!verifyPassword(password, customer.get().getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }
        String token = jwtUtil.generateToken(email, "CUSTOMER", customer.get().getId());
        return new AuthResponse(token, "CUSTOMER", customer.get().getId(), "Login successful");
    }

    // Change Farmer Password
    @Transactional
    public void changeFarmerPassword(Long farmerId, String oldPassword, String newPassword) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        if (!verifyPassword(oldPassword, farmer.getPassword())) {
            throw new RuntimeException("Old password is incorrect");
        }

        farmer.setPassword(hashPassword(newPassword));
        farmerRepository.save(farmer);
    }

    // Change Customer Password
    @Transactional
    public void changeCustomerPassword(Long customerId, String oldPassword, String newPassword) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        if (!verifyPassword(oldPassword, customer.getPassword())) {
            throw new RuntimeException("Old password is incorrect");
        }

        customer.setPassword(hashPassword(newPassword));
        customerRepository.save(customer);
    }
}
