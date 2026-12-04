package com.alumniconnect.service;

import com.alumniconnect.dto.ProfileDto;
import com.alumniconnect.dto.UpdateProfileRequest;
import com.alumniconnect.dto.UserSummaryDto;
import com.alumniconnect.entity.*;
import com.alumniconnect.exception.BadRequestException;
import com.alumniconnect.exception.ResourceNotFoundException;
import com.alumniconnect.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final AlumniProfileRepository alumniProfileRepository;
    private final ConnectionRepository connectionRepository;
    private final ConnectionRequestRepository connectionRequestRepository;
    private final Path uploadDir;

    public ProfileService(UserRepository userRepository,
                          StudentProfileRepository studentProfileRepository,
                          AlumniProfileRepository alumniProfileRepository,
                          ConnectionRepository connectionRepository,
                          ConnectionRequestRepository connectionRequestRepository,
                          @Value("${app.storage.upload-dir:uploads/avatars}") String uploadDirPath) {
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.alumniProfileRepository = alumniProfileRepository;
        this.connectionRepository = connectionRepository;
        this.connectionRequestRepository = connectionRequestRepository;
        this.uploadDir = Paths.get(uploadDirPath).toAbsolutePath().normalize();
    }

    @Transactional(readOnly = true)
    public ProfileDto getProfile(Long targetUserId) {
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return buildProfileDto(user);
    }

    @Transactional
    public ProfileDto updateMyProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setFullName(request.getFullName().trim());
        user.setDepartment(request.getDepartment().trim());
        if (request.getGraduationYear() != null) {
            user.setGraduationYear(request.getGraduationYear());
        }
        userRepository.save(user);

        if (user.getRole() == Role.STUDENT) {
            StudentProfile sp = studentProfileRepository.findByUserId(userId)
                    .orElseGet(() -> {
                        StudentProfile p = new StudentProfile();
                        p.setUser(user);
                        return p;
                    });
            sp.setInstitution(trimOrNull(request.getInstitution()));
            sp.setSkills(trimOrNull(request.getSkills()));
            sp.setBio(trimOrNull(request.getBio()));
            sp.setLocation(trimOrNull(request.getLocation()));
            sp.setCurrentAcademicYear(trimOrNull(request.getCurrentAcademicYear()));
            sp.setCourse(trimOrNull(request.getCourse()));
            sp.setTechnicalInterests(trimOrNull(request.getTechnicalInterests()));
            sp.setCareerInterests(trimOrNull(request.getCareerInterests()));
            studentProfileRepository.save(sp);
        } else if (user.getRole() == Role.ALUMNI) {
            AlumniProfile ap = alumniProfileRepository.findByUserId(userId)
                    .orElseGet(() -> {
                        AlumniProfile p = new AlumniProfile();
                        p.setUser(user);
                        return p;
                    });
            ap.setInstitution(trimOrNull(request.getInstitution()));
            ap.setSkills(trimOrNull(request.getSkills()));
            ap.setBio(trimOrNull(request.getBio()));
            ap.setLocation(trimOrNull(request.getLocation()));
            ap.setCurrentCompany(trimOrNull(request.getCurrentCompany()));
            ap.setCurrentDesignation(trimOrNull(request.getCurrentDesignation()));
            ap.setIndustry(trimOrNull(request.getIndustry()));
            ap.setPreviousEmployment(trimOrNull(request.getPreviousEmployment()));
            ap.setProfessionalExperience(trimOrNull(request.getProfessionalExperience()));
            ap.setLinkedinUrl(trimOrNull(request.getLinkedinUrl()));
            ap.setAvailableForMentorship(request.isAvailableForMentorship());
            ap.setMentorshipTopics(trimOrNull(request.getMentorshipTopics()));
            alumniProfileRepository.save(ap);
        }

        return buildProfileDto(user);
    }

    @Transactional
    public ProfileDto updateProfilePicture(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select an image file to upload");
        }
        String originalName = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "avatar.png");
        String ext = "";
        int dot = originalName.lastIndexOf('.');
        if (dot >= 0) {
            ext = originalName.substring(dot).toLowerCase();
        }
        if (!List.of(".png", ".jpg", ".jpeg", ".gif", ".webp").contains(ext)) {
            throw new BadRequestException("Only PNG, JPG, JPEG, GIF, and WEBP images are supported");
        }

        try {
            Files.createDirectories(uploadDir);
            String filename = "user-" + userId + "-" + UUID.randomUUID() + ext;
            Path target = uploadDir.resolve(filename).normalize();
            if (!target.startsWith(uploadDir)) {
                throw new BadRequestException("Invalid file path");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            String pictureUrl = "/api/files/avatars/" + filename;
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            if (user.getRole() == Role.STUDENT) {
                StudentProfile sp = studentProfileRepository.findByUserId(userId)
                        .orElseGet(() -> {
                            StudentProfile p = new StudentProfile();
                            p.setUser(user);
                            return p;
                        });
                sp.setProfilePictureUrl(pictureUrl);
                studentProfileRepository.save(sp);
            } else if (user.getRole() == Role.ALUMNI) {
                AlumniProfile ap = alumniProfileRepository.findByUserId(userId)
                        .orElseGet(() -> {
                            AlumniProfile p = new AlumniProfile();
                            p.setUser(user);
                            return p;
                        });
                ap.setProfilePictureUrl(pictureUrl);
                alumniProfileRepository.save(ap);
            }
            return buildProfileDto(user);
        } catch (IOException e) {
            throw new BadRequestException("Failed to store profile picture: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<UserSummaryDto> searchAlumniDirectory(Long currentUserId,
                                                      String name,
                                                      Integer graduationYear,
                                                      String department,
                                                      String company,
                                                      String skill) {
        List<AlumniProfile> results = alumniProfileRepository.searchAlumni(
                blankToNull(name),
                graduationYear,
                blankToNull(department),
                blankToNull(company),
                blankToNull(skill)
        );
        return results.stream()
                .map(ap -> toUserSummary(ap.getUser(), currentUserId, ap, null))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UserSummaryDto> searchUsers(Long currentUserId, String query) {
        return userRepository.searchActiveUsers(AccountStatus.ACTIVE, currentUserId, blankToNull(query))
                .stream()
                .map(u -> toUserSummary(u, currentUserId))
                .toList();
    }

    public UserSummaryDto toUserSummary(User user, Long currentUserId) {
        AlumniProfile ap = user.getRole() == Role.ALUMNI
                ? alumniProfileRepository.findByUserId(user.getId()).orElse(null)
                : null;
        StudentProfile sp = user.getRole() == Role.STUDENT
                ? studentProfileRepository.findByUserId(user.getId()).orElse(null)
                : null;
        return toUserSummary(user, currentUserId, ap, sp);
    }

    public UserSummaryDto toUserSummary(User user, Long currentUserId, AlumniProfile ap, StudentProfile sp) {
        UserSummaryDto dto = new UserSummaryDto();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setDepartment(user.getDepartment());
        dto.setGraduationYear(user.getGraduationYear());
        dto.setAccountStatus(user.getAccountStatus());
        dto.setAlumniVerificationStatus(user.getAlumniVerificationStatus());

        if (ap != null) {
            dto.setProfilePictureUrl(ap.getProfilePictureUrl());
            dto.setCompany(ap.getCurrentCompany());
            dto.setIndustry(ap.getIndustry());
            dto.setSkills(ap.getSkills());
            dto.setLocation(ap.getLocation());
            dto.setAvailableForMentorship(ap.isAvailableForMentorship());
            String desig = ap.getCurrentDesignation();
            String comp = ap.getCurrentCompany();
            if (hasText(desig) && hasText(comp)) {
                dto.setHeadline(desig + " at " + comp);
            } else if (hasText(desig)) {
                dto.setHeadline(desig);
            } else if (hasText(comp)) {
                dto.setHeadline("Alumni at " + comp);
            } else {
                dto.setHeadline("Alumni • " + user.getDepartment() + " '" + user.getGraduationYear());
            }
        } else if (sp != null) {
            dto.setProfilePictureUrl(sp.getProfilePictureUrl());
            dto.setSkills(sp.getSkills());
            dto.setLocation(sp.getLocation());
            if (hasText(sp.getCourse()) && hasText(sp.getCurrentAcademicYear())) {
                dto.setHeadline(sp.getCurrentAcademicYear() + " • " + sp.getCourse());
            } else {
                dto.setHeadline("Student • " + user.getDepartment());
            }
        } else {
            dto.setHeadline(user.getRole().name() + " • " + user.getDepartment());
        }

        if (currentUserId != null && !currentUserId.equals(user.getId())) {
            long minId = Math.min(currentUserId, user.getId());
            long maxId = Math.max(currentUserId, user.getId());
            boolean connected = connectionRepository.existsByUserOneIdAndUserTwoId(minId, maxId);
            dto.setConnected(connected);
            if (connected) {
                dto.setConnectionStatus("CONNECTED");
            } else {
                Optional<ConnectionRequest> pending = connectionRequestRepository.findPendingBetween(currentUserId, user.getId());
                if (pending.isPresent()) {
                    dto.setConnectionStatus(pending.get().getSender().getId().equals(currentUserId)
                            ? "SENT_PENDING" : "RECEIVED_PENDING");
                } else {
                    dto.setConnectionStatus("NONE");
                }
            }
        } else {
            dto.setConnectionStatus("SELF");
        }
        return dto;
    }

    public ProfileDto buildProfileDto(User user) {
        ProfileDto dto = new ProfileDto();
        dto.setUserId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setDepartment(user.getDepartment());
        dto.setGraduationYear(user.getGraduationYear());
        dto.setAccountStatus(user.getAccountStatus());
        dto.setAlumniVerificationStatus(user.getAlumniVerificationStatus());

        if (user.getRole() == Role.STUDENT) {
            StudentProfile sp = studentProfileRepository.findByUserId(user.getId()).orElse(null);
            if (sp != null) {
                dto.setProfilePictureUrl(sp.getProfilePictureUrl());
                dto.setInstitution(sp.getInstitution());
                dto.setSkills(sp.getSkills());
                dto.setBio(sp.getBio());
                dto.setLocation(sp.getLocation());
                dto.setCurrentAcademicYear(sp.getCurrentAcademicYear());
                dto.setCourse(sp.getCourse());
                dto.setTechnicalInterests(sp.getTechnicalInterests());
                dto.setCareerInterests(sp.getCareerInterests());
                dto.setCompletionPercentage(calculateStudentCompletion(user, sp));
            } else {
                dto.setCompletionPercentage(25);
            }
        } else if (user.getRole() == Role.ALUMNI) {
            AlumniProfile ap = alumniProfileRepository.findByUserId(user.getId()).orElse(null);
            if (ap != null) {
                dto.setProfilePictureUrl(ap.getProfilePictureUrl());
                dto.setInstitution(ap.getInstitution());
                dto.setSkills(ap.getSkills());
                dto.setBio(ap.getBio());
                dto.setLocation(ap.getLocation());
                dto.setCurrentCompany(ap.getCurrentCompany());
                dto.setCurrentDesignation(ap.getCurrentDesignation());
                dto.setIndustry(ap.getIndustry());
                dto.setPreviousEmployment(ap.getPreviousEmployment());
                dto.setProfessionalExperience(ap.getProfessionalExperience());
                dto.setLinkedinUrl(ap.getLinkedinUrl());
                dto.setAvailableForMentorship(ap.isAvailableForMentorship());
                dto.setMentorshipTopics(ap.getMentorshipTopics());
                dto.setCompletionPercentage(calculateAlumniCompletion(user, ap));
            } else {
                dto.setCompletionPercentage(25);
            }
        } else {
            dto.setCompletionPercentage(100);
        }
        return dto;
    }

    private int calculateStudentCompletion(User user, StudentProfile sp) {
        int filled = 2; // fullName + department/email from registration
        int total = 10;
        if (hasText(sp.getInstitution())) filled++;
        if (hasText(sp.getSkills())) filled++;
        if (hasText(sp.getBio())) filled++;
        if (hasText(sp.getLocation())) filled++;
        if (hasText(sp.getCurrentAcademicYear())) filled++;
        if (hasText(sp.getCourse())) filled++;
        if (hasText(sp.getTechnicalInterests())) filled++;
        if (hasText(sp.getCareerInterests())) filled++;
        return (int) Math.round((filled * 100.0) / total);
    }

    private int calculateAlumniCompletion(User user, AlumniProfile ap) {
        int filled = 2;
        int total = 12;
        if (hasText(ap.getInstitution())) filled++;
        if (hasText(ap.getSkills())) filled++;
        if (hasText(ap.getBio())) filled++;
        if (hasText(ap.getLocation())) filled++;
        if (hasText(ap.getCurrentCompany())) filled++;
        if (hasText(ap.getCurrentDesignation())) filled++;
        if (hasText(ap.getIndustry())) filled++;
        if (hasText(ap.getPreviousEmployment())) filled++;
        if (hasText(ap.getProfessionalExperience())) filled++;
        if (hasText(ap.getLinkedinUrl())) filled++;
        return (int) Math.round((filled * 100.0) / total);
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }

    private static String trimOrNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
