package com.project.ecommerce.controller;

import com.project.ecommerce.dto.AddressRequestDTO;
import com.project.ecommerce.dto.AddressResponseDTO;
import com.project.ecommerce.entity.Address;
import com.project.ecommerce.exception.AddressAlreadyExistException;
import com.project.ecommerce.exception.AddressNotFoundException;
import com.project.ecommerce.exception.UserNotFoundException;
import com.project.ecommerce.service.AddressService;
import jakarta.validation.Valid;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/addresses")
@PreAuthorize("hasRole('USER')")
public class AddressController {

    @Autowired
    private AddressService addressService;
    @PostMapping("")
    public ResponseEntity<AddressResponseDTO> addAddress(@RequestBody @Valid AddressRequestDTO address, Authentication authentication) throws UserNotFoundException, AddressAlreadyExistException {
        AddressResponseDTO add=addressService.addAddress(addressService.convertToAddress(address), authentication.getName());
        return new ResponseEntity<>(add, HttpStatus.CREATED);
    }

    @GetMapping("")
    public ResponseEntity<List<AddressResponseDTO>> getAllAddresses(Authentication authentication) throws UserNotFoundException {
        return new ResponseEntity<>(addressService.getAllAddresses(authentication.getName()), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AddressResponseDTO> getAddressById(@PathVariable Long id,Authentication authentication) throws AddressNotFoundException {
        return new ResponseEntity<>(addressService.getAddressById(id,authentication.getName()),HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AddressResponseDTO> updateAddress(@PathVariable Long id, @RequestBody AddressRequestDTO address, Authentication authentication ) throws AddressNotFoundException {
        AddressResponseDTO add= addressService.updateAddress(id, addressService.convertToAddress(address), authentication.getName());
        return new ResponseEntity<>(add, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAddress(@PathVariable Long id, Authentication authentication) throws AddressNotFoundException {
        addressService.deleteAddress(id, authentication.getName());
        return new ResponseEntity<>("Address Deleted", HttpStatus.OK);
    }

}
