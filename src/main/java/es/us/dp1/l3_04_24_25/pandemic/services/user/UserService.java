/*
 * Copyright 2002-2013 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package es.us.dp1.l3_04_24_25.pandemic.services.user;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.AccessDeniedException;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.BadRequestException;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.social.FriendRequest;
import es.us.dp1.l3_04_24_25.pandemic.model.statistic.AchievementDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Statistics;
import es.us.dp1.l3_04_24_25.pandemic.model.user.UserDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.social.FriendRequestRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.statistic.StatisticsRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.user.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

	private final UserRepository userRepository;
    private final AuthoritiesService authoritiesService;
    private final PasswordEncoder passwordEncoder;
    private final StatisticsRepository statisticsRepository;
    private final GameRepository gameRepository;
    private final FriendRequestRepository friendRequestRepository;
	@Autowired
	public UserService(UserRepository userRepository, AuthoritiesService authoritiesService,
                       PasswordEncoder passwordEncoder, StatisticsRepository statisticsRepository,
                       GameRepository gameRepository, FriendRequestRepository friendRequestRepository) {
		this.userRepository = userRepository;
        this.authoritiesService = authoritiesService;
        this.passwordEncoder = passwordEncoder;
        this.statisticsRepository = statisticsRepository;
        this.gameRepository = gameRepository;
        this.friendRequestRepository = friendRequestRepository;
	}

    public Optional<User> findById(Integer userId) { return userRepository.findById(userId); }

    @Transactional(readOnly = true)
    public List<User> searchUsersByName(String name, Integer userId) {
        return userRepository.findUsersByName(name, userId);
    }
    @Transactional
    public void removeFriend(Integer userId, Integer friendId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        User friend = userRepository.findById(friendId).orElseThrow(() -> new ResourceNotFoundException("User", "id", friendId));
       if(!user.equals(findCurrentUser())) {
              throw new AccessDeniedException("You can only remove friends from your own account");
         }
       if(user.equals(findCurrentUser()) && !user.getFriends().contains(friend)) {
              throw new BadRequestException( "The user with id "+userId+" is not friend of the user with id "+friendId);
         }
       user.removeFriend(friend);
       friend.removeFriend(user);
       userRepository.save(user);
       userRepository.save(friend);
    }

	@Transactional
	public User saveUser(User user) throws DataAccessException {
        if (user.getId() != null) { // Si el usuario ya existe en la base de datos
            User existingUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", user.getId()));

            // Solo cifra la contraseña si se ha cambiado
            if (!user.getPassword().equals(existingUser.getPassword())) {
                user.setPassword(passwordEncoder.encode(user.getPassword()));
            } else {
                user.setPassword(existingUser.getPassword()); // Mantén la contraseña existente
            }
        } else { // Nuevo usuario
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        // Verifica autoridad (admin o player)
        if (user.getAuthority().getAuthority().equals("ADMIN")) {
            user.setAuthority(authoritiesService.findById(1).get());
        } else {
            user.setAuthority(authoritiesService.findById(2).get());
        }
        if(user.getStatistics() == null && user.getAuthority().getAuthority().equals("PLAYER")) {
            Statistics statistics = new Statistics();
            statisticsRepository.save(statistics);
            user.setStatistics(statistics);
        }
        if(user.getHasSeenNewAchievement()==null){
            user.setHasSeenNewAchievement(true);
        }
        return userRepository.save(user);
	}
    @Transactional
    public User saveUserForGame(User user){
        return userRepository.save(user);
    }
	@Transactional(readOnly = true)
	public User findUser(String username) {
		return userRepository.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
	}

	@Transactional(readOnly = true)
	public UserDTO findUser(Integer id) {
		return userRepository.findById(id).map(this::mapUserToUserDTO).orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
	}
    @Transactional(readOnly = true)
    public User findUserNotDTO(Integer id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

	@Transactional(readOnly = true)
	public User findCurrentUser() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null)
			throw new ResourceNotFoundException("Nobody authenticated!");
		else
			return userRepository.findByUsername(auth.getName())
					.orElseThrow(() -> new ResourceNotFoundException("User", "Username", auth.getName()));
	}

	public Boolean existsUser(String username) {
		return userRepository.existsByUsername(username);
	}

	@Transactional(readOnly = true)
	public Page<UserDTO> findAll(int page, int size) {
        return userRepository.findAll(PageRequest.of(page, size)).map(this::mapUserToUserDTO);
	}

	public Page<UserDTO> findAllByAuthority(String auth, int page, int size) {
        return userRepository.findAllByAuthority(auth, PageRequest.of(page, size)).map(this::mapUserToUserDTO);
	}

    @Transactional
    public UserDTO updateUser(@Valid User user, Integer idToUpdate, Principal principal) {
        User toUpdate = userRepository.findById(idToUpdate)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", idToUpdate));
        if(findUser(principal.getName()).getAuthority().getAuthority().equals("ADMIN") || findUser(principal.getName()).getId().equals(idToUpdate)) {
            if (!passwordEncoder.matches(user.getPassword(), toUpdate.getPassword())) {
                toUpdate.setPassword(passwordEncoder.encode(user.getPassword()));
            }

            if (userRepository.findByUsername(user.getUsername()).isEmpty() ) {
                toUpdate.setUsername(user.getUsername());
            }
            else {
                throw new BadRequestException("The username is already in use");
            }
            userRepository.save(toUpdate);
            return mapUserToUserDTO(toUpdate);
        }
        else {
            throw new AccessDeniedException("You can only update your own account or need to be an admin");
        }
    }

    @Transactional
    public void deleteUser(Integer id, Principal principal) {
        User currentUser = findUser(principal.getName());
        if (currentUser.getAuthority().getAuthority().equals("ADMIN") || currentUser.getId().equals(id)) {
            User toDelete = findUserNotDTO(id);
            removeUserFromGames(toDelete);
            removeUserCharacters(toDelete);
            removeUserFriends(toDelete);
            removeUserFriendRequests(toDelete);
            userRepository.delete(toDelete);
        } else {
            throw new AccessDeniedException("You can only delete your own account or need to be an admin");
        }
    }

    private void removeUserFromGames(User user) {
        List<Game> games = gameRepository.findByMatchContains(user);
        for (Game game : games) {
            game.getMatch().remove(user);
            gameRepository.save(game);
        }
    }

    private void removeUserCharacters(User user) {
        for (Character character : new ArrayList<>(user.getCharacters())) {
            character.setUser(null);
            user.getCharacters().remove(character);
        }
    }

    private void removeUserFriends(User user) {
        List<User> friendsCopy = new ArrayList<>(user.getFriends());
        for (User friend : friendsCopy) {
            friend.getFriends().remove(user);
            user.getFriends().remove(friend);
        }
    }

    private void removeUserFriendRequests(User user) {
        for (FriendRequest friendRequest : new ArrayList<>(user.getReceivedFriendRequests())) {
            friendRequest.setSender(null);
            friendRequest.setReceiver(null);
            user.getReceivedFriendRequests().remove(friendRequest);
            friendRequestRepository.delete(friendRequest);
        }
        for (FriendRequest friendRequest : new ArrayList<>(user.getSentFriendRequests())) {
            friendRequest.setSender(null);
            friendRequest.setReceiver(null);
            user.getSentFriendRequests().remove(friendRequest);
            friendRequestRepository.delete(friendRequest);
        }
    }
    @Transactional(readOnly = true)
    public List<UserDTO> findTopTenWinners() {
        return userRepository.findAllOrderByWinMatchesAverageDesc().stream().limit(10)
            .map(this::mapUserToUserDTO).toList();
    }
    // Metodo para simular el usuario logueado en los tests
    @Transactional
    public void setCurrentUser(User user) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(user.getAuthority().getAuthority());
        UsernamePasswordAuthenticationToken authentication =
            new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword(), Collections.singletonList(authority));
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }
    @Transactional
    public void setSeenAchievement(User user) {
        user.setHasSeenNewAchievement(true);
        userRepository.save(user);
    }
    public UserDTO mapUserToUserDTO(User user) {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(user.getId());
        userDTO.setUsername(user.getUsername());
        userDTO.setAuthority(user.getAuthority().getAuthority());
        userDTO.setStatistics(user.getStatistics());
        userDTO.setProfileImage(user.getProfilePictureUrl());
        userDTO.setHasSeenNewAchievement(user.getHasSeenNewAchievement());
        userDTO.setAchievements(user.getAchievements().stream().map(achievement -> {
            AchievementDTO achievementDTO = new AchievementDTO();
            achievementDTO.setName(achievement.getName());
            achievementDTO.setDescription(achievement.getActualDescription());
            achievementDTO.setBadgeImage(achievement.getBadgeImage());
            return achievementDTO;
        }).toList());
        return userDTO;
    }
}
