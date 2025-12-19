package com.nadiabader.user_product_api;

import com.nadiabader.user_product_api.client.NotificationClient;
import com.nadiabader.user_product_api.dto.UserRequestDTO;
import com.nadiabader.user_product_api.exception.UserNotFoundException;
import com.nadiabader.user_product_api.exception.WrongPasswordException;
import com.nadiabader.user_product_api.model.Role;
import com.nadiabader.user_product_api.model.User;
import com.nadiabader.user_product_api.repository.AuthorityRepository;
import com.nadiabader.user_product_api.repository.RoleRepository;
import com.nadiabader.user_product_api.repository.UserRepository;
import com.nadiabader.user_product_api.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UseServiceTest {

	@Mock
	UserRepository userRepository;
	@Mock
	AuthorityRepository authorityRepository;
	@Mock
	BCryptPasswordEncoder bCryptPasswordEncoder;
	@Mock
	RoleRepository roleRepository;
	UserService userService;


	@BeforeEach
	void setUp() {
		userService = new UserService(userRepository, bCryptPasswordEncoder, authorityRepository, roleRepository);
	}

	@DisplayName("Test UserService.getById(): Happy path")
	@Test
	void testGetByIdHappyPath(){
		int userId = 1;
		User mockUser = new User();
		mockUser.setId(userId);
		mockUser.setUsername("Nadia");
		when(userRepository.findById(1)).thenReturn(Optional.of(mockUser));
		User result = userService.getUserById(userId);

		assertNotNull(result);
		assertEquals("Nadia", result.getUsername());
	}
	@DisplayName("Test UserService.getById(): Throw exception")
	@Test
	void testGetByIdThrowException(){
		int wrongId = 99;

		when(userRepository.findById(wrongId)).thenReturn(Optional.empty());
		assertThrows(UserNotFoundException.class, () -> userService.getUserById(wrongId));
	}


	@DisplayName("Test UserService.createUser(): Happy path")
	@Test
	void testCreateUserHappyPath(){

		UserRequestDTO requestDTO = new UserRequestDTO();
		requestDTO.setEmail("Nadiabader0446@gmail.com");
		requestDTO.setPassword("password123");
		requestDTO.setUsername("nadiabader");
		requestDTO.setRole("USER");
		Role mockRole = new Role();
		mockRole.setName("USER");

		when(bCryptPasswordEncoder.encode(requestDTO.getPassword())).thenReturn("HashedPassword");
		when(roleRepository.findById(requestDTO.getRole())).thenReturn(Optional.of(mockRole));
		when(userRepository.save(Mockito.any(User.class))).thenReturn(new User());
		assertNotNull(userService.createUser(requestDTO));
	}

	@DisplayName("Test UserService.createUser(): Exception path")
	@Test
	void testCreateUserExceptionPath(){

		UserRequestDTO requestDTO = new UserRequestDTO();
		requestDTO.setEmail("Nadiabader0446@gmail.com");
		requestDTO.setPassword("password123");
		requestDTO.setUsername("nadiabader");
		requestDTO.setRole("INVALID_ROLE");

		when(bCryptPasswordEncoder.encode(requestDTO.getPassword())).thenReturn("HashedPassword");
		when(roleRepository.findById(requestDTO.getRole())).thenReturn(Optional.empty());
		//when(userRepository.save(Mockito.any(User.class))).thenReturn(new User());
		assertThrows(Exception.class, () -> userService.createUser(requestDTO));
	}

	@DisplayName("Test UserService.getByUsername(): Happy path")
	@Test
	void testGetByUsernameHappyPath(){
		String username = "Nadia";
		User mockUser = new User();
		mockUser.setUsername(username);
		when(userRepository.findByUsername(username)).thenReturn(Optional.of(mockUser));
		User result = userService.getByUsername(username);
		assertNotNull(result);
		assertEquals(username, result.getUsername());

	}

	@DisplayName("Test UserService.getByUsername(): Exception path")
	@Test
	void testGetByUsernameExceptionPath(){
		String username = "Nadia";
		when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
		assertThrows(UserNotFoundException.class, () -> userService.getByUsername(username));
	}

	@DisplayName("Test UserService.getByEmail(): Happy path")
	@Test
	void testGetByEmailHappyPath(){
		String email = "nadiabader0446@gmail.com";
		User mockUser = new User();
		mockUser.setEmail(email);
		when(userRepository.findByEmail(email)).thenReturn(Optional.of(mockUser));
		User result = userService.getByEmail(email);
		assertNotNull(result);
		assertEquals(email, result.getEmail());

	}

	@DisplayName("Test UserService.getByEmail(): Exception path")
	@Test
	void testGetByEmailExceptionPath(){
		String email = "Nadia@gmail.com";
		when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
		assertThrows(UserNotFoundException.class, () -> userService.getByEmail(email));
	}


	@DisplayName("Test UserService.checkCredentials(): Happy path")
	@Test
	public void testCheckCredentials(){
		String username = "nadiabader";
		String password = "password123";
		User mockUser = new User();
		mockUser.setUsername(username);
		mockUser.setPassword(password);
		when(userRepository.findByUsername(username)).thenReturn(Optional.of(mockUser));
		when(bCryptPasswordEncoder.matches(password, mockUser.getPassword())).thenReturn(true);
		assertTrue(userService.checkCredentials(username, password));
	}

	@DisplayName("Test UserService.checkCredentials(): UserNotFound path")
	@Test
	public void testCheckCredentialsUserNotFound(){
		String username = "nadiabader";
		String password = "password123";
		when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
		assertThrows(UserNotFoundException.class, () -> userService.checkCredentials(username, password));
	}

	@DisplayName("Test UserService.checkCredentials(): WrongPassword path")
	@Test
	public void testCheckCredentialsWrongPassword(){
		String username = "nadiabader";
		String password = "password123";
		User mockUser = new User();
		mockUser.setUsername(username);
		mockUser.setPassword(password);
		when(userRepository.findByUsername(username)).thenReturn(Optional.of(mockUser));
		when(bCryptPasswordEncoder.matches("wrongPassword", mockUser.getPassword())).thenReturn(false);
		assertThrows(WrongPasswordException.class, () -> userService.checkCredentials(username, "wrongPassword"));
	}



	@DisplayName("Test UserService.deleteById()")
	@Test
	public void testDeleteById(){
		User user = new User();
		user.setId(1);
		user.setEmail("nadiabader0446@gmail.com");
		user.setUsername("Nadia");
		user.setPassword("Password123");
		when(userRepository.findById(1)).thenReturn(Optional.of(user)).thenReturn(Optional.empty());
		assertEquals("User Deleted Successfully", userService.deleteById(1));
		assertThrows(UserNotFoundException.class, () -> {userService.deleteById(1);});
		verify(userRepository, times(1)).delete(user);

	}

	@DisplayName("Test UserService.getAll()")
	@Test
	public void testGetAll(){
		List<User> users = new ArrayList<>();
		User user1 = new User();
		user1.setUsername("Nadia");
		User user2 = new User();
		user1.setUsername("Ataya");
		User user3 = new User();
		user1.setUsername("Leen");
		User user4 = new User();
		user1.setUsername("Adam");
		users.add(user1);
		users.add(user2);
		users.add(user3);
		users.add(user4);

		Page<User> mockPage = new PageImpl<>(users);
		when(userRepository.findAll(any(Pageable.class))).thenReturn(mockPage);
		List<User> result = userService.getAll();
		assertNotNull(result);
		assertEquals(4, result.size());
	}


}
