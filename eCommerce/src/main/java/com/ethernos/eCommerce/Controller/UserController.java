package com.ethernos.eCommerce.Controller;

import com.ethernos.eCommerce.Exceptions.InvalidCredentials;
import com.ethernos.eCommerce.Exceptions.UserNotFoundException;
import com.ethernos.eCommerce.Models.User;
import com.ethernos.eCommerce.Models.UserContext;
import com.ethernos.eCommerce.Repository.UserRepository;
import com.ethernos.eCommerce.Service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.springframework.security.authorization.AuthorityReactiveAuthorizationManager.hasRole;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    @Autowired
    private final UserService userService;
    @Autowired
    private UserContext userContext;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/get/{id}")
    public ResponseEntity<?> getUserByid(@PathVariable long id){
        try{
            User foundUser = userService.getUserById(id);
            return ResponseEntity.ok(foundUser);
        } catch (UserNotFoundException userNotFoundException) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(userNotFoundException.getMessage());
        } catch (InvalidCredentials invalidCredentials) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(invalidCredentials.getMessage());
        } catch (RuntimeException runtimeException) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong "+ runtimeException.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<?> getAllUsers() {
        System.out.println("Reached get all users");
        try {
            return ResponseEntity.ok(userService.getAllUsers());
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Something went wrong: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @DeleteMapping("/delete/user")
   public ResponseEntity<?> deleteUser(){

        Long userId = userContext.getUserId();

        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        userRepository.deleteById(userId);
        return ResponseEntity.ok("User deleted successfully");
    }


//    public ResponseEntity<?> updateUser(@Valid  @RequestBody User user){
//
//    }
}