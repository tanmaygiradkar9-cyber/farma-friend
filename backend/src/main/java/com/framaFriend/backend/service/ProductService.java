package com.framaFriend.backend.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.framaFriend.backend.dto.PageResponse;
import com.framaFriend.backend.dto.ProductRequest;
import com.framaFriend.backend.dto.ProductResponse;
import com.framaFriend.backend.entity.PreBookingStatus;
import com.framaFriend.backend.entity.Product;
import com.framaFriend.backend.entity.Role;
import com.framaFriend.backend.entity.User;
import com.framaFriend.backend.exception.ForbiddenException;
import com.framaFriend.backend.repository.PreBookingRepository;
import com.framaFriend.backend.repository.ProductRepository;
import com.framaFriend.backend.repository.UserRepository;
import com.framaFriend.backend.security.AuthenticatedUser;
import com.framaFriend.backend.specification.ProductSpecs;

import lombok.RequiredArgsConstructor;



import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;


import com.framaFriend.backend.entity.Category;


@Service 
@RequiredArgsConstructor 
public class ProductService {
    private  final ProductRepository productRepository;
    private  final UserRepository userRepository;
        private final PreBookingRepository preBookingRepository;

            private static final int MAX_PAGE_SIZE = 50;
    private static final Set<String> SORTABLE_FIELDS = Set.of("name", "pricePerKg", "createdAt", "harvestDate");

    public ProductResponse create(ProductRequest req, Long farmerId) {
        User farmer = userRepository.findById(farmerId)
                .orElseThrow(() -> new NoSuchElementException("Farmer not found"));

        if (farmer.getRole() != Role.FARMER) {
            throw new IllegalArgumentException("Only farmers can add products");
        }

        Product product = new Product();
        product.setName(req.getName());
        product.setDescription(req.getDescription());
        product.setCategory(req.getCategory());
        product.setPricePerKg(req.getPricePerKg());
        product.setHarvestDate(req.getHarvestDate());
        product.setFarmer(farmer);
                applyShelfLife(product, req, LocalDate.now());

        return toResponse(productRepository.save(product));
    }

        @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return productRepository.findById(id)
                .filter(Product::isActive)
                .map(this::toResponse)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));
    }

    // @Transactional(readOnly = true)
    // public List<ProductResponse> getAllActive() {
    //     return productRepository.findByActiveTrue().stream()
    //             .map(this::toResponse)
    //             .toList();
    // }

     ProductResponse toResponse(Product p) {
        boolean preBooking = p.getHarvestDate() != null
                && p.getHarvestDate().isAfter(LocalDate.now());

        return new ProductResponse(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getCategory(),
                p.getPricePerKg(),
                p.getHarvestDate(),
                preBooking,
                p.getFarmer().getId(),
                p.getFarmer().getName(),
                p.getShelfLifeDays(),
                p.getExpiresOn(),
                p.getFarmer().getCity(),
                p.getFarmer().getState(),
                p.getImageFile()== null ? null : "/api/images/"+ p.getImageFile());
    }


        @Transactional
    public ProductResponse update(Long id, ProductRequest req, AuthenticatedUser user) {
        Product product = findOwned(id, user);

        product.setName(req.getName());
        product.setDescription(req.getDescription());
        product.setCategory(req.getCategory());
        product.setPricePerKg(req.getPricePerKg());
        product.setHarvestDate(req.getHarvestDate());
                applyShelfLife(product, req, product.getCreatedAt().toLocalDate());


        // No save() needed: Hibernate writes the changes when the transaction commits
        return toResponse(product);
    }

    // Soft delete: the row stays, so old orders and pre-bookings keep working
    @Transactional
    public void delete(Long id, AuthenticatedUser user) {
        Product product = findOwned(id, user);

        if (preBookingRepository.countByProductIdAndStatus(id, PreBookingStatus.BOOKED) > 0) {
                        throw new IllegalArgumentException(
                    "This product has active pre-bookings. Mark the harvest as failed or wait until they are converted");
        }
        product.setActive(false);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getMine(Long farmerId) {
        return productRepository.findByFarmerId(farmerId).stream()
                .filter(Product::isActive)
                .map(this::toResponse)
                .toList();
    }

    // Loads an active product and makes sure the caller owns it (admins may manage any)
     Product findOwned(Long id, AuthenticatedUser user) {
        Product product = productRepository.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));

        if (user.role() != Role.ADMIN && !product.getFarmer().getId().equals(user.id())) {
            throw new ForbiddenException("You can only manage your own products");
        }
        return product;
    }



        @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(String search, Category category,
            BigDecimal minPrice, BigDecimal maxPrice, Boolean preBooking,
            int page, int size, String sortBy, String direction) {

        if (page < 0) {
            throw new IllegalArgumentException("page must be 0 or more");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (!SORTABLE_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("sortBy must be one of: " + SORTABLE_FIELDS);
        }
        if (!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) {
            throw new IllegalArgumentException("direction must be asc or desc");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("minPrice cannot be greater than maxPrice");
        }

        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        // The extra id sort keeps the order stable, so pages never repeat or skip rows
        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sortBy).and(Sort.by(Sort.Direction.ASC, "id")));

        Page<Product> result = productRepository.findAll(
                ProductSpecs.filter(search, category, minPrice, maxPrice, preBooking, LocalDate.now()),
                pageable);

        List<ProductResponse> content = result.getContent().stream().map(this::toResponse).toList();
        return new PageResponse<>(content, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), result.isLast());
    }


        // Fresh until: harvest date (or the listing date for already harvested produce) + shelf life
    private void applyShelfLife(Product product, ProductRequest req, LocalDate listedOn) {
        Integer days = req.getShelfLifeDays();
        LocalDate expiresOn = null;

        if (days != null) {
            LocalDate base = req.getHarvestDate() != null ? req.getHarvestDate() : listedOn;
            expiresOn = base.plusDays(days);
            if (expiresOn.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Shelf life ends before today, so this product would already be expired");
            }
        }
        product.setShelfLifeDays(days);
        product.setExpiresOn(expiresOn);
    }

    
}
