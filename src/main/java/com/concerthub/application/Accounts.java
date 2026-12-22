package com.concerthub.application;

import com.concerthub.domain.entity.User;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface Accounts extends Repository<User, Long> {
  Optional<User> findByEmail(String email);

  User save(User u);
}
