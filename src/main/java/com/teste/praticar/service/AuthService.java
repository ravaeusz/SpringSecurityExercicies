package com.teste.praticar.service;

import com.teste.praticar.entity.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.teste.praticar.repository.LoginRepository;

@Service
public class AuthService implements UserDetailsService {

    private final LoginRepository repository;

    public AuthService(LoginRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
       return repository.findByEmail(username).orElseThrow();
    }

    public User register(User user){
        return repository.save(user);
    }
}
