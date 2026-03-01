package com.example.demo.Services;

import com.example.demo.Entity.Farmer;
import com.example.demo.Entity.Product;
import com.example.demo.Repository.FarmerRepository;
import com.example.demo.Repository.ProductRepository;
import com.example.demo.Services.DTO.FarmerDTO;
import com.example.demo.Services.DTO.ProductDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FarmerService {

    @Autowired
    private FarmerRepository farmerRepository;

    @Autowired
    private ProductRepository productRepository;

    // Farmer Registration
    @Transactional
    public FarmerDTO registerFarmer(FarmerDTO farmerDTO) {
        if (farmerRepository.existsByEmail(farmerDTO.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        Farmer farmer = new Farmer();
        farmer.setName(farmerDTO.getName());
        farmer.setEmail(farmerDTO.getEmail());
        farmer.setPassword(farmerDTO.getPassword()); // In production, hash the password
        farmer.setPhone(farmerDTO.getPhone());
        farmer.setAddress(farmerDTO.getAddress());
        farmer.setCity(farmerDTO.getCity());
        farmer.setState(farmerDTO.getState());
        farmer.setPincode(farmerDTO.getPincode());
        farmer.setFarmDescription(farmerDTO.getFarmDescription());

        Farmer savedFarmer = farmerRepository.save(farmer);
        return mapToFarmerDTO(savedFarmer);
    }

    // Farmer Login
    public FarmerDTO loginFarmer(String email, String password) {
        Optional<Farmer> farmer = farmerRepository.findByEmail(email);
        if (farmer.isEmpty()) {
            throw new RuntimeException("Invalid email or password");
        }
        if (!farmer.get().getPassword().equals(password)) {
            throw new RuntimeException("Invalid email or password");
        }
        return mapToFarmerDTO(farmer.get());
    }

    // Get Farmer by ID
    public FarmerDTO getFarmerById(Long id) {
        Farmer farmer = farmerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));
        return mapToFarmerDTO(farmer);
    }

    // Get Farmer by Email
    public FarmerDTO getFarmerByEmail(String email) {
        Farmer farmer = farmerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));
        return mapToFarmerDTO(farmer);
    }

    // Add Product
    @Transactional
    public ProductDTO addProduct(Long farmerId, ProductDTO productDTO) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        Product product = new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setQuantity(productDTO.getQuantity());
        product.setCategory(productDTO.getCategory());
        product.setImageUrl(productDTO.getImageUrl());
        product.setFarmer(farmer);

        Product savedProduct = productRepository.save(product);
        return mapToProductDTO(savedProduct);
    }

    // Remove Product
    @Transactional
    public void removeProduct(Long farmerId, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getFarmer().getId().equals(farmerId)) {
            throw new RuntimeException("You are not authorized to delete this product");
        }

        productRepository.delete(product);
    }

    // Update Product
    @Transactional
    public ProductDTO updateProduct(Long farmerId, Long productId, ProductDTO productDTO) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getFarmer().getId().equals(farmerId)) {
            throw new RuntimeException("You are not authorized to update this product");
        }

        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setQuantity(productDTO.getQuantity());
        product.setCategory(productDTO.getCategory());
        product.setImageUrl(productDTO.getImageUrl());

        Product updatedProduct = productRepository.save(product);
        return mapToProductDTO(updatedProduct);
    }

    // Get Farmer's Products
    public List<ProductDTO> getFarmerProducts(Long farmerId) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        return productRepository.findByFarmer(farmer).stream()
                .map(this::mapToProductDTO)
                .collect(Collectors.toList());
    }

    // Change Password
    @Transactional
    public void changePassword(Long farmerId, String oldPassword, String newPassword) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        if (!farmer.getPassword().equals(oldPassword)) {
            throw new RuntimeException("Old password is incorrect");
        }

        farmer.setPassword(newPassword);
        farmerRepository.save(farmer);
    }

    // Get All Farmers
    public List<FarmerDTO> getAllFarmers() {
        return farmerRepository.findAll().stream()
                .map(this::mapToFarmerDTO)
                .collect(Collectors.toList());
    }

    // Helper methods to map entities to DTOs
    private FarmerDTO mapToFarmerDTO(Farmer farmer) {
        FarmerDTO dto = new FarmerDTO();
        dto.setId(farmer.getId());
        dto.setName(farmer.getName());
        dto.setEmail(farmer.getEmail());
        dto.setPhone(farmer.getPhone());
        dto.setAddress(farmer.getAddress());
        dto.setCity(farmer.getCity());
        dto.setState(farmer.getState());
        dto.setPincode(farmer.getPincode());
        dto.setFarmDescription(farmer.getFarmDescription());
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
}
