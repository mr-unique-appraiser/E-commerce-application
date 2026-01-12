package com.project.ecommerce.service;

import com.project.ecommerce.entity.Role;
import com.project.ecommerce.entity.User;
import com.project.ecommerce.enums.RoleType;
import com.project.ecommerce.exception.UserNotFoundException;
import com.project.ecommerce.repo.RoleRepository;
import com.project.ecommerce.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepo;
    @Autowired
    private RoleRepository roleRepo;

    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    public User getUserById(Long id) throws UserNotFoundException {
        User user= userRepo.findById(id).orElse(null);
        if(user==null){
            throw new UserNotFoundException("User not found with id: "+id);
        }
        return user;
    }

    public User updateRole(Long id, RoleType role) throws UserNotFoundException {
        User user=userRepo.findById(id).orElse(null);
        if(user==null){
            throw new UserNotFoundException("User not found");
        }
        Role newRole=roleRepo.findByRoleName(role);
        if(newRole==null){
            throw new UserNotFoundException("Role not found");
        }
        user.setRole(newRole);
        return userRepo.save(user);
    }

    public void updateStatus(Long id, boolean status) throws UserNotFoundException {
        User user=userRepo.findById(id).orElse(null);
        if(user==null){
            throw new UserNotFoundException("User not found");
        }
        user.setEnabled(status);
        userRepo.save(user);
    }
}
