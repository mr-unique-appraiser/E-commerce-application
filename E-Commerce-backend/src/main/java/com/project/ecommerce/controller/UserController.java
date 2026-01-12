package com.project.ecommerce.controller;

import com.project.ecommerce.dto.UserRequestDTO;
import com.project.ecommerce.dto.UserResponseDTO;
import com.project.ecommerce.entity.PassUpdate;
import com.project.ecommerce.entity.User;
import com.project.ecommerce.exception.UserNotFoundException;
import com.project.ecommerce.service.UserService;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    @Autowired
    private UserService myUserService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> registerUser(@RequestBody UserRequestDTO userRequestDTO) throws BadRequestException {

        UserResponseDTO user1 =myUserService.registerUser(myUserService.convertToUser(userRequestDTO));
        return new ResponseEntity<>(user1, HttpStatus.CREATED);
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<UserResponseDTO> getUserProfile(Principal principal) throws UserNotFoundException {
        System.out.println(principal.getName());
        UserResponseDTO user=myUserService.getUserProfile(principal.getName());
        return new ResponseEntity<>(user,HttpStatus.OK);

    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<UserResponseDTO> updateUserProfile(@RequestBody UserRequestDTO updatedUser, Principal principal) throws UserNotFoundException {
        UserResponseDTO user=myUserService.updateUserProfile(myUserService.convertToUser(updatedUser),principal.getName());
        return new ResponseEntity<>(user,HttpStatus.OK);

    }

    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestBody PassUpdate updatePassword, Principal principal) throws UserNotFoundException, BadRequestException {
        System.out.println(updatePassword.getOldPassword()+" "+updatePassword.getNewPassword());
        myUserService.changePassword(updatePassword.getOldPassword(),updatePassword.getNewPassword(),principal.getName());
        return new ResponseEntity<>("Password Updated Successfully",HttpStatus.OK);
    }

    @DeleteMapping("")
    public ResponseEntity<String> deleteAccount(Principal principal) throws UserNotFoundException {
        myUserService.deleteAccount(principal.getName());
        return new ResponseEntity<>("Account Deactivated Successfully",HttpStatus.OK);
    }

}
