package ru.edu.orm.service;
import ru.edu.orm.entity.*;
import ru.edu.orm.entity.Module;
import ru.edu.orm.repository.*;
import ru.edu.orm.dto.Dtos;
import ru.edu.orm.dto.Dtos.*;
import java.time.Instant;
import java.util.*;
import static ru.edu.orm.service.Support.*;
import static ru.edu.orm.dto.Dtos.view;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @Transactional
public class UsersService {
    private final UserRepository userRepo;
    private final ProfileRepository profileRepo;
    public UsersService(UserRepository userRepo, ProfileRepository profileRepo) {
        this.userRepo = userRepo;
        this.profileRepo = profileRepo;
    }
    @Transactional(readOnly=true)
    public List<UserView> listUser() { return userRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public UserView getUser(Long id) { return view(require(userRepo, id, "User")); }
    public void deleteUser(Long id) { require(userRepo, id, "User"); userRepo.deleteById(id); userRepo.flush(); }
    public UserView createUser(UserInput input) { User e = new User(); applyUser(e, input); return view(userRepo.saveAndFlush(e)); }
    public UserView updateUser(Long id, UserInput input) { User e = require(userRepo, id, "User"); applyUser(e, input); return view(userRepo.saveAndFlush(e)); }
    private void applyUser(User e, UserInput input) {
        e.setName(input.name());
        e.setEmail(input.email().trim().toLowerCase(Locale.ROOT));
        if (e.getId() != null && e.getRole() != input.role()) throw ApiException.invalid("Role cannot be changed");
        e.setRole(input.role());
    }
    @Transactional(readOnly=true)
    public List<ProfileView> listProfile() { return profileRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public ProfileView getProfile(Long id) { return view(require(profileRepo, id, "Profile")); }
    public void deleteProfile(Long id) { require(profileRepo, id, "Profile"); profileRepo.deleteById(id); profileRepo.flush(); }
    @Transactional(readOnly=true)
    public List<ProfileView> listProfileByUser(Long id) { return profileRepo.findByUserId(id).stream().map(Dtos::view).toList(); }
    public ProfileView createProfile(ProfileInput input) { Profile e = new Profile(); applyProfile(e, input); if (e.getUser().getProfile() != null) throw ApiException.conflict("Profile already exists"); e.getUser().setProfile(e); return view(profileRepo.saveAndFlush(e)); }
    public ProfileView updateProfile(Long id, ProfileInput input) { Profile e = require(profileRepo, id, "Profile"); applyProfile(e, input); return view(profileRepo.saveAndFlush(e)); }
    private void applyProfile(Profile e, ProfileInput input) {
        if (e.getId() != null) same(e.getUser().getId(), input.userId());
        e.setUser(require(userRepo, input.userId(), "User"));
        e.setBio(input.bio());
        e.setAvatarUrl(input.avatarUrl());
    }
}
