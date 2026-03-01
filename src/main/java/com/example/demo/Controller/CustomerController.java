package com.example.demo.Controller;

import com.example.demo.Entity.Order;
import com.example.demo.Services.AuthService;
import com.example.demo.Services.CustomerService;
import com.example.demo.Services.DTO.AuthResponse;
import com.example.demo.Services.DTO.CartItemDTO;
import com.example.demo.Services.DTO.CustomerDTO;
import com.example.demo.Services.DTO.ProductDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer")
@CrossOrigin(origins = "*")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private AuthService authService;

    // Customer Registration
    @PostMapping("/register")
    public ResponseEntity<?> registerCustomer(@RequestBody CustomerDTO customerDTO) {
        try {
            AuthResponse response = authService.registerCustomer(customerDTO);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Customer Login
    @PostMapping("/login")
    public ResponseEntity<?> loginCustomer(@RequestBody Map<String, String> credentials) {
        try {
            String email = credentials.get("email");
            String password = credentials.get("password");
            AuthResponse response = authService.loginCustomer(email, password);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", e.getMessage()));
        }
    }

    // Get Customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomerById(@PathVariable Long id) {
        try {
            CustomerDTO customer = customerService.getCustomerById(id);
            return ResponseEntity.ok(customer);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Get Current Customer Profile
    @GetMapping("/profile")
    public ResponseEntity<?> getCurrentCustomer(Authentication authentication) {
        try {
            String email = authentication.getName();
            CustomerDTO customer = customerService.getCustomerByEmail(email);
            return ResponseEntity.ok(customer);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Change Password
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> passwordData) {
        try {
            Long customerId = Long.parseLong(passwordData.get("customerId"));
            String oldPassword = passwordData.get("oldPassword");
            String newPassword = passwordData.get("newPassword");
            authService.changeCustomerPassword(customerId, oldPassword, newPassword);
            return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Get All Customers
    @GetMapping("/all")
    public ResponseEntity<List<CustomerDTO>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    // Get All Products
    @GetMapping("/products")
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        return ResponseEntity.ok(customerService.getAllProducts());
    }

    // Get Products by Category
    @GetMapping("/products/category/{category}")
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(customerService.getProductsByCategory(category));
    }

    // Search Products
    @GetMapping("/products/search")
    public ResponseEntity<List<ProductDTO>> searchProducts(@RequestParam String keyword) {
        return ResponseEntity.ok(customerService.searchProducts(keyword));
    }

    // Add to Cart
    @PostMapping("/cart")
    public ResponseEntity<?> addToCart(Authentication authentication, @RequestBody Map<String, Object> cartData) {
        try {
            Long customerId = getCustomerIdFromAuth(authentication);
            Long productId = Long.parseLong(cartData.get("productId").toString());
            Integer quantity = Integer.parseInt(cartData.get("quantity").toString());
            CartItemDTO cartItem = customerService.addToCart(customerId, productId, quantity);
            return ResponseEntity.ok(cartItem);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Remove from Cart
    @DeleteMapping("/cart/{cartItemId}")
    public ResponseEntity<?> removeFromCart(Authentication authentication, @PathVariable Long cartItemId) {
        try {
            Long customerId = getCustomerIdFromAuth(authentication);
            customerService.removeFromCart(customerId, cartItemId);
            return ResponseEntity.ok(Map.of("message", "Item removed from cart"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Update Cart Item Quantity
    @PutMapping("/cart/{cartItemId}")
    public ResponseEntity<?> updateCartItemQuantity(Authentication authentication, @PathVariable Long cartItemId,
            @RequestBody Map<String, Integer> quantityData) {
        try {
            Long customerId = getCustomerIdFromAuth(authentication);
            Integer quantity = quantityData.get("quantity");
            CartItemDTO cartItem = customerService.updateCartItemQuantity(customerId, cartItemId, quantity);
            return ResponseEntity.ok(cartItem);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Get Cart Items
    @GetMapping("/cart")
    public ResponseEntity<?> getCartItems(Authentication authentication) {
        try {
            Long customerId = getCustomerIdFromAuth(authentication);
            List<CartItemDTO> cartItems = customerService.getCartItems(customerId);
            return ResponseEntity.ok(cartItems);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Checkout
    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(Authentication authentication, @RequestBody Map<String, String> shippingData) {
        try {
            Long customerId = getCustomerIdFromAuth(authentication);
            String shippingAddress = shippingData.get("shippingAddress");
            String city = shippingData.get("city");
            String state = shippingData.get("state");
            String pincode = shippingData.get("pincode");
            Order order = customerService.checkout(customerId, shippingAddress, city, state, pincode);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Get Customer Orders
    @GetMapping("/orders")
    public ResponseEntity<?> getCustomerOrders(Authentication authentication) {
        try {
            Long customerId = getCustomerIdFromAuth(authentication);
            List<Order> orders = customerService.getCustomerOrders(customerId);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Helper method to get customer ID from authentication
    private Long getCustomerIdFromAuth(Authentication authentication) {
        String email = authentication.getName();
        return customerService.getCustomerByEmail(email).getId();
    }
}
