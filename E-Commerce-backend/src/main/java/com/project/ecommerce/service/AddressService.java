package com.project.ecommerce.service;

import com.project.ecommerce.dto.AddressRequestDTO;
import com.project.ecommerce.dto.AddressResponseDTO;
import com.project.ecommerce.dto.UserResponseDTO;
import com.project.ecommerce.entity.Address;
import com.project.ecommerce.entity.User;
import com.project.ecommerce.exception.AddressAlreadyExistException;
import com.project.ecommerce.exception.AddressNotFoundException;
import com.project.ecommerce.exception.UserNotFoundException;
import com.project.ecommerce.repo.AddressRepository;
import com.project.ecommerce.repo.UserRepository;
import jakarta.transaction.Transactional;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AddressService {
    private UserRepository userRepo;
    private AddressRepository addressRepo;

    @Autowired
    public AddressService(UserRepository userRepo, AddressRepository addressRepo) {
        this.userRepo = userRepo;
        this.addressRepo = addressRepo;
    }

    public AddressResponseDTO addAddress(Address address, String name) throws UserNotFoundException, AddressAlreadyExistException {
        User user=userRepo.findByName(name);
        Address temp=addressRepo.findByStreetAndCityAndStateAndCountryAndPincodeAndUser(address.getStreet(),address.getCity(),address.getState(),address.getCountry(),address.getPincode(),user);
        if(temp!=null){
            throw new AddressAlreadyExistException("Provided address is already existed with id: "+temp.getId());
        }
        address.setFullName(name);
        if(user==null){
            throw new UserNotFoundException("User not found");
        }
        address.setUser(user);
        return convertToResponse(addressRepo.save(address));
    }


    public List<AddressResponseDTO> getAllAddresses(String name) throws UserNotFoundException {
        User user=userRepo.findByName(name);
        if(user==null){
            throw new UserNotFoundException("User not found");
        }
        List<AddressResponseDTO> addressResponseDTOs=new ArrayList<>();
        List<Address> addresses=addressRepo.findAllByUser(user);
        for(Address address:addresses){
            addressResponseDTOs.add(convertToResponse(address));
        }
        return addressResponseDTOs;
    }

    public AddressResponseDTO getAddressById(Long id, String name) throws AddressNotFoundException {
        User user=userRepo.findByName(name);
        List<Address> addresses=addressRepo.findAllByUser(user);
        for(Address address:addresses){
            if(address.getId().equals(id)){
                return convertToResponse(address);
            }
        }
        throw new AddressNotFoundException("Address not found with id: "+id+" for specified user");

    }

    public AddressResponseDTO updateAddress(Long id, Address updateAddress, String name) throws AddressNotFoundException {
        User user=userRepo.findByName(name);
        List<Address> addresses=addressRepo.findAllByUser(user);

        for(Address address : addresses){
            if(address.getId().equals(id)){
                if(updateAddress.getStreet()!=null) address.setStreet(updateAddress.getStreet());
                if(updateAddress.getCity()!=null) address.setCity(updateAddress.getCity());
                if(updateAddress.getState()!=null) address.setState(updateAddress.getState());
                if(updateAddress.getCountry()!=null) address.setCountry(updateAddress.getCountry());
                if(updateAddress.getPincode()!=null) address.setPincode(updateAddress.getPincode());
                return convertToResponse(addressRepo.save(address));
            }
        }
        throw new AddressNotFoundException("Address not found with id: "+id);
    }

    @Transactional
    public void deleteAddress(Long id, String name) throws AddressNotFoundException {
        User user=userRepo.findByName(name);
        List<Address> addresses=addressRepo.findAllByUser(user);

        for(Address address : addresses){
            if(address.getId().equals(id)){
                addressRepo.delete(address);
                return;
            }
        }
        throw new AddressNotFoundException("Address not found with id: "+id);
    }

    public Address convertToAddress(AddressRequestDTO address) {
        Address address1=new Address();
        address1.setStreet(address.getStreet());
        address1.setCity(address.getCity());
        address1.setState(address.getState());
        address1.setCountry(address.getCountry());
        address1.setPincode(address.getPincode());
        return address1;
    }
    public AddressResponseDTO convertToResponse(Address address){
        AddressResponseDTO addressResponseDTO=new AddressResponseDTO();
        addressResponseDTO.setId(address.getId());
        addressResponseDTO.setName(address.getFullName());
        addressResponseDTO.setStreet(address.getStreet());
        addressResponseDTO.setCity(address.getCity());
        addressResponseDTO.setState(address.getState());
        addressResponseDTO.setCountry(address.getCountry());
        addressResponseDTO.setPincode(address.getPincode());
        return addressResponseDTO;
    }
}
