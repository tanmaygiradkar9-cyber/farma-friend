package com.framaFriend.backend.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.framaFriend.backend.dto.AddressRequest;
import com.framaFriend.backend.dto.AddressResponse;
import com.framaFriend.backend.entity.Address;
import com.framaFriend.backend.repository.AddressRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AddressService {

    private static final int MAX_ADDRESSES = 5;

    private final AddressRepository addressRepository;

    @Transactional(readOnly = true)
    public List<AddressResponse> list(Long userId) {
        return addressRepository.findByUserIdOrderByDefaultAddressDescCreatedAtAsc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AddressResponse create(AddressRequest req, Long userId) {
        long existing = addressRepository.countByUserId(userId);
        if (existing >= MAX_ADDRESSES) {
            throw new IllegalArgumentException("You can save at most " + MAX_ADDRESSES + " addresses");
        }

        Address address = new Address();
        address.setUserId(userId);
        apply(address, req);
        // The first saved address becomes the default automatically
        address.setDefaultAddress(existing == 0);
        return toResponse(addressRepository.save(address));
    }

    @Transactional
    public AddressResponse update(Long id, AddressRequest req, Long userId) {
        Address address = findOwned(id, userId);
        apply(address, req);
        return toResponse(address);
    }

    @Transactional
    public AddressResponse makeDefault(Long id, Long userId) {
        Address target = findOwned(id, userId);
        // Exactly one default address at any time
        for (Address address : addressRepository.findByUserIdOrderByDefaultAddressDescCreatedAtAsc(userId)) {
            address.setDefaultAddress(address.getId().equals(target.getId()));
        }
        return toResponse(target);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        Address address = findOwned(id, userId);
        boolean wasDefault = address.isDefaultAddress();
        addressRepository.delete(address);

        // If the default was removed, the oldest remaining address takes its place
        if (wasDefault) {
            addressRepository.findByUserIdOrderByDefaultAddressDescCreatedAtAsc(userId).stream()
                    .findFirst()
                    .ifPresent(next -> next.setDefaultAddress(true));
        }
    }

    // Looked up by id AND owner: someone else's address looks like "not found"
    private Address findOwned(Long id, Long userId) {
        return addressRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NoSuchElementException("Address not found"));
    }

    private void apply(Address address, AddressRequest req) {
        address.setLabel(req.getLabel());
        address.setFullName(req.getFullName().trim());
        address.setPhone(req.getPhone());
        address.setLine1(req.getLine1().trim());
        address.setLine2(req.getLine2() == null ? null : req.getLine2().trim());
        address.setCity(req.getCity().trim());
        address.setState(req.getState().trim());
        address.setPincode(req.getPincode());
    }

    private AddressResponse toResponse(Address a) {
        return new AddressResponse(a.getId(), a.getLabel(), a.getFullName(), a.getPhone(), a.getLine1(),
                a.getLine2(), a.getCity(), a.getState(), a.getPincode(), a.isDefaultAddress());
    }
}
