package it.wellmet.web.dto;

import it.wellmet.domain.Medico;
import it.wellmet.domain.Ruolo;
import it.wellmet.domain.Utente;

public record UtenteDto(Long id, String nome, String cognome, String nomeCompleto, String email,
                        Ruolo ruolo, String specializzazione) {

    public static UtenteDto da(Utente utente) {
        String specializzazione = utente instanceof Medico medico ? medico.getSpecializzazione().getNome() : null;
        return new UtenteDto(utente.getId(), utente.getNome(), utente.getCognome(), utente.getNomeCompleto(),
                utente.getEmail(), utente.getRuolo(), specializzazione);
    }
}
