package com.divjazz.recommendic.user.service;

import com.divjazz.recommendic.appointment.controller.payload.ConsultationFee;
import com.divjazz.recommendic.appointment.domain.Slot;
import com.divjazz.recommendic.appointment.service.AvailabilityService;
import com.divjazz.recommendic.consultation.service.ConsultationService;
import com.divjazz.recommendic.global.exception.AppBadRequestException;
import com.divjazz.recommendic.global.exception.EntityNotFoundException;
import com.divjazz.recommendic.global.general.PageResponse;
import com.divjazz.recommendic.global.general.ResponseWithCount;
import com.divjazz.recommendic.security.utils.AuthUtils;
import com.divjazz.recommendic.user.controller.UserResponse;
import com.divjazz.recommendic.user.controller.consultant.payload.*;
import com.divjazz.recommendic.user.domain.OnboardingStage;
import com.divjazz.recommendic.user.dto.*;
import com.divjazz.recommendic.user.enums.CertificateType;
import com.divjazz.recommendic.user.enums.EventType;
import com.divjazz.recommendic.user.enums.Gender;
import com.divjazz.recommendic.user.enums.UserStage;
import com.divjazz.recommendic.user.event.UserEvent;
import com.divjazz.recommendic.user.exception.UserAlreadyExistsException;
import com.divjazz.recommendic.user.mapper.ConsultantMapper;
import com.divjazz.recommendic.user.mapper.UserMapper;
import com.divjazz.recommendic.user.model.Consultant;
import com.divjazz.recommendic.user.model.MedicalCategoryEntity;
import com.divjazz.recommendic.user.model.User;
import com.divjazz.recommendic.user.model.UserConfirmation;
import com.divjazz.recommendic.user.model.certification.Certification;
import com.divjazz.recommendic.user.model.certification.ConsultantEducation;
import com.divjazz.recommendic.user.model.userAttributes.*;
import com.divjazz.recommendic.user.model.userAttributes.credential.UserCredential;
import com.divjazz.recommendic.user.model.userAttributes.preferences.ConsultantNotificationPreference;
import com.divjazz.recommendic.user.model.userAttributes.preferences.UserSecuritySetting;
import com.divjazz.recommendic.user.repository.ConsultantCustomRepository;
import com.divjazz.recommendic.user.repository.ConsultantProfileRepository;
import com.divjazz.recommendic.user.repository.ConsultantRepository;
import com.divjazz.recommendic.user.repository.ConsultantStatRepository;
import com.divjazz.recommendic.user.repository.certificationRepo.CertificationRepository;
import com.divjazz.recommendic.user.repository.certificationRepo.ConsultantEducationRepository;
import com.divjazz.recommendic.user.repository.confirmation.UserConfirmationRepository;
import com.divjazz.recommendic.user.repository.projection.ConsultantInfoProjection;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.ImmutableSet;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ConsultantService {
    public static final String CONSULTANT_ROLE_NAME = "ROLE_CONSULTANT";

    private final UserConfirmationRepository userConfirmationRepository;
    private final PasswordEncoder passwordEncoder;
    private final GeneralUserService userService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ConsultantRepository consultantRepository;
    private final ConsultantProfileRepository consultantProfileRepository;
    private final ObjectMapper objectMapper;
    private final AuthUtils authUtils;
    private final RoleService roleService;
    private final MedicalCategoryService medicalCategoryService;
    private final ConsultantStatRepository consultantStatRepository;
    private final ConsultantEducationRepository consultantEducationRepository;
    private final AvailabilityService availabilityService;
    private final ConsultationService consultationService;
    private final ConsultantCustomRepository consultantCustomRepository;
    private final CertificationRepository certificationRepository;
    private final ConsultantMapper consultantMapper;
    private final UserMapper userMapper;

    @Value("${spring.session.timeout}")
    private Duration sessionDuration;


    private static Address getAddressToChange(Consultant consultant, ConsultantProfileFull profile) {
        Address addressToChange = consultant.getProfile().getAddress();
        if (Objects.isNull(addressToChange)) {
            addressToChange = new Address();
        }
        if (Objects.nonNull(profile.address().getState())) {
            addressToChange.setState(profile.address().getState());
        }
        if (Objects.nonNull(profile.address().getCountry())) {
            addressToChange.setCountry(profile.address().getCountry());
        }
        if (Objects.nonNull(profile.address().getCity())) {
            addressToChange.setCity(profile.address().getCity());
        }
        return addressToChange;
    }

    private static @NonNull ConsultantEducation getConsultantEducation(ConsultantEducationDTO consultantEducationRequest) {
        ConsultantEducation consultantEducation = new ConsultantEducation();
        if (Objects.nonNull(consultantEducationRequest.degree())) {
            consultantEducation.setDegree(consultantEducationRequest.degree());
        }
        if (Objects.nonNull(consultantEducationRequest.institution())) {
            consultantEducation.setInstitution(consultantEducationRequest.institution());
        }
        if (Objects.nonNull(consultantEducationRequest.year())) {
            consultantEducation.setYear(Integer.parseInt(consultantEducationRequest.year()));
        }
        return consultantEducation;
    }

    private static ConsultantNotificationPreference getConsultantNotificationPreference(ConsultantNotificationPreference notificationPreference, ConsultantNotificationPreference previous) {
        return ConsultantNotificationPreference.builder()
                .emailNotificationEnabled(Objects.nonNull(notificationPreference.emailNotificationEnabled()) ? notificationPreference.emailNotificationEnabled() : previous.emailNotificationEnabled())
                .labResultsUpdateEnabled(Objects.nonNull(notificationPreference.labResultsUpdateEnabled()) ? notificationPreference.labResultsUpdateEnabled() : previous.labResultsUpdateEnabled())
                .appointmentRemindersEnabled(Objects.nonNull(notificationPreference.appointmentRemindersEnabled()) ? notificationPreference.appointmentRemindersEnabled() : previous.appointmentRemindersEnabled())
                .smsNotificationEnabled(Objects.nonNull(notificationPreference.smsNotificationEnabled()) ? notificationPreference.smsNotificationEnabled() : previous.smsNotificationEnabled())
                .systemUpdatesEnabled(Objects.nonNull(notificationPreference.systemUpdatesEnabled()) ? notificationPreference.systemUpdatesEnabled() : previous.systemUpdatesEnabled())
                .marketingEmailEnabled(Objects.nonNull(notificationPreference.marketingEmailEnabled()) ? notificationPreference.marketingEmailEnabled() : previous.marketingEmailEnabled())
                .build();
    }

    private static UserSecuritySetting getUserSecuritySetting(UserSecuritySetting securitySetting, UserSecuritySetting previous) {
        return UserSecuritySetting.builder()
                .loginAlertsEnabled(Objects.nonNull(securitySetting.loginAlertsEnabled()) ? securitySetting.loginAlertsEnabled() : previous.loginAlertsEnabled())
                .sessionTimeoutMin(Objects.nonNull(securitySetting.sessionTimeoutMin()) ? securitySetting.sessionTimeoutMin() : previous.sessionTimeoutMin())
                .multiFactorAuthEnabled(Objects.nonNull(securitySetting.multiFactorAuthEnabled()) ? securitySetting.multiFactorAuthEnabled() : previous.multiFactorAuthEnabled())
                .build();
    }

    @Transactional
    public ConsultantInfoResponse createConsultant(ConsultantRegistrationParams consultantRegistrationParams) {

        if (userService.isUserExists(consultantRegistrationParams.email())) {
            UserCredential userCredential = new UserCredential(passwordEncoder.encode(consultantRegistrationParams.password()));
            Role role = roleService.getRoleByName(CONSULTANT_ROLE_NAME);
            Consultant user = new Consultant(
                    consultantRegistrationParams.email(),
                    Gender.valueOf(consultantRegistrationParams.gender().toUpperCase(Locale.ENGLISH)),
                    userCredential, role);
            user.setCertified(false);
            user.setOnboardingStage(OnboardingStage.PROFESSIONAL_INFO);
            user.setUserStage(UserStage.ONBOARDING);
            var profilePicture = new ProfilePicture();

            profilePicture.setPictureUrl("https://cdn-icons-png.flaticon.com/512/149/149071.png");
            profilePicture.setName("149071.png");


            ConsultantProfile consultantProfile = ConsultantProfile
                    .builder()
                    .consultant(user)
                    .dateOfBirth(LocalDate.parse(consultantRegistrationParams.dateOfBirth()))
                    .profilePicture(profilePicture)
                    .userName(new UserName(
                            consultantRegistrationParams.firstName(),
                            consultantRegistrationParams.lastName()
                    ))
                    .build();
            user.setProfile(consultantProfile);
            var securityPreference = new UserSecuritySetting(false, sessionDuration.toMinutes(), true);
            user.setConsultantSecuritySetting(securityPreference);
            var notificationPreference = ConsultantNotificationPreference.builder()
                    .emailNotificationEnabled(true)
                    .smsNotificationEnabled(false)
                    .appointmentRemindersEnabled(true)
                    .labResultsUpdateEnabled(true)
                    .systemUpdatesEnabled(true)
                    .marketingEmailEnabled(false)
                    .build();
            user.setNotificationPreference(notificationPreference);
            var savedConsultant = consultantRepository.save(user);
            var userConfirmation = new UserConfirmation(savedConsultant);
            userConfirmationRepository.save(userConfirmation);
            UserEvent userEvent = new UserEvent(user.getUserType(),
                    EventType.REGISTRATION,
                    Map.of("key", userConfirmation.getKey(),
                            "email", user.getUserPrincipal().getUsername(),
                            "firstname", consultantProfile.getUserName().getFirstName()));
            applicationEventPublisher.publishEvent(userEvent);
            return consultantMapper.toInfoResponse(savedConsultant);
        } else {
            throw new UserAlreadyExistsException(consultantRegistrationParams.email());
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<ConsultantInfoResponse> getAllConsultants(Pageable pageable) {
        return PageResponse.from(
                consultantRepository.findAll(pageable).map(consultantMapper::toInfoResponse)
        );
    }


    public ResponseWithCount<ConsultantMinimal> getAllConsultantsMinimal(Pageable pageable) {
        Page<Consultant> consultantPage =  consultantRepository.findAll(pageable);
        var results =  consultantPage.stream().map(this::getConsultantRecommendationProfileMinimal).collect(Collectors.toSet());
        return new ResponseWithCount<>(results, consultantPage.getTotalElements());
    }

    @Transactional(readOnly = true)
    public Set<Consultant> getConsultantsByCategory(MedicalCategoryEntity category) {
        return ImmutableSet.
                copyOf(
                        consultantRepository
                                .findBySpecialization(
                                        category
                                )

                );
    }

    public Set<ConsultantInfoResponse> searchSomeConsultantsByQuery(String query) {
        return consultantRepository.findConsultantInfo(query)
                .stream()
                .map(this::toConsultantInfoResponse)
                .collect(Collectors.toSet());
    }

    public ConsultantInfoResponse toConsultantInfoResponse(ConsultantInfoProjection consultantInfoProjection) {
        return new ConsultantInfoResponse(
                consultantInfoProjection.consultantId(),
                consultantInfoProjection.lastName(),
                consultantInfoProjection.firstName(),
                consultantInfoProjection.gender(),
                consultantInfoProjection.age(),
                objectMapper.convertValue(consultantInfoProjection.address(), Address.class),
                OnboardingStage.COMPLETED,
                consultantInfoProjection.medicalSpecialization()
        );
    }

    public ConsultantProfile getConsultantProfileByConsultantId(String id) {
        return consultantProfileRepository.findByConsultantId(id)
                .orElseThrow(() -> new EntityNotFoundException("Consultant this consultant has no profile"));
    }

    public ConsultantProfileResponse getConsultantProfileResponse() {
        var currentUser = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        var consultant = consultantRepository.findByUserPrincipal_Email(currentUser.getSubject())
                .orElseThrow(() -> new EntityNotFoundException("Consultant not found"));

        var consultantProfile = consultant.getProfile();
        return new ConsultantProfileResponse(
                consultantProfile.getUserName(),
                consultantProfile.getPhoneNumber(),
                consultantProfile.getAddress(),
                consultantProfile.getProfilePicture(),
                consultant.getOnboardingStage(),
                Optional.ofNullable(consultant.getSpecialization()).map(MedicalCategoryEntity::getName).orElse(null)
        );

    }

    @Transactional
    public void deleteConsultantById(String userId) {
        if (!userService.isUserExistsByUserId(userId)) {
            throw new EntityNotFoundException("Consultant does not exist or has been deleted");
        }
        consultantRepository.deleteByUserId(userId);
    }

    public Set<Consultant> getAllUnCertifiedConsultants() {
        return consultantRepository.findUnCertifiedConsultant();
    }

    private Consultant handleProfileInfoOnboarding(Consultant consultant, ProfileInformationRequest request) {
        if (Objects.nonNull(request.bio())) {
            consultant.getProfile().setBio(request.bio());
        }

        ProfilePicture profilePicture = new ProfilePicture(request.profilePictureUrl());
        consultant.getProfile().setProfilePicture(profilePicture);

        consultant.setOnboardingStage(nextOnboardingStage(OnboardingStage.PROFILE_INFO));
        consultant.setUserStage(UserStage.ACTIVE_USER);

        return consultantRepository.save(consultant);
    }

    private Consultant handleProfessionalInfoOnboarding(Consultant consultant, ProfessionalInfoRequest request) {
        MedicalCategoryEntity medicalCategory = medicalCategoryService.getMedicalCategoryById(request.specialization());
        consultant.setSpecialization(medicalCategory);
        if (Objects.nonNull(request.subSpecialties()) && !request.subSpecialties().isEmpty()) {
            consultant.getProfile().setSubSpecialties(request.subSpecialties().toArray(new String[0]));
        }
        if (Objects.nonNull(request.languages()) && !request.languages().isEmpty()) {
            consultant.getProfile().setLanguages(request.languages().toArray(new String[0]));
        }
        consultant.getProfile().setLicenseNumber(request.licenseNumber());
        consultant.getProfile().setYearsOfExperience(request.yearsOfExperience());
        consultant.getProfile().setLocationOfInstitution(request.currentWorkplace());

        consultant.setOnboardingStage(nextOnboardingStage(OnboardingStage.PROFESSIONAL_INFO));
        return consultantRepository.save(consultant);
    }

    private Consultant handlePracticeDetailsOnboarding(Consultant consultant, PracticeDetails request) {
        if (Objects.nonNull(request.availableDays()) && !request.availableDays().isEmpty()) {
            consultant.getProfile().setAvailableDaysOfWeek(request.availableDays().toArray(new String[0]));
        }
        if (Objects.nonNull(request.preferredTimeSlots()) && !request.preferredTimeSlots().isEmpty()) {
            consultant.getProfile().setPreferredTimeSlots(request.preferredTimeSlots().toArray(new String[0]));
        }


        if (Objects.nonNull(request.consultationFee())) {
            consultant.getProfile().setOnlineConsultationFee(request.consultationFee());
        } else {
            consultant.getProfile().setOnlineConsultationFee(10000);
        }
        if (Objects.nonNull(request.consultationDuration())) {
            consultant.getProfile().setConsultationDuration(request.consultationDuration());
        } else {
            consultant.getProfile().setConsultationDuration(60);
        }

        consultant.setOnboardingStage(nextOnboardingStage(OnboardingStage.PRACTICE_DETAILS));

        return consultantRepository.save(consultant);
    }

    private Consultant handleQualificationsOnboarding(Consultant consultant, QualificationsRequest request) {
        if (Objects.nonNull(request.certifications())) {
            consultant.getProfile().setCertifications(request.certifications());
        }
        Set<Certification> certifications = new HashSet<>(5);
        certifications.add(new Certification(consultant, request.resume().name(), request.resume().fileUrl(), CertificateType.RESUME));

        certifications.addAll(request.credentials().stream()
                .map(credential -> new Certification(consultant, credential.name(), credential.fileUrl(), CertificateType.CERTIFICATE))
                .toList()
        );
        ConsultantEducation education = new ConsultantEducation();
        education.setConsultant(consultant);
        education.setYear(request.graduationYear());
        education.setInstitution(request.university());
        education.setDegree(request.medicalDegree());
        consultant.addEducation(education);
        consultantEducationRepository.save(education);
        certificationRepository.saveAll(certifications);
        consultant.setOnboardingStage(nextOnboardingStage(OnboardingStage.QUALIFICATIONS));
        return consultantRepository.save(consultant);
    }

    private OnboardingStage nextOnboardingStage(OnboardingStage onboardingStage) {
        return switch (onboardingStage) {
            case PRACTICE_DETAILS -> OnboardingStage.PROFILE_INFO;
            case QUALIFICATIONS -> OnboardingStage.PRACTICE_DETAILS;
            case PROFESSIONAL_INFO -> OnboardingStage.QUALIFICATIONS;
            case PROFILE_INFO, COMPLETED -> OnboardingStage.COMPLETED;
        };
    }

    @Transactional
    public ConsultantInfoResponse handleOnboarding(String onboardingStage, ConsultantOnboardingRequest request) {
        Jwt user = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Consultant consultant = consultantRepository.findByUserPrincipal_Email(user.getSubject())
                .orElseThrow(() -> new EntityNotFoundException("Consultant not found"));

        OnboardingStage enumOnboardingStage = OnboardingStage.valueOf(onboardingStage.toUpperCase());
        if (consultant.getOnboardingStage() != enumOnboardingStage) {
            throw new AppBadRequestException("Current onboarding stage is " + consultant.getOnboardingStage().name());
        }
        Consultant result = switch (enumOnboardingStage) {
            case PROFILE_INFO -> handleProfileInfoOnboarding(consultant, (ProfileInformationRequest) request);
            case QUALIFICATIONS -> handleQualificationsOnboarding(consultant, (QualificationsRequest) request);
            case PROFESSIONAL_INFO -> handleProfessionalInfoOnboarding(consultant, (ProfessionalInfoRequest) request);
            case PRACTICE_DETAILS -> handlePracticeDetailsOnboarding(consultant, (PracticeDetails) request);
            case COMPLETED -> consultant;
        };

        return consultantMapper.toInfoResponse(result);
    }

    public ConsultantInfoResponse getConsultantInfoByUserId(String userId) {
        return consultantRepository.findByUserId(userId)
                .map(consultantMapper::toInfoResponse)
                .orElseThrow(() -> new EntityNotFoundException("Consultant with id: %s not found".formatted(userId)));
    }

    public ConsultantMinimal getConsultantRecommendationProfileMinimal(Consultant consultant) {
        ConsultantProfile consultantProfile = consultant.getProfile();
        var availabilityResult = availabilityService.getConsultantAvailability(consultant.getUserId());

        String availabilty = null;
        Slot nextSlot = null;
        if (!availabilityResult.today().isEmpty()) {
            availabilty = "Available Today";
            nextSlot = availabilityResult.today().stream().findAny().orElse(null);
        }
        if (!availabilityResult.tomorrow().isEmpty()) {
            availabilty = "Available Tomorrow";
            nextSlot = availabilityResult.tomorrow().stream().findAny().orElse(null);
        }
        if (!availabilityResult.thisWeek().isEmpty()) {
            availabilty = "Available This Week";
        }

        return new ConsultantMinimal(
                consultant.getUserId(),
                consultantProfile.getUserName().getFullName(),
                consultant.getSpecialization().getName(),
                4.5, 0,
                consultantProfile.getYearsOfExperience(),
                consultantProfile.getLocationOfInstitution(),
                availabilty,
                new ConsultationFee(200, 300),
                consultantProfile.getProfilePicture().getPictureUrl(),
                consultant.getConsultantEducations().stream()
                        .map(ConsultantEducation::getDegree)
                        .collect(Collectors.toList()),
                Arrays.stream(consultantProfile.getLanguages() == null ? new String[0] : consultantProfile.getLanguages()).toList(),
                nextSlot
        );
    }

    @Transactional(readOnly = true)
    public ConsultantFull getFullConsultantDetails(String consultantId) {
        Consultant consultant = consultantRepository.findByUserId(consultantId)
                .orElseThrow(() -> new EntityNotFoundException("No consultant of this id found"));
        var consultantProfile = consultant.getProfile();
        ConsultantStat consultantStat = consultantStatRepository.findConsultantStatByConsultantId(consultantId)
                .orElse(ConsultantStat.ofEmpty());
        Set<ConsultantEducation> consultantEducations = consultantEducationRepository.findAllByConsultant(consultant);

        var availableSlots = availabilityService.getTodayAvailableSlots(consultantId);
        return ConsultantFull.builder()
                .bio(consultantProfile.getBio())
                .experience(consultantProfile.getYearsOfExperience())
                .fee(new ConsultationFee(20, 50))
                .id(consultant.getUserId())
                .image(consultantProfile.getProfilePicture().getPictureUrl())
                .location(consultantProfile.getLocationOfInstitution())
                .name(consultantProfile.getUserName().getFullName())
                .rating(4.5)
                .title(consultantProfile.getTitle())
                .totalReviews(200)
                .educations(consultantEducations.stream()
                        .map(consultantEducation -> new ConsultantEducationDTO(
                                consultantEducation.getInstitution(),
                                consultantEducation.getDegree(),
                                String.valueOf(consultantEducation.getYear())
                        ))
                        .collect(Collectors.toSet()))
                .languages(Set.of(consultantProfile.getLanguages()))
                .specializations(Collections.singleton(consultant.getSpecialization().getName()))
                .stats(new ConsultantStatDTO(
                        consultantStat.getPatientsHelped().length,
                        consultantStat.getSuccessRate(),
                        consultantStat.getAverageResponseTime(),
                        consultantStat.getSuccessRate()
                ))
                .availableSlots(
                        availableSlots
                )
                .profileImgUrl(consultantProfile.getProfilePicture().getPictureUrl())
                .reviews(consultationService.retrieveReviewsByConsultantId(consultantId))
                .build();

    }

    @Transactional(readOnly = true)
    public ConsultantProfileDetails getConsultantProfileDetails() {
        var userProjection = authUtils.getCurrentUser();
        var consultant = consultantRepository.findByUserId(userProjection.userId())
                .orElseThrow(() -> new EntityNotFoundException("Consultant not found"));

        return ConsultantProfileDetails.builder()
                .profile(consultantMapper.toConsultantProfileFull(consultant))
                .educations(consultant.getConsultantEducations().stream()
                        .map(education -> new ConsultantEducationDTO(
                                education.getInstitution(),
                                education.getDegree(),
                                String.valueOf(education.getYear())))
                        .collect(Collectors.toSet()))
                .securityPreference(consultant.getConsultantSecuritySetting())
                .notificationPreference(consultant.getNotificationPreference())
                .build();


    }

    @Transactional
    public ConsultantProfileDetails updateConsultantProfileDetails(ConsultantProfileUpdateRequest consultantProfileUpdateRequest) {
        String consultantId = authUtils.getCurrentUser().userId();

        Consultant consultant = consultantRepository.findByUserId(consultantId)
                .orElseThrow(() -> new EntityNotFoundException("No consultant of id %s exists".formatted(consultantId)));


        var consultantEducationRequest = consultantProfileUpdateRequest.education();
        if (Objects.nonNull(consultantEducationRequest)) {
            log.info("ConsultantEducationRequest {}", consultantEducationRequest);
            ConsultantEducation consultantEducation = getConsultantEducation(consultantEducationRequest);
            consultantEducation.setConsultant(consultant);
            consultant.addEducation(consultantEducation);
        }
        ConsultantProfileFull profile = consultantProfileUpdateRequest.profile();
        if (Objects.nonNull(profile)) {
            if (Objects.nonNull(profile.specialty())) {
                consultant.setSpecialization(medicalCategoryService.getMedicalCategoryById(profile.specialty()));
            }

            if (Objects.nonNull(profile.address())) {
                Address addressToChange = getAddressToChange(consultant, profile);
                consultant.getProfile().setAddress(addressToChange);
            }

            if (Objects.nonNull(profile.bio())) {
                consultant.getProfile().setBio(profile.bio());
            }

            if (Objects.nonNull(profile.experience())) {
                consultant.getProfile().setYearsOfExperience(Integer.parseInt(profile.experience()));
            }

            if (Objects.nonNull(profile.languages())) {
                consultant.getProfile().setLanguages(profile.languages());
            }

            if (Objects.nonNull(profile.location())) {
                consultant.getProfile().setLocationOfInstitution(profile.location());
            }

            if (Objects.nonNull(profile.phoneNumber())) {
                consultant.getProfile().setPhoneNumber(profile.phoneNumber());
            }

            if (Objects.nonNull(profile.userName())) {
                var usernameToChange = consultant.getProfile().getUserName();
                if (Objects.nonNull(profile.userName().getFirstName())) {
                    usernameToChange.setFirstName(profile.userName().getFirstName());
                }
                if (Objects.nonNull(profile.userName().getLastName())) {
                    usernameToChange.setLastName(profile.userName().getLastName());
                }
                consultant.getProfile().setUserName(usernameToChange);
            }
            if (Objects.nonNull(profile.profileImgUrl())) {
                if (Objects.nonNull(consultant.getProfile())) {
                    consultant.getProfile().getProfilePicture().setPictureUrl(profile.profileImgUrl());
                } else {
                    var profilePicture = new ProfilePicture("%s.png".formatted(consultant.getUserId()), profile.profileImgUrl());
                    consultant.getProfile().setProfilePicture(profilePicture);
                }
            }
        }
        UserSecuritySetting securitySetting = consultantProfileUpdateRequest.securityPreference();
        if (Objects.nonNull(securitySetting)) {
            var updatingSecurityPreference = getUserSecuritySetting(securitySetting, consultant.getConsultantSecuritySetting());
            consultant.setConsultantSecuritySetting(updatingSecurityPreference);
        }
        ConsultantNotificationPreference notificationPreference = consultantProfileUpdateRequest.notificationPreference();
        if (Objects.nonNull(notificationPreference)) {
            var consultantNotificationPreference = getConsultantNotificationPreference(notificationPreference, consultant.getNotificationPreference());
            consultant.setNotificationPreference(consultantNotificationPreference);
        }

        consultant = consultantRepository.save(consultant);
        return ConsultantProfileDetails.builder()
                .profile(consultantMapper.toConsultantProfileFull(consultant))
                .educations(consultant.getConsultantEducations().stream()
                        .map(education -> new ConsultantEducationDTO(
                                education.getInstitution(),
                                education.getDegree(),
                                String.valueOf(education.getYear())))
                        .collect(Collectors.toSet()))
                .securityPreference(consultant.getConsultantSecuritySetting())
                .notificationPreference(consultant.getNotificationPreference())
                .build();


    }

    public Consultant getReference(long id) {
        return consultantRepository.getReferenceById(id);
    }

}
