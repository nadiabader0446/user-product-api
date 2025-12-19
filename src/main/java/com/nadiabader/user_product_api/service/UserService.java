package com.nadiabader.user_product_api.service;

import com.nadiabader.user_product_api.client.NotificationClient;
import com.nadiabader.user_product_api.dto.UserRequestDTO;
import com.nadiabader.user_product_api.dto.UserResponseDTO;
import com.nadiabader.user_product_api.exception.UserNotFoundException;
import com.nadiabader.user_product_api.exception.WrongPasswordException;
import com.nadiabader.user_product_api.logging.LogCtx;
import com.nadiabader.user_product_api.model.Role;
import com.nadiabader.user_product_api.model.User;
import com.nadiabader.user_product_api.repository.AuthorityRepository;
import com.nadiabader.user_product_api.repository.RoleRepository;
import com.nadiabader.user_product_api.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    UserRepository userRepository;
    BCryptPasswordEncoder bCryptPasswordEncoder;
    AuthorityRepository authorityRepository;
    RoleRepository roleRepository;


    //private static final Logger log = LoggerFactory.getLogger(UserService.class);

    public UserService(UserRepository userRepository, BCryptPasswordEncoder bCryptPasswordEncoder, AuthorityRepository authorityRepository, RoleRepository roleRepository){
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.authorityRepository = authorityRepository;
        this.roleRepository = roleRepository;
    }

    public User getByUsername(String username){
        Optional<User> result = userRepository.findByUsername(username);
        if (result.isEmpty())
            throw new UserNotFoundException("User with username: " + username + " not found");
        User user = result.get();
        return user;
    }

    public User getByEmail(String email){
        Optional<User> result = userRepository.findByEmail(email);
        if (result.isEmpty())
            throw new UserNotFoundException("User with email: " + email + " not found");
        User user = result.get();
        return user;
    }



    public List<User> getAll(){

        Pageable pageable = PageRequest.of(1, 2, Sort.by(Sort.Direction.ASC, "username"));

        return userRepository
                .findAll(pageable)
                .stream()
                //.map(user -> UserResponseDTO.fromModel(user))
                .toList();
    }

    public User getUserById(int id){
        try {
            Optional<User> result = userRepository.findById(id);
            User user = null;
            if (result.isEmpty())
                throw new UserNotFoundException("User Not Found with ID: " + id);
            user = result.get();
            return user;
        }catch (UserNotFoundException ex){
            throw ex;
        }
    }
    @Transactional
    public User createUser(UserRequestDTO userRequestDTO){

        try {
            User user = userRequestDTO.toModel();
            user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
            String roleName = (userRequestDTO.getRole() != null && !userRequestDTO.getRole().isBlank()) ? userRequestDTO.getRole() : "USER";
            Role role = roleRepository.findById(roleName).orElseThrow(() -> new IllegalStateException("Role not found: " + roleName));
            user.setRole(role);
            userRepository.save(user);
            return user;
        }catch (Exception e){
            throw e;
        }
    }

    @Transactional
    public String deleteById(int id){
        try {
            Optional<User> result = userRepository.findById(id);
            User user = null;
            if (result.isEmpty())
                throw new UserNotFoundException("User Not Found with ID: " + id);
            user = result.get();

            userRepository.delete(user);
            return "User Deleted Successfully";
        }catch (UserNotFoundException ex){
            throw ex;
        }
    }
    @Transactional
    public User updateUser(int id, UserRequestDTO userRequestDTO){
        Optional<User> result = userRepository.findById(id);
        User user = null;
        if (result.isEmpty())
            throw new UserNotFoundException("User Not Found with ID: " + id);
        user = result.get();

        if (!bCryptPasswordEncoder.matches(userRequestDTO.getPassword(), user.getPassword())){
            throw new WrongPasswordException("Invalid Password");
        }

        if (userRequestDTO.getUsername() != null)
            user.setUsername(userRequestDTO.getUsername());
        if (userRequestDTO.getEmail() != null)
            user.setEmail(userRequestDTO.getEmail());


        return user;

    }

    public boolean checkCredentials(String username, String password){

        try {
        Optional<User> result = userRepository.findByUsername(username);
        if (result.isEmpty())
            throw new UserNotFoundException("User Not Found with Username: " + username);
        User user = result.get();
        if (!bCryptPasswordEncoder.matches(password, user.getPassword()))
            throw new WrongPasswordException("Invalid Password");

        return true;
        } catch (UserNotFoundException | WrongPasswordException ex) {
            throw ex;
        }
    }

//    public List<String> getAuthoritiesForUser(int userId) {
//        User u = userRepository.findById(userId)
//                .orElseThrow(() -> new UserNotFoundException("User Not Found with ID: " + userId));
//        return authorityRepository.findByRole_Name(u.getRole().getName())
//                .stream()
//                .map(a -> a.getId().getAuthority())
//                .toList();
//    }

    /*public String getRoleByUsername(String username) {
        try {
            String roleName = userRepository.findByUsername(username)
                    .orElseThrow(() -> new UserNotFoundException("User not found"))
                    .getRole()
                    .getName();
            return roleName;
        }catch (UserNotFoundException ex) {
            throw ex;
        }
    }*/

    public List<String> getAuthoritiesByRole(String roleName) {
        try {
            List<String> list = authorityRepository.findByRole_Name(roleName)
                    .stream()
                    .map(a -> a.getId().getAuthority())
                    .toList();
            return list;
        } catch (Exception e) {
            throw e;
        }
    }

    public boolean checkByUsername(String username){
        return userRepository.existsByUsername(username);
    }

    public boolean checkByEmail(String email){
        return userRepository.existsByEmail(email);
    }






}
