package com.support.dto;

import com.entities.TipoDocumento;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

// Nota: niente "idUtente" qui. L'utente proprietario del documento
// va ricavato dal token JWT (keycloakId) nel Service, non deve poter
// essere passato liberamente dal client (altrimenti un utente potrebbe
// inserire documenti a nome di un altro).
public record DocumentoRequestDTO(

        @NotNull(message = "Il tipo di documento è obbligatorio")
        TipoDocumento tipo,

        @NotNull(message = "La data di scadenza è obbligatoria")
        @Future(message = "Il documento risulta già scaduto")
        LocalDate scadenza,

        @NotBlank(message = "Il numero del documento è obbligatorio")
        String numero

) {}
