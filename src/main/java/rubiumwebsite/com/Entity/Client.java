package rubiumwebsite.com.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@Document(collection = "Clients")
public class Client {

    @Id
    private String id;

    @NotBlank(message = "Full name is required.")
    private String fullName;

    @NotBlank(message = "Work email is required.")
    @Email(message = "Please provide a valid email address.")
    private String email;

    private String company;

    @NotBlank(message = "Service is required.")
    private String service;

    private String industry;

    @NotBlank(message = "Phone number is required.")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits.")
    private String phone;

    @NotBlank(message = "Project overview is required.")
    private String projectOverview;

    private Boolean consent;

    private Instant createdAt;
}
