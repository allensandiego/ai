package com.allensandiego.ai.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddressForm {

    private Long id;

    @NotBlank(message = "Address type is required")
    @Pattern(regexp = "HOME|MAILING", message = "Select a valid address type")
    private String addressType;

    @Size(max = 100, message = "Label must be at most 100 characters")
    private String label;

    @NotBlank(message = "Address line 1 is required")
    @Size(max = 255, message = "Address line 1 must be at most 255 characters")
    private String addressLine1;

    @Size(max = 255, message = "Address line 2 must be at most 255 characters")
    private String addressLine2;

    @NotBlank(message = "Locality is required")
    @Size(max = 100, message = "Locality must be at most 100 characters")
    private String locality;

    @Size(max = 100, message = "Administrative area must be at most 100 characters")
    private String administrativeArea;

    @Size(max = 20, message = "Postal code must be at most 20 characters")
    private String postalCode;

    @NotBlank(message = "Country code is required")
    @Pattern(regexp = "[A-Z]{2}", message = "Enter a valid ISO 3166-1 alpha-2 country code (for example PH)")
    private String countryCode;

    private boolean primaryAddress;
}