package com.ethernos.eCommerce.Service;

import com.ethernos.eCommerce.Exceptions.InvalidCredentials;
import com.ethernos.eCommerce.Exceptions.UserAlreadyExists;
import com.ethernos.eCommerce.Exceptions.UserNotFoundException;
import com.ethernos.eCommerce.Models.User;
import com.ethernos.eCommerce.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
     @Autowired
     private final UserRepository userRepository;



//  get User
    public User getUserById(long id) {
        if (id <= 0) {
            throw new InvalidCredentials("Invalid user ID");
        }
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + id + " doesn't exist"));
    }

// create User
    public User createUser(User user){

        if(userRepository.existsByEmail(user.getEmail())){
           throw  new UserAlreadyExists("user with this email "+ user.getEmail() + "exists , please try using a different email address");
        }
       if(userRepository.existsByPhoneNumber(user.getPhoneNumber())){
           throw  new UserAlreadyExists("User already registered with this phoneNumber");

       }



        return userRepository.save(user);
    }



    // getAllUSers


    public List<User> getAllUsers(){
        return userRepository.findAll();
    }



}
