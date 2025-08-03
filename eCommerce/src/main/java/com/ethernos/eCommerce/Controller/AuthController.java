package com.ethernos.eCommerce.Controller;

import com.ethernos.eCommerce.DTO.AuthRequest;
import com.ethernos.eCommerce.DTO.LoginResponse;
import com.ethernos.eCommerce.Exceptions.InvalidCredentials;
import com.ethernos.eCommerce.Exceptions.UserAlreadyExists;
import com.ethernos.eCommerce.Exceptions.UserNotFoundException;
import com.ethernos.eCommerce.Models.Role;
import com.ethernos.eCommerce.Models.User;
import com.ethernos.eCommerce.Repository.UserRepository;
import com.ethernos.eCommerce.Service.AuthService;
import com.ethernos.eCommerce.Service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
 @Autowired
    private final UserService userService;
 @Autowired
  private  final UserRepository userRepository;

 @Autowired
 private final AuthService authService;

    @Autowired
    private final PasswordEncoder passwordEncoder;
   @Autowired
   private final AuthenticationManager authenticationManager;







    @PostMapping("/signup")
    public ResponseEntity<?> saveUser(@Valid @RequestBody User user) {
        try {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
//            user.setRole(Role.valueOf("USER"));
            if(user.getRole() == null){
                user.setRole(Role.valueOf("USER"));
            }
            User createdUser = userService.createUser(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
        } catch (InvalidCredentials invalidCredentials) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid credentials: " + invalidCredentials.getMessage());
        } catch (UserAlreadyExists userAlreadyExists) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(userAlreadyExists.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error: " + e.getMessage());
        }
    }


    @PostMapping("/login")
    public ResponseEntity<?> getToken ( @RequestBody AuthRequest authRequest) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword())
            );
            System.out.println("inside getTOken");

            if (auth.isAuthenticated()) {
                System.out.println("inside getTOken");
                Optional<User> user = userRepository.findByEmail(authRequest.getEmail());

                System.out.println("found user "+  user);
                if (user.isPresent()) {
                    User ecomUser = user.get();
                    String token = authService.generateToken(ecomUser.getEmail());
                    LoginResponse response = new LoginResponse(token, ecomUser.getEmail(), ecomUser.getId(),ecomUser.getRole().name());
                    System.out.println(response);
                    return ResponseEntity.ok(response);
                }
                else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Invalid credentails");
                }
            }

        } catch (Exception e) {
            e.printStackTrace(); // Add this
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong: " + e.getMessage());
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
    }












}
