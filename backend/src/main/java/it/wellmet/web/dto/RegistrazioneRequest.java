package it.wellmet.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record RegistrazioneRequest(
        @NotBlank(message = "Il nome è obbligatorio") @Size(max = 60) String nome,
        @NotBlank(message = "Il cognome è obbligatorio") @Size(max = 60) String cognome,
        @NotBlank(message = "L'email è obbligatoria") @Email(message = "Email non valida") @Size(max = 120) String email,
        @NotBlank(message = "La password è obbligatoria")
        @Size(min = 8, max = 72, message = "La password deve avere tra 8 e 72 caratteri") String password,
        @NotBlank(message = "Il codice fiscale è obbligatorio")
        @Pattern(regexp = "(?i)^[A-Z]{6}[0-9LMNPQRSTUV]{2}[A-Z][0-9LMNPQRSTUV]{2}[A-Z][0-9LMNPQRSTUV]{3}[A-Z]$",
                message = "Codice fiscale non valido") String codiceFiscale,
        @NotNull(message = "La data di nascita è obbligatoria") @Past(message = "La data di nascita deve essere nel passato")
        LocalDate dataNascita,
        @Pattern(regexp = "^$|^[+0-9 ]{6,20}$", message = "Numero di telefono non valido") String telefono) {
}
