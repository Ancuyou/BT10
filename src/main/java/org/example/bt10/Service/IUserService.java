package org.example.bt10.Service;

import org.example.bt10.Entities.User;

public interface IUserService {
    User save(User user);

    User findByUsername(String username);
}
