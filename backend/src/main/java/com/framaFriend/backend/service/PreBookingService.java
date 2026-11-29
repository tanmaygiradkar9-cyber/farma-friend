package com.framaFriend.backend.service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.framaFriend.backend.dto.DemandResponse;
import com.framaFriend.backend.dto.HarvestFailureResponse;
import com.framaFriend.backend.dto.PreBookingRequest;
import com.framaFriend.backend.dto.PreBookingResponse;
import com.framaFriend.backend.entity.Address;
import com.framaFriend.backend.entity.ShippingAddress;
import com.framaFriend.backend.entity.Inventory;
import com.framaFriend.backend.entity.Order;
import com.framaFriend.backend.entity.PreBooking;
import com.framaFriend.backend.entity.PreBookingStatus;
import com.framaFriend.backend.entity.Product;
import com.framaFriend.backend.entity.Role;

import com.framaFriend.backend.entity.User;
import com.framaFriend.backend.exception.ForbiddenException;
import com.framaFriend.backend.repository.AddressRepository;
import com.framaFriend.backend.repository.InventoryRepository;
import com.framaFriend.backend.repository.PreBookingRepository;
import com.framaFriend.backend.repository.ProductRepository;
import com.framaFriend.backend.repository.UserRepository;
import com.framaFriend.backend.security.AuthenticatedUser;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class PreBookingService {

    private final PreBookingRepository preBookingRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryService inventoryService;
    private final OrderService orderService;

    private final AddressRepository addressRepository;


     @Transactional
    public PreBookingResponse create(PreBookingRequest req, Long buyerId) {
        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new NoSuchElementException("Buyer not found"));
        if (buyer.getRole() != Role.BUYER) {
            throw new IllegalArgumentException("Only buyers can pre-book");
        }

                Address address = addressRepository.findByIdAndUserId(req.getAddressId(), buyerId)
                .orElseThrow(() -> new NoSuchElementException("Address not found"));

        Product product = productRepository.findById(req.getProductId())
                .filter(Product::isActive)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));

        // Pre-booking is only open while the harvest is still in the future
        LocalDate harvestDate = product.getHarvestDate();
        if (harvestDate == null || !harvestDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("This product is not open for pre-booking");
        }

        // Reserves the expected quantity; throws "Insufficient stock" if over-booked
        inventoryService.reduceStock(product.getId(), req.getQuantityKg());

        PreBooking booking = new PreBooking();
        booking.setBuyer(buyer);
        booking.setProduct(product);
        booking.setQuantityKg(req.getQuantityKg());
        booking.setPriceAtBooking(product.getPricePerKg());
        booking.setShippingAddress(ShippingAddress.from(address));

        return toResponse(preBookingRepository.save(booking));
    }


    @Transactional
    public PreBookingResponse cancel(Long id, AuthenticatedUser user) {
        PreBooking booking = find(id);
        if (user.role() != Role.ADMIN && !booking.getBuyer().getId().equals(user.id())) {
            throw new ForbiddenException("You can only cancel your own pre-bookings");
        }

        inventoryService.addStock(booking.getProduct().getId(), booking.getQuantityKg());
        booking.setStatus(PreBookingStatus.CANCELLED);
                booking.setCancelReason("BUYER_CANCELLED");
        return toResponse(booking);
    }



    @Transactional
    public PreBookingResponse convert(Long id, AuthenticatedUser user) {
        PreBooking booking = find(id);
        assertProductOwnerOrAdmin(booking.getProduct(), user);

        LocalDate harvestDate = booking.getProduct().getHarvestDate();
        if (harvestDate != null && harvestDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Harvest date has not arrived yet");
        }

        Order order = orderService.createFromPreBooking(booking);
        booking.setOrderId(order.getId());
        booking.setStatus(PreBookingStatus.CONVERTED);
        return toResponse(booking);
    }


   @Transactional(readOnly = true)
    public PreBookingResponse getById(Long id, AuthenticatedUser user) {
        PreBooking booking = find(id);
        boolean isBuyer = booking.getBuyer().getId().equals(user.id());
        boolean isOwner = booking.getProduct().getFarmer().getId().equals(user.id());
        if (user.role() != Role.ADMIN && !isBuyer && !isOwner) {
            throw new ForbiddenException("You can only view your own pre-bookings");
        }
        return toResponse(booking);
    }

    @Transactional(readOnly = true)
    public List<PreBookingResponse> getByBuyer(Long buyerId) {
        return preBookingRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId).stream()
                .map(this::toResponse)
                .toList();
    }

   @Transactional(readOnly = true)
    public List<PreBookingResponse> getByProduct(Long productId, AuthenticatedUser user) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));
        assertProductOwnerOrAdmin(product, user);

        return preBookingRepository.findByProductIdOrderByCreatedAtDesc(productId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DemandResponse getDemand(Long productId, AuthenticatedUser user) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));
        assertProductOwnerOrAdmin(product, user);
        long booked = preBookingRepository
                .sumQuantityByProductAndStatus(productId, PreBookingStatus.BOOKED);
        long count = preBookingRepository
                .countByProductIdAndStatus(productId, PreBookingStatus.BOOKED);
        int available = inventoryRepository.findByProductId(productId)
                .map(Inventory::getQuantityKg)
                .orElse(0);

        return new DemandResponse(product.getId(), product.getName(),
                product.getHarvestDate(), booked, count, available);
    }

    private PreBooking find(Long id) {
        return preBookingRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Pre-booking not found"));
    }

       private PreBookingResponse toResponse(PreBooking b) {
        return new PreBookingResponse(b.getId(), b.getBuyer().getId(), b.getProduct().getId(),
                b.getProduct().getName(), b.getQuantityKg(), b.getPriceAtBooking(),
                b.getProduct().getHarvestDate(), b.getStatus(), b.getOrderId(),
                b.getCancelReason());
    }

    private void assertProductOwnerOrAdmin(Product product, AuthenticatedUser user) {
        if (user.role() != Role.ADMIN && !product.getFarmer().getId().equals(user.id())) {
            throw new ForbiddenException("You can only manage pre-bookings of your own products");
        }
    }


        // The expected crop is gone: cancel every active booking and take the product off sale
    @Transactional
    public HarvestFailureResponse failHarvest(Long productId, AuthenticatedUser user) {
        Product product = productRepository.findById(productId)
                .filter(Product::isActive)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));
        assertProductOwnerOrAdmin(product, user);

        if (product.getHarvestDate() == null) {
            throw new IllegalArgumentException(
                    "Only products with a harvest date can be marked as harvest failed");
        }

        List<PreBooking> bookings = preBookingRepository
                .findByProductIdAndStatus(productId, PreBookingStatus.BOOKED);
        for (PreBooking booking : bookings) {
            booking.setStatus(PreBookingStatus.CANCELLED);
            booking.setCancelReason("HARVEST_FAILED");
        }

        // The crop does not exist, so there is no stock to give back: set it to zero
        inventoryRepository.findByProductId(productId).ifPresent(inv -> inv.setQuantityKg(0));
        product.setActive(false);

        int affectedKg = bookings.stream().mapToInt(PreBooking::getQuantityKg).sum();
        return new HarvestFailureResponse(product.getId(), product.getName(), bookings.size(), affectedKg);
    }

        // Used by the scheduler: no logged-in user, and each booking gets its own transaction
    @Transactional
    public void autoConvert(Long bookingId) {
        PreBooking booking = find(bookingId);
        if (booking.getStatus() != PreBookingStatus.BOOKED) {
            return; // already handled by someone else
        }
        Order order = orderService.createFromPreBooking(booking);
        booking.setOrderId(order.getId());
        booking.setStatus(PreBookingStatus.CONVERTED);
    }
    
}
