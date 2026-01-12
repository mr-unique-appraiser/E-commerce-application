package com.project.ecommerce.service;

import com.project.ecommerce.dto.UserRequestDTO;
import com.project.ecommerce.dto.UserResponseDTO;
import com.project.ecommerce.entity.Role;
import com.project.ecommerce.entity.User;
import com.project.ecommerce.enums.RoleType;
import com.project.ecommerce.exception.UserNotFoundException;
import com.project.ecommerce.repo.RoleRepository;
import com.project.ecommerce.repo.UserRepository;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private RoleRepository roleRepo;

    BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

    public UserResponseDTO registerUser(User user) throws BadRequestException {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        Role role=roleRepo.findByRoleName(RoleType.USER);
        user.setRole(role);
        user.setCreatedAt(LocalDate.now());
        user.setUpdatedAt(LocalDate.now());
        user.setEnabled(true);
        return convertToResponse(userRepo.save(user));
    }


    public UserResponseDTO getUserProfile(String name) throws UserNotFoundException {
        User user=userRepo.findByName(name);
        if(user==null){
            throw new UserNotFoundException("User not found");
        }
        return convertToResponse(user);
    }

    public UserResponseDTO updateUserProfile(User updatedUser, String name) throws UserNotFoundException {
        User user=userRepo.findByName(name);
        if(user==null){
            throw new UserNotFoundException("User not found");
        }
        if(updatedUser.getName()!=null) user.setName(updatedUser.getName());
        if(updatedUser.getEmail()!=null) user.setEmail(updatedUser.getEmail());
        user.setUpdatedAt(LocalDate.now());
        return convertToResponse(userRepo.save(user));
    }

    public void changePassword(String oldPassword, String newPassword, String name) throws BadRequestException {
        User user=userRepo.findByName(name);
        if(user==null){
            throw new BadRequestException("User not found");
        }
        if(passwordEncoder.matches(oldPassword,user.getPassword())){
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepo.save(user);
        }else{
            throw new BadRequestException("Old password is incorrect");
        }
    }

    public void deleteAccount(String name) throws UserNotFoundException {
        User user=userRepo.findByName(name);
        if(user==null){
            throw new UserNotFoundException("User not found");
        }
        userRepo.delete(user);
    }
    public UserResponseDTO convertToResponse(User user){
        UserResponseDTO userResponseDTO=new UserResponseDTO();
        userResponseDTO.setId(user.getId());
        userResponseDTO.setName(user.getName());
        userResponseDTO.setEmail(user.getEmail());
        return userResponseDTO;
    }

    public User convertToUser(UserRequestDTO userRequestDTO){
        User user=new User();
        user.setName(userRequestDTO.getName());
        user.setEmail(userRequestDTO.getEmail());
        user.setPassword(userRequestDTO.getPassword());
        return user;
    }
}
