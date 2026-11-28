package com.anhour.tickets.services.impl;

import com.anhour.tickets.exceptions.UserNotFoundException;
import org.springframework.stereotype.Service;
import com.anhour.tickets.domain.entities.User;
import com.anhour.tickets.repositories.UserRepository;
import com.anhour.tickets.services.UserService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;

    @Override 
    public User getUserById(UUID userId){
        return userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException(
                "User with ID '%s' was not found".formatted(userId)));
    }

    @Override 
    public User ensureUserExists(UUID userId, String name, String email){
        return userRepository.findById(userId).orElseGet(() -> {
            User user = new User();
            user.setId(userId);
            user.setName(name);
            user.setEmail(email);
            return userRepository.save(user);
        });
    }
    
}
