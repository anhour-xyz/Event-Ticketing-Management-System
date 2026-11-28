package com.anhour.tickets.repositories;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.anhour.tickets.domain.entities.User;
import java.util.UUID;
import java.util.List;


@Repository
public interface UserRepository extends JpaRepository<User, UUID> {


}
