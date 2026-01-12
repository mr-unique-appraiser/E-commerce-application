package com.project.ecommerce.service;

import com.project.ecommerce.entity.User;
import com.project.ecommerce.entity.UserPrincipal;
import com.project.ecommerce.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepo;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user=userRepo.findByName(username);
        if(user==null){
            throw new UsernameNotFoundException("User not found with username: "+username);
        }
        return new UserPrincipal(user);
    }
}
