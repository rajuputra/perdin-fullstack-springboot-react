package com.dermawan.Perdin.controller;

import com.dermawan.Perdin.dto.ForgotPasswordRequest;
import com.dermawan.Perdin.dto.JwtResponse;
import com.dermawan.Perdin.dto.LoginRequest;
import com.dermawan.Perdin.entity.User;
import com.dermawan.Perdin.repository.UserRepository;
import com.dermawan.Perdin.security.JwtUtils;
import com.dermawan.Perdin.security.UserDetailsImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    // fitur Forgot Password
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {

        // Proses autentikasi: Spring Security akan memanggil UserDetailsServiceImpl
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        // Jika berhasil, set ke Context Security
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Generate Token
        String jwt = jwtUtils.generateJwtToken(authentication);

        // Ambil data user
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        // Ambil string role
        String role = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_USER");

        // Return data dalam format JSON
        return ResponseEntity.ok(new JwtResponse(jwt,
                userDetails.getId(),
                userDetails.getUsername(),
                role));
    }

     //Endpoint untuk fitur "Lupa Password"
     //gunakan sistem "Reset ke Default Password"
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {

        // 1. Cari user berdasarkan username
        Optional<User> userOptional = userRepository.findByUsername(request.getUsername());

        // 2. Jika tidak ketemu, lempar error
        if (userOptional.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username tidak ditemukan di sistem."));
        }

        User user = userOptional.get();

        // 3. Buat password sementara/default
        String temporaryPassword = "Password123!";

        // 4. Enkripsi dan simpan ke database
        user.setPassword(passwordEncoder.encode(temporaryPassword));
        userRepository.save(user);

        // 5. Kembalikan response
        // Berupa password, agar bisa ditampilkan difrontend
        return ResponseEntity.ok(Map.of(
                "message", "Password berhasil di-reset.",
                "info", "Silakan login menggunakan password sementara: " + temporaryPassword + " (Segera hubungi Admin untuk mengubahnya)"
        ));
    }

     // Endpoint untuk fitur Logout

    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser() {
        // Membersihkan Security Context Spring untuk request ini (Best Practice)
        SecurityContextHolder.clearContext();

        return ResponseEntity.ok(Map.of(
                "message", "Logout berhasil. Sesi telah diakhiri."
        ));
    }
}
