package com.anhour.tickets.services;

import org.springframework.stereotype.Service;
import com.anhour.tickets.domain.entities.User;
import java.util.UUID;

@Service 
public interface UserService {
    User getUserById(UUID userId);

    User ensureUserExists(UUID userId, String name, String email);
    
}
