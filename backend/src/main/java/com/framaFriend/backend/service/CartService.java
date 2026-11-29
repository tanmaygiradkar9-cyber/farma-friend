package com.framaFriend.backend.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.framaFriend.backend.dto.CartItemRequest;
import com.framaFriend.backend.dto.CartItemResponse;
import com.framaFriend.backend.dto.CartResponse;
import com.framaFriend.backend.entity.Cart;
import com.framaFriend.backend.entity.CartItem;
import com.framaFriend.backend.entity.Inventory;
import com.framaFriend.backend.entity.Product;
import com.framaFriend.backend.entity.Role;
import com.framaFriend.backend.entity.User;
import com.framaFriend.backend.repository.CartRepository;
import com.framaFriend.backend.repository.InventoryRepository;
import com.framaFriend.backend.repository.ProductRepository;
import com.framaFriend.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class CartService {
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    @Transactional 
    public CartResponse getCart(Long buyerId) {
        return toResponse(getOrCreateCart(buyerId));
    }

    @Transactional
    public CartResponse addItem(Long buyerId, CartItemRequest req) {
        Cart cart = getOrCreateCart(buyerId);

        Product product = productRepository.findById(req.getProductId())
                .filter(Product::isActive)
                                .filter(p -> !p.isExpired(LocalDate.now()))
                .orElseThrow(() -> new NoSuchElementException("Product not found"));

        CartItem item = findItem(cart, product.getId());
        int newQuantity = (item == null ? 0 : item.getQuantityKg()) + req.getQuantityKg();
        checkStock(product.getId(), newQuantity);

        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            cart.getItems().add(item);
        }
        item.setQuantityKg(newQuantity);

        cartRepository.save(cart);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse updateQuantity(Long buyerId, Long productId, int quantityKg) {
        Cart cart = getOrCreateCart(buyerId);
        CartItem item = findItem(cart, productId);
        if (item == null) {
            throw new NoSuchElementException("Item not in cart");
        }
        checkStock(productId, quantityKg);
        item.setQuantityKg(quantityKg);
        return toResponse(cart);
    }


    @Transactional
    public CartResponse removeItem(Long buyerId, Long productId) {
        Cart cart = getOrCreateCart(buyerId);
        boolean removed = cart.getItems().removeIf(i -> i.getProduct().getId().equals(productId));
        if (!removed) {
            throw new NoSuchElementException("Item not in cart");
        }
        return toResponse(cart);
    }



    @Transactional
    public CartResponse clear(Long buyerId) {
        Cart cart = getOrCreateCart(buyerId);
        cart.getItems().clear();
        return toResponse(cart);
    }


    private Cart getOrCreateCart(Long buyerId) {
        return cartRepository.findByBuyerId(buyerId).orElseGet(() -> {
            User buyer = userRepository.findById(buyerId)
                    .orElseThrow(() -> new NoSuchElementException("Buyer not found"));
            if (buyer.getRole() != Role.BUYER) {
                throw new IllegalArgumentException("Only buyers can have a cart");
            }
            Cart cart = new Cart();
            cart.setBuyer(buyer);
            return cartRepository.save(cart);
        });
    }


    private CartItem findItem(Cart cart, Long productId) {
        return cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);
    }


     private void checkStock(Long productId, int requestedKg) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product is not available for sale yet"));
        if (inventory.getQuantityKg() < requestedKg) {
            throw new IllegalArgumentException("Requested quantity is more than available stock");
        }
    }


    private CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(i -> new CartItemResponse(
                        i.getProduct().getId(),
                        i.getProduct().getName(),
                        i.getProduct().getPricePerKg(),
                        i.getQuantityKg(),
                        i.getProduct().getPricePerKg().multiply(BigDecimal.valueOf(i.getQuantityKg()))))
                .toList();

        BigDecimal total = items.stream()
                .map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(cart.getBuyer().getId(), items, total);
    }


    
}
