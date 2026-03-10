package com.gd.store_application.service;

import com.gd.store_application.dto.UserLoginDTO;
import com.gd.store_application.dto.UserRegistrationDTO;

public interface UserService {
    void register(UserRegistrationDTO userRegistrationDTO);

    void login(UserLoginDTO userLoginDTO); // Removed HttpSession
}
