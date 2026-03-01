package com.example.demo.Controller;

import com.example.demo.Services.AuthService;
import com.example.demo.Services.DTO.AuthResponse;
import com.example.demo.Services.DTO.FarmerDTO;
import com.example.demo.Services.DTO.ProductDTO;
import com.example.demo.Services.FarmerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/farmer")
@CrossOrigin(origins = "*")
public class FarmerController {

    @Autowired
    private FarmerService farmerService;

    @Autowired
    private AuthService authService;

    // Farmer Registration
    @PostMapping("/register")
    public ResponseEntity<?> registerFarmer(@RequestBody FarmerDTO farmerDTO) {
        try {
            AuthResponse response = authService.registerFarmer(farmerDTO);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Farmer Login
    @PostMapping("/login")
    public ResponseEntity<?> loginFarmer(@RequestBody Map<String, String> credentials) {
        try {
            String email = credentials.get("email");
            String password = credentials.get("password");
            AuthResponse response = authService.loginFarmer(email, password);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", e.getMessage()));
        }
    }

    // Get Farmer by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getFarmerById(@PathVariable Long id) {
        try {
            FarmerDTO farmer = farmerService.getFarmerById(id);
            return ResponseEntity.ok(farmer);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Get Current Farmer Profile
    @GetMapping("/profile")
    public ResponseEntity<?> getCurrentFarmer(Authentication authentication) {
        try {
            String email = authentication.getName();
            FarmerDTO farmer = farmerService.getFarmerByEmail(email);
            return ResponseEntity.ok(farmer);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Change Password
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> passwordData) {
        try {
            Long farmerId = Long.parseLong(passwordData.get("farmerId"));
            String oldPassword = passwordData.get("oldPassword");
            String newPassword = passwordData.get("newPassword");
            authService.changeFarmerPassword(farmerId, oldPassword, newPassword);
            return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Get All Farmers
    @GetMapping("/all")
    public ResponseEntity<List<FarmerDTO>> getAllFarmers() {
        return ResponseEntity.ok(farmerService.getAllFarmers());
    }

    // Add Product
    @PostMapping("/products")
    public ResponseEntity<?> addProduct(Authentication authentication, @RequestBody ProductDTO productDTO) {
        try {
            Long farmerId = getFarmerIdFromAuth(authentication);
            ProductDTO product = farmerService.addProduct(farmerId, productDTO);
            return ResponseEntity.ok(product);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Remove Product
    @DeleteMapping("/products/{productId}")
    public ResponseEntity<?> removeProduct(Authentication authentication, @PathVariable Long productId) {
        try {
            Long farmerId = getFarmerIdFromAuth(authentication);
            farmerService.removeProduct(farmerId, productId);
            return ResponseEntity.ok(Map.of("message", "Product deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Update Product
    @PutMapping("/products/{productId}")
    public ResponseEntity<?> updateProduct(Authentication authentication, @PathVariable Long productId,
            @RequestBody ProductDTO productDTO) {
        try {
            Long farmerId = getFarmerIdFromAuth(authentication);
            ProductDTO product = farmerService.updateProduct(farmerId, productId, productDTO);
            return ResponseEntity.ok(product);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Get Farmer's Products
    @GetMapping("/products")
    public ResponseEntity<?> getFarmerProducts(Authentication authentication) {
        try {
            Long farmerId = getFarmerIdFromAuth(authentication);
            List<ProductDTO> products = farmerService.getFarmerProducts(farmerId);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // Helper method to get farmer ID from authentication
    private Long getFarmerIdFromAuth(Authentication authentication) {
        String email = authentication.getName();
        return farmerService.getFarmerByEmail(email).getId();
    }
}
