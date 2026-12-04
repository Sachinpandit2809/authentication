
package com.example.authentication.services;

import com.example.authentication.dto.AuthResponse;
import com.example.authentication.dto.LoginRequest;
import com.example.authentication.dto.SignupRequest;
import com.example.authentication.entity.User;
import com.example.authentication.repository.UserRepository;
import com.example.authentication.security.JwtService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse signup(SignupRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        String encodedPassword =
                passwordEncoder.encode(request.getPassword());

        User user = new User(
                
                request.getName(),
                request.getEmail(),
                encodedPassword
        );

        User savedUser = userRepository.save(user);

        return new AuthResponse(
                "Signup successful",
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                null
        );
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password")
                );

        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        if (!passwordMatches) {
            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail());

        return new AuthResponse(
                "Login successful",
                user.getId(),
                user.getName(),
                user.getEmail(),
                token
        );
    }
}

// package com.test.learning_backend.services;

// import com.test.learning_backend.dto.AuthResponse;
// import com.test.learning_backend.dto.LoginRequest;
// import com.test.learning_backend.dto.SignupRequest;
// import com.test.learning_backend.entity.User;
// import com.test.learning_backend.repository.UserRepository;
// import com.test.learning_backend.security.JwtService;

// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.stereotype.Service;

// @Service
// public class AuthService {

//     private final UserRepository userRepository;
//     private final PasswordEncoder passwordEncoder;
//     private final JwtService jwtService;

//    public AuthService(
//         UserRepository userRepository,
//         PasswordEncoder passwordEncoder,
//         JwtService jwtService
// ) {
//     this.userRepository = userRepository;
//     this.passwordEncoder = passwordEncoder;
//     this.jwtService = jwtService;
// }

//     public AuthResponse signup(SignupRequest request) {

//         if (userRepository.existsByEmail(request.getEmail())) {

//             throw new RuntimeException(
//                     "Email already registered"
//             );
//         }

//         String encodedPassword =
//                 passwordEncoder.encode(request.getPassword());

//         User user = new User(
//                 request.getName(),
//                 request.getEmail(),
//                 encodedPassword
//         );

//         User savedUser = userRepository.save(user);

//        return new AuthResponse(
//         "Signup successful",
//         savedUser.getId(),
//         savedUser.getName(),
//         savedUser.getEmail(),
//         null
// );
//     }

//     public AuthResponse login(LoginRequest request) {

//         User user = userRepository
//                 .findByEmail(request.getEmail())
//                 .orElseThrow(() ->
//                         new RuntimeException(
//                                 "Invalid email or password"
//                         )
//                 );

//         boolean passwordMatches =
//                 passwordEncoder.matches(
//                         request.getPassword(),
//                         user.getPassword()
//                 );

//         if (!passwordMatches) {

//             throw new RuntimeException(
//                     "Invalid email or password"
//             );
//         }

//        String token = jwtService.generateToken(user.getEmail());

// return new AuthResponse(
//         "Login successful",
//         user.getId(),
//         user.getName(),
//         user.getEmail(),
//         token
// );
//     }



// }