package com.example.ebookstore.service;

import com.example.ebookstore.dto.Dtos.*;
import com.example.ebookstore.model.Address;
import com.example.ebookstore.repo.AddressRepository;
import com.example.ebookstore.repo.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AddressService {
    private final AddressRepository addresses;
    private final UserRepository users;

    public AddressService(AddressRepository addresses, UserRepository users) {
        this.addresses = addresses;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> list(Long userId) {
        return addresses.findByUserIdOrderById(userId).stream().map(Mappers::address).toList();
    }

    public AddressResponse create(Long userId, AddressRequest req) {
        Address a = new Address();
        a.setUser(users.getReferenceById(userId));
        a.setLine1(req.line1().trim());
        a.setCity(req.city().trim());
        a.setPostalCode(req.postalCode().trim());
        a.setCountry(req.country().trim());
        return Mappers.address(addresses.save(a));
    }

    public void delete(Long userId, Long id) {
        addresses.findByIdAndUserId(id, userId).ifPresent(addresses::delete);
    }
}
