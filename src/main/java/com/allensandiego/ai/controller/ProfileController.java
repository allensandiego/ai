package com.allensandiego.ai.controller;

import java.security.Principal;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import com.allensandiego.ai.domain.AddressType;
import com.allensandiego.ai.domain.CandidateAddress;
import com.allensandiego.ai.domain.CandidateProfile;
import com.allensandiego.ai.domain.EmploymentType;
import com.allensandiego.ai.domain.User;
import com.allensandiego.ai.domain.WorkplaceType;
import com.allensandiego.ai.form.AddressForm;
import com.allensandiego.ai.form.ProfileForm;
import com.allensandiego.ai.service.CandidateAddressService;
import com.allensandiego.ai.service.CandidateProfileService;
import com.allensandiego.ai.service.RegistrationService;
import com.allensandiego.ai.util.UrlUtils;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/profile")
@PreAuthorize("hasRole('CANDIDATE')")
@RequiredArgsConstructor
public class ProfileController {

    private final RegistrationService registrationService;
    private final CandidateProfileService candidateProfileService;
    private final CandidateAddressService candidateAddressService;

    @GetMapping
    public String edit(Principal principal, Model model) {
        User user = requireUser(principal);
        Optional<CandidateProfile> profile = candidateProfileService.findByUser(user);
        model.addAttribute("profile", profile.orElse(null));
        if (!model.containsAttribute("form")) {
            ProfileForm form = new ProfileForm();
            profile.ifPresent(p -> {
                form.setFirstName(p.getFirstName());
                form.setMiddleName(p.getMiddleName());
                form.setLastName(p.getLastName());
                form.setPreferredName(p.getPreferredName());
                form.setContactEmail(p.getContactEmail());
                form.setPhoneNumber(p.getPhoneNumber());
                form.setProfessionalHeadline(p.getProfessionalHeadline());
                form.setProfessionalSummary(p.getProfessionalSummary());
                form.setLinkedinUrl(p.getLinkedinUrl());
                form.setPortfolioUrl(p.getPortfolioUrl());
                form.setDesiredEmploymentType(p.getDesiredEmploymentType() != null ? p.getDesiredEmploymentType().name() : null);
                form.setPreferredWorkplaceType(p.getPreferredWorkplaceType() != null ? p.getPreferredWorkplaceType().name() : null);
            });
            model.addAttribute("form", form);
        }
        model.addAttribute("employmentTypes", EmploymentType.values());
        model.addAttribute("workplaceTypes", WorkplaceType.values());
        return "profile/edit";
    }

    @PostMapping
    public String saveProfile(Principal principal, @Valid @ModelAttribute("form") ProfileForm form,
                              BindingResult bindingResult, Model model) {
        User user = requireUser(principal);
        normalizeProfileForm(form, bindingResult);
        if (bindingResult.hasErrors()) {
            return edit(principal, model);
        }

        CandidateProfile profile = new CandidateProfile();
        profile.setFirstName(UrlUtils.trimToNull(form.getFirstName()));
        profile.setMiddleName(UrlUtils.trimToNull(form.getMiddleName()));
        profile.setLastName(UrlUtils.trimToNull(form.getLastName()));
        profile.setPreferredName(UrlUtils.trimToNull(form.getPreferredName()));
        profile.setContactEmail(UrlUtils.trimToNull(form.getContactEmail()));
        profile.setPhoneNumber(UrlUtils.trimToNull(form.getPhoneNumber()));
        profile.setProfessionalHeadline(UrlUtils.trimToNull(form.getProfessionalHeadline()));
        profile.setProfessionalSummary(UrlUtils.trimToNull(form.getProfessionalSummary()));
        profile.setLinkedinUrl(UrlUtils.trimToNull(form.getLinkedinUrl()));
        profile.setPortfolioUrl(UrlUtils.trimToNull(form.getPortfolioUrl()));
        profile.setDesiredEmploymentType(parseEnum(EmploymentType.class, form.getDesiredEmploymentType(), "desiredEmploymentType", bindingResult));
        profile.setPreferredWorkplaceType(parseEnum(WorkplaceType.class, form.getPreferredWorkplaceType(), "preferredWorkplaceType", bindingResult));
        if (bindingResult.hasErrors()) {
            return edit(principal, model);
        }

        candidateProfileService.saveProfile(user, profile);
        return "redirect:/profile?saved=1";
    }

    @GetMapping("/addresses")
    public String addresses(Principal principal, Model model) {
        User user = requireUser(principal);
        Optional<CandidateProfile> profile = candidateProfileService.findByUser(user);
        if (profile.isEmpty()) {
            return "redirect:/profile?required=1";
        }
        model.addAttribute("addresses", candidateAddressService.listFor(profile.get()));
        return "profile/addresses";
    }

    @GetMapping("/addresses/new")
    public String newAddress(Principal principal, Model model) {
        if (candidateProfileService.findByUser(requireUser(principal)).isEmpty()) {
            return "redirect:/profile?required=1";
        }
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new AddressForm());
        }
        return "profile/address-form";
    }

    @GetMapping("/addresses/{id}/edit")
    public String editAddress(@PathVariable Long id, Principal principal, Model model) {
        User user = requireUser(principal);
        Optional<CandidateProfile> profileOpt = candidateProfileService.findByUser(user);
        if (profileOpt.isEmpty()) {
            return "redirect:/profile?required=1";
        }
        CandidateAddress address = candidateAddressService.findOwned(id, profileOpt.get())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Address not found"));
        AddressForm form = new AddressForm();
        form.setId(address.getId());
        form.setAddressType(address.getAddressType().name());
        form.setLabel(address.getLabel());
        form.setAddressLine1(address.getAddressLine1());
        form.setAddressLine2(address.getAddressLine2());
        form.setLocality(address.getLocality());
        form.setAdministrativeArea(address.getAdministrativeArea());
        form.setPostalCode(address.getPostalCode());
        form.setCountryCode(address.getCountryCode());
        form.setPrimaryAddress(address.isPrimaryAddress());
        model.addAttribute("form", form);
        return "profile/address-form";
    }

    @PostMapping("/addresses")
    public String saveAddress(Principal principal, @Valid @ModelAttribute("form") AddressForm form,
                              BindingResult bindingResult) {
        User user = requireUser(principal);
        Optional<CandidateProfile> profileOpt = candidateProfileService.findByUser(user);
        if (profileOpt.isEmpty()) {
            return "redirect:/profile?required=1";
        }
        CandidateProfile profile = profileOpt.get();
        if (bindingResult.hasErrors()) {
            return "profile/address-form";
        }
        CandidateAddress address = new CandidateAddress();
        address.setId(form.getId());
        address.setAddressType(AddressType.valueOf(form.getAddressType()));
        address.setLabel(UrlUtils.trimToNull(form.getLabel()));
        address.setAddressLine1(UrlUtils.trimToNull(form.getAddressLine1()));
        address.setAddressLine2(UrlUtils.trimToNull(form.getAddressLine2()));
        address.setLocality(UrlUtils.trimToNull(form.getLocality()));
        address.setAdministrativeArea(UrlUtils.trimToNull(form.getAdministrativeArea()));
        address.setPostalCode(UrlUtils.trimToNull(form.getPostalCode()));
        address.setCountryCode(form.getCountryCode().trim().toUpperCase());
        address.setPrimaryAddress(form.isPrimaryAddress());
        candidateAddressService.save(profile, address);
        return "redirect:/profile/addresses?saved=1";
    }

    @PostMapping("/addresses/{id}/delete")
    public String deleteAddress(@PathVariable Long id, Principal principal) {
        User user = requireUser(principal);
        Optional<CandidateProfile> profileOpt = candidateProfileService.findByUser(user);
        if (profileOpt.isEmpty()) {
            return "redirect:/profile?required=1";
        }
        candidateAddressService.deleteOwned(id, profileOpt.get());
        return "redirect:/profile/addresses?deleted=1";
    }

    private void normalizeProfileForm(ProfileForm form, BindingResult bindingResult) {
        if (!UrlUtils.isValidOptionalUrl(form.getLinkedinUrl())) {
            bindingResult.rejectValue("linkedinUrl", "invalid.url", "Enter a valid LinkedIn URL (including https://)");
        }
        if (!UrlUtils.isValidOptionalUrl(form.getPortfolioUrl())) {
            bindingResult.rejectValue("portfolioUrl", "invalid.url", "Enter a valid portfolio URL (including https://)");
        }
    }

    private <E extends Enum<E>> E parseEnum(Class<E> type, String value, String fieldName, BindingResult bindingResult) {
        String trimmed = UrlUtils.trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        try {
            return Enum.valueOf(type, trimmed);
        } catch (IllegalArgumentException e) {
            bindingResult.rejectValue(fieldName, "invalid", "Select a valid option");
            return null;
        }
    }

    private User requireUser(Principal principal) {
        User user = registrationService.findByUsername(principal.getName());
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return user;
    }
}