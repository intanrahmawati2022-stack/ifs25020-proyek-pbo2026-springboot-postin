package org.delcom.ifs25020springbootpostin.domain.repository;

import org.delcom.ifs25020springbootpostin.domain.entity.User;
import java.util.Optional;

public interface IUserRepository extends IRepository<User, Long> {

    Optional<User> findByUsername(String username);
}
