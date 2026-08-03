package com.pos.system.serviceImp;

import com.pos.system.config.JwtProvider;
import com.pos.system.domain.UserRole;
import com.pos.system.exceptions.UserException;
import com.pos.system.mapper.UserMapper;
import com.pos.system.modal.Branch;
import com.pos.system.modal.Store;
import com.pos.system.modal.User;
import com.pos.system.payload.dto.UserDto;
import com.pos.system.payload.response.AuthResponse;
import com.pos.system.repository.BranchRepository;
import com.pos.system.repository.StoreRepository;
import com.pos.system.repository.UserRepository;
import com.pos.system.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;


@Service
@RequiredArgsConstructor
public class AuthServiceImp implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private  final CustomUserImp customUserImp;
    private final BranchRepository branchRepository;
    private final StoreRepository storeRepository;

    @Override
    public AuthResponse signup(UserDto userDto) throws UserException {
        User user = userRepository.findByEmail(userDto.getEmail());
        if(user != null){
            throw new UserException("Email id already registered !");
        }

        if(userDto.getRole().equals(UserRole.ROLE_ADMIN)){
            throw  new UserException("Role admin is not allowed !");
        }

        User newUser = new User();
        newUser.setEmail(userDto.getEmail());
        newUser.setPassword(passwordEncoder.encode(userDto.getPassword()));
        newUser.setRole(userDto.getRole());
        newUser.setFullName(userDto.getFullName());
        newUser.setPhone(userDto.getPhone());
        newUser.setLastLogin(LocalDateTime.now());
        newUser.setCreatedAt(LocalDateTime.now());
        newUser.setUpdatedAt(LocalDateTime.now());

        Branch branch = branchRepository.findById(userDto.getBranchId())
                .orElseThrow(() -> new UserException("Branch not found"));

        Store store = storeRepository.findById(userDto.getStoreId())
                .orElseThrow(() -> new UserException("Store not found"));

        newUser.setBranch(branch);
        newUser.setStore(store);
        User savedUser = userRepository.save(newUser);

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(userDto.getEmail(), userDto.getPassword());

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = jwtProvider.generatedToken(authentication);
        AuthResponse authResponse = new AuthResponse();
        authResponse.setJwt(jwt);
        authResponse.setMessage("Registered Successfully");
        authResponse.setUser(UserMapper.toDTO(savedUser));

        return authResponse;
    }

    @Override
    public AuthResponse login(UserDto userDto) throws UserException {
        String email = userDto.getEmail();
        String password = userDto.getPassword();
        Authentication authentication = authenticate(email, password);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        String role = authorities.iterator().next().getAuthority();
        String jwt = jwtProvider.generatedToken(authentication);

        User user = userRepository.findByEmail(email);

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        AuthResponse authResponse = new AuthResponse();
        authResponse.setJwt(jwt);
        authResponse.setMessage("Login Successfully");
        authResponse.setUser(UserMapper.toDTO(user));

        return authResponse;
    }

    private Authentication authenticate(String email, String password) throws UserException {

        UserDetails userDetails = customUserImp.loadUserByUsername(email);

        if(userDetails == null){
            throw new UserException("email id doesn't exists" +email);
        }

        if(!passwordEncoder.matches(password, userDetails.getPassword())){
            throw  new UserException("password doesn't match");

        }

        return new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
    }
}
