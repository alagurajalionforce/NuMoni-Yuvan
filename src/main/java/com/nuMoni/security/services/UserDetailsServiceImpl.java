package com.nuMoni.security.services;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


import com.nuMoni.model.User;
import com.nuMoni.dao.UserRepository;

import java.util.Optional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService   {

	@Autowired
	UserRepository userRepository;


	public UserDetails loadUserByUsernameAndUserType(String username, String userType) {
		System.out.println("username====="+username);
		System.out.println("userType====="+userType);
		Optional<User> user = userRepository.findByUserNameAndUserType(username, userType);
		if(user.isPresent()){
			return UserDetailsImpl.build(user.get());
		}else {
			throw new UsernameNotFoundException("User not found with username: " + username + " and type: " + userType);
		}
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Optional<User> user = userRepository.findByUserName(username);
		if(user.isPresent()){
			return UserDetailsImpl.build(user.get());
		}else {
			throw new UsernameNotFoundException("User not found with username: " + username  );
		}
	}


}
