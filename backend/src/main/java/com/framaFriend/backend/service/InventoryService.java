package com.framaFriend.backend.service;

import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.framaFriend.backend.dto.InventoryRequest;
import com.framaFriend.backend.dto.InventoryResponse;
import com.framaFriend.backend.entity.Inventory;
import com.framaFriend.backend.entity.Product;
import com.framaFriend.backend.exception.ForbiddenException;
import com.framaFriend.backend.repository.InventoryRepository;
import com.framaFriend.backend.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    @Transactional
    public InventoryResponse create(InventoryRequest req, Long farmerId) {
        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new NoSuchElementException("Product not found"));

        assertOwner(product, farmerId);

        if (inventoryRepository.existsByProductId(req.getProductId())) {
            throw new IllegalArgumentException("Inventory already exists for this product");
        }

        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setQuantityKg(req.getQuantityKg());
        return toResponse(inventoryRepository.save(inventory));
    }

    @Transactional(readOnly = true)
    public InventoryResponse getByProductId(Long productId) {
        return toResponse(findInventory(productId));
    }

    // API entry point for farmers: only the owner of the product can add stock
    @Transactional
    public InventoryResponse addStockAsOwner(Long productId, int quantityKg, Long farmerId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));
        assertOwner(product, farmerId);
        return addStock(productId, quantityKg);
    }

    // Internal use (order cancel, pre-booking cancel): no logged-in farmer is involved
    @Transactional
    public InventoryResponse addStock(Long productId, int quantityKg) {
        Inventory inventory = findInventory(productId);
        inventory.setQuantityKg(inventory.getQuantityKg() + quantityKg);
        return toResponse(inventoryRepository.save(inventory));
    }

    @Transactional
    public InventoryResponse reduceStock(Long productId, int quantityKg) {
        Inventory inventory = findInventory(productId);

        if (inventory.getQuantityKg() < quantityKg) {
            throw new IllegalArgumentException("Insufficient stock");
        }

        inventory.setQuantityKg(inventory.getQuantityKg() - quantityKg);
        return toResponse(inventoryRepository.save(inventory));
    }

    private void assertOwner(Product product, Long farmerId) {
        if (!product.getFarmer().getId().equals(farmerId)) {
            throw new ForbiddenException("You can only manage your own products");
        }
    }

    private Inventory findInventory(Long productId) {
        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new NoSuchElementException("Inventory not found for this product"));
    }

    private InventoryResponse toResponse(Inventory i) {
        return new InventoryResponse(
                i.getProduct().getId(), i.getProduct().getName(), i.getQuantityKg());
    }
}