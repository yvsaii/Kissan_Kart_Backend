package com.example.demo.Services;

import com.example.demo.Entity.*;
import com.example.demo.Repository.*;
import com.example.demo.Services.DTO.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    // Customer Registration
    @Transactional
    public CustomerDTO registerCustomer(CustomerDTO customerDTO) {
        if (customerRepository.existsByEmail(customerDTO.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        Customer customer = new Customer();
        customer.setName(customerDTO.getName());
        customer.setEmail(customerDTO.getEmail());
        customer.setPassword(customerDTO.getPassword());
        customer.setPhone(customerDTO.getPhone());
        customer.setAddress(customerDTO.getAddress());
        customer.setCity(customerDTO.getCity());
        customer.setState(customerDTO.getState());
        customer.setPincode(customerDTO.getPincode());

        Customer savedCustomer = customerRepository.save(customer);

        // Create cart for the customer
        Cart cart = new Cart(savedCustomer);
        cartRepository.save(cart);

        return mapToCustomerDTO(savedCustomer);
    }

    // Customer Login
    public CustomerDTO loginCustomer(String email, String password) {
        Optional<Customer> customer = customerRepository.findByEmail(email);
        if (customer.isEmpty()) {
            throw new RuntimeException("Invalid email or password");
        }
        if (!customer.get().getPassword().equals(password)) {
            throw new RuntimeException("Invalid email or password");
        }
        return mapToCustomerDTO(customer.get());
    }

    // Get Customer by ID
    public CustomerDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return mapToCustomerDTO(customer);
    }

    // Get Customer by Email
    public CustomerDTO getCustomerByEmail(String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return mapToCustomerDTO(customer);
    }

    // Change Password
    @Transactional
    public void changePassword(Long customerId, String oldPassword, String newPassword) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        if (!customer.getPassword().equals(oldPassword)) {
            throw new RuntimeException("Old password is incorrect");
        }

        customer.setPassword(newPassword);
        customerRepository.save(customer);
    }

    // Get All Available Products
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAvailableProducts().stream()
                .map(this::mapToProductDTO)
                .collect(Collectors.toList());
    }

    // Get Products by Category
    public List<ProductDTO> getProductsByCategory(String category) {
        return productRepository.findByCategory(category).stream()
                .map(this::mapToProductDTO)
                .collect(Collectors.toList());
    }

    // Search Products
    public List<ProductDTO> searchProducts(String keyword) {
        return productRepository.searchByName(keyword).stream()
                .map(this::mapToProductDTO)
                .collect(Collectors.toList());
    }

    // Get All Customers
    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::mapToCustomerDTO)
                .collect(Collectors.toList());
    }

    // Add to Cart
    @Transactional
    public CartItemDTO addToCart(Long customerId, Long productId, Integer quantity) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock");
        }

        Cart cart = cartRepository.findByCustomer(customer)
                .orElseGet(() -> {
                    Cart newCart = new Cart(customer);
                    return cartRepository.save(newCart);
                });

        // Check if product already in cart
        Optional<CartItem> existingItem = cart.getCartItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
            return mapToCartItemDTO(item);
        } else {
            CartItem cartItem = new CartItem(cart, product, quantity);
            cart.getCartItems().add(cartItem);
            cartRepository.save(cart);
            return mapToCartItemDTO(cartItem);
        }
    }

    // Remove from Cart
    @Transactional
    public void removeFromCart(Long customerId, Long cartItemId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Cart cart = cartRepository.findByCustomer(customer)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        CartItem itemToRemove = cart.getCartItems().stream()
                .filter(item -> item.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        cart.getCartItems().remove(itemToRemove);
        cartRepository.save(cart);
    }

    // Get Cart Items
    public List<CartItemDTO> getCartItems(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Cart cart = cartRepository.findByCustomer(customer)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        return cart.getCartItems().stream()
                .map(this::mapToCartItemDTO)
                .collect(Collectors.toList());
    }

    // Update Cart Item Quantity
    @Transactional
    public CartItemDTO updateCartItemQuantity(Long customerId, Long cartItemId, Integer quantity) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Cart cart = cartRepository.findByCustomer(customer)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        CartItem itemToUpdate = cart.getCartItems().stream()
                .filter(item -> item.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (quantity <= 0) {
            cart.getCartItems().remove(itemToUpdate);
            cartRepository.save(cart);
            return null;
        }

        itemToUpdate.setQuantity(quantity);
        return mapToCartItemDTO(itemToUpdate);
    }

    // Checkout - Create Order
    @Transactional
    public Order checkout(Long customerId, String shippingAddress, String city, String state, String pincode) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Cart cart = cartRepository.findByCustomer(customer)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        if (cart.getCartItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        // Calculate total
        BigDecimal totalAmount = cart.getCartItems().stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Create order
        Order order = new Order(customer, totalAmount);
        order.setShippingAddress(shippingAddress);
        order.setCity(city);
        order.setState(state);
        order.setPincode(pincode);
        Order savedOrder = orderRepository.save(order);

        // Create order items and update product quantity
        for (CartItem cartItem : cart.getCartItems()) {
            Product product = cartItem.getProduct();

            // Reduce product quantity
            product.setQuantity(product.getQuantity() - cartItem.getQuantity());
            productRepository.save(product);

            // Create order item
            OrderItem orderItem = new OrderItem(
                    savedOrder,
                    product,
                    cartItem.getQuantity(),
                    product.getPrice());
            orderItemRepository.save(orderItem);
        }

        // Clear cart
        cart.getCartItems().clear();
        cartRepository.save(cart);

        return savedOrder;
    }

    // Get Customer Orders
    public List<Order> getCustomerOrders(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        return orderRepository.findByCustomer(customer);
    }

    // Helper methods
    private CustomerDTO mapToCustomerDTO(Customer customer) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        dto.setAddress(customer.getAddress());
        dto.setCity(customer.getCity());
        dto.setState(customer.getState());
        dto.setPincode(customer.getPincode());
        return dto;
    }

    private ProductDTO mapToProductDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setQuantity(product.getQuantity());
        dto.setCategory(product.getCategory());
        dto.setImageUrl(product.getImageUrl());
        dto.setFarmerId(product.getFarmer().getId());
        dto.setFarmerName(product.getFarmer().getName());
        return dto;
    }

    private CartItemDTO mapToCartItemDTO(CartItem cartItem) {
        CartItemDTO dto = new CartItemDTO();
        dto.setId(cartItem.getId());
        dto.setProductId(cartItem.getProduct().getId());
        dto.setProductName(cartItem.getProduct().getName());
        dto.setPrice(cartItem.getProduct().getPrice());
        dto.setQuantity(cartItem.getQuantity());
        dto.setSubtotal(cartItem.getSubtotal());
        return dto;
    }
}
