package com.example.course_management_api.service;

import com.example.course_management_api.repository.UserRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.course_management_api.entity.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    @Autowired
    UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Transactional
    public User save(User user){
        validate(user);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public User findById(Long id){
       return userRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("user not found"));

    }

    public User findByUserName(String username){
        return userRepository.findByUsername(username).orElseThrow(()-> new RuntimeException("user does not exist"));
    }

    public User findByEmail(String email){
        return userRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("user not found"));
    }

    @Transactional
    public List<User> saveAll(List<User> users){
        if (users == null || users.isEmpty()){
            throw new IllegalArgumentException("Input cannot be null");
        }

        List<String> newUsers = users.stream()
                .map(User::getUsername)
                .toList();

        List<String> existingUsernames = newUsers.stream()
                .filter(userRepository::existsByUsername)
                .toList();

        if(!existingUsernames.isEmpty()){
            throw new EntityExistsException("These Usernames already exist: " + existingUsernames);
        }

        List<User> savedUsers =  userRepository.saveAll(users);

        savedUsers.forEach(user -> System.out.println("Usernames: "+user.getUsername() + "Id: " + user.getId()));

        return savedUsers;
    }

    @Transactional
    public void deleteById(long id){
        User user = findById(id);
        userRepository.delete(user);
        System.out.println("User deleted");
    }

    @Transactional
    public void delete(User user){
        userRepository.delete(user);
        System.out.println("User deleted");
    }

    @Transactional
    public User update(User user, long id){
        User existingUser = findById(id);
        if (user.getUsername() != null) {
            existingUser.setUsername(user.getUsername());
        }
        if (user.getName() != null){
            existingUser.setName(user.getName());
        }
        if (user.getEmail() != null){
            existingUser.setEmail(user.getEmail());
        }
        return existingUser;
    }

    //TO DO: add password update logic later

    public void validate(User user){
        if (user == null){
            throw new IllegalArgumentException("User can't be null");
        }
        if (userRepository.existsByUsername(user.getUsername())){
            throw new EntityExistsException("User already exists");
        }
        if (userRepository.existsById(user.getId())){
            throw new EntityExistsException("User already exists");
        }

        if (userRepository.existsByEmail(user.getEmail())){
            throw new EntityExistsException("User already exists");
        }

    }



}
