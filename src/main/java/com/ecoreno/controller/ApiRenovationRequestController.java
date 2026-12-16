package com.ecoreno.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ecoreno.dto.CreateRenovationRequest;
import com.ecoreno.dto.ErrorResponse;
import com.ecoreno.dto.RenovationRequestResponse;
import com.ecoreno.dto.UpdateRenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationType;
import com.ecoreno.model.renovationrequest.Status;
import com.ecoreno.service.RenovationRequestService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Demandes de rénovation", description = "Création, consultation et suivi des demandes")
@ApiResponse(responseCode = "401", description = "Token absent, invalide ou expiré (réponse sans contenu)", content = @Content)
@RestController
@RequestMapping("/api/demandes")
public class ApiRenovationRequestController {

    private final RenovationRequestService renovationRequestService;

    public ApiRenovationRequestController(RenovationRequestService renovationRequestService) {
        this.renovationRequestService = renovationRequestService;
    }

    @Operation(summary = "Lister les demandes",
            description = "Les deux filtres sont facultatifs et peuvent être combinés. Sans filtre, toutes les demandes sont renvoyées.")
    @ApiResponse(responseCode = "200", description = "Liste des demandes, vide si aucune ne correspond", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Statut ou type de travaux inconnu",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject("{\"code\": 400, \"message\": \"No enum constant com.ecoreno.model.renovationrequest.Status.INCONNU\"}")))
    @GetMapping
    public List<RenovationRequestResponse> listRenovationRequests(
            @Parameter(description = "Garder seulement ce statut") @RequestParam(required = false) Status status,
            @Parameter(description = "Garder seulement ce type de travaux") @RequestParam(required = false) RenovationType renovationType) {
        List<RenovationRequest> renovationRequestList = renovationRequestService.filterListByStatusAndOrType(status, renovationType);
        List<RenovationRequestResponse> renovationResponseList = renovationRequestList.stream().map(renovationRequest -> RenovationRequestResponse.from(renovationRequest)).toList();
        return renovationResponseList;
    }

    @Operation(summary = "Créer une demande",
            description = "La référence est générée, le statut est RECUE et l'employé connecté devient le responsable de la demande.")
    @ApiResponse(responseCode = "201", description = "Demande créée", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Champ obligatoire absent ou client inconnu. Un JSON illisible ou un type de travaux inconnu renvoie aussi 400, mais sans ce format.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject("{\"code\": 400, \"message\": \"Client introuvable\"}")))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RenovationRequestResponse createRenovationRequest(@RequestBody @Valid CreateRenovationRequest createRenovationRequest, Authentication authentication) {
        RenovationRequest createdRenovation = renovationRequestService.createRenovationRequest(createRenovationRequest.description(), createRenovationRequest.renovationType(), createRenovationRequest.clientId(), authentication.getName());
        RenovationRequestResponse createdRenovationResponse = RenovationRequestResponse.from(createdRenovation);
        return createdRenovationResponse;
    }

    @Operation(summary = "Consulter une demande",
            description = "Tout employé connecté peut consulter une demande, même s'il n'en est pas responsable.")
    @ApiResponse(responseCode = "200", description = "Demande trouvée", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "L'identifiant n'est pas un UUID",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject("{\"code\": 400, \"message\": \"Invalid UUID string: abc\"}")))
    @ApiResponse(responseCode = "404", description = "Aucune demande avec cet identifiant",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject("{\"code\": 404, \"message\": \"Demande de rénovation introuvable\"}")))
    @GetMapping("/{id}")
    public RenovationRequestResponse getRenovationRequest(
            @Parameter(description = "Identifiant de la demande", example = "00000000-0000-0000-0000-000000000000") @PathVariable UUID id) {
        RenovationRequest renovationRequestById = renovationRequestService.findRenovationRequestById(id);
        RenovationRequestResponse renovationRequestByIdResponse = RenovationRequestResponse.from(renovationRequestById);
        return renovationRequestByIdResponse;
    }

    @Operation(summary = "Modifier une demande", description = """
            Réservé au responsable de la demande ou à un administrateur. Un champ absent n'est pas modifié.

            **Changements de statut autorisés :**
            - RECUE → EN_QUALIFICATION
            - EN_QUALIFICATION → DEVIS_ENVOYE ou REFUSEE
            - DEVIS_ENVOYE → PLANIFIEE ou REFUSEE
            - PLANIFIEE → TERMINEE

            **Montant estimé :** à partir de EN_QUALIFICATION, si la demande n'a pas de montant, le montant de base du type de travaux est appliqué.

            **Responsable :** seul un administrateur peut réassigner la demande, avec newResponsibleEmail.
            """)
    @ApiResponse(responseCode = "200", description = "Demande modifiée", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Changement de statut interdit, nouvel employé inconnu ou identifiant invalide. Un JSON illisible ou un statut inconnu renvoie aussi 400, mais sans ce format.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject("{\"code\": 400, \"message\": \"Modification du statut impossible\"}")))
    @ApiResponse(responseCode = "403", description = "L'employé connecté n'est ni responsable ni administrateur, ou tente de réassigner sans être administrateur",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject("{\"code\": 403, \"message\": \"Modification interdite\"}")))
    @ApiResponse(responseCode = "404", description = "Aucune demande avec cet identifiant",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject("{\"code\": 404, \"message\": \"Demande de rénovation introuvable\"}")))
    @PutMapping("/{id}")
    public RenovationRequestResponse updateRenovationRequest(
            @Parameter(description = "Identifiant de la demande", example = "00000000-0000-0000-0000-000000000000") @PathVariable UUID id,
            @RequestBody UpdateRenovationRequest updateRenovationRequest, Authentication authentication) {
        RenovationRequest updatedRenovation = renovationRequestService.updateRenovationRequest(id, updateRenovationRequest.status(), updateRenovationRequest.description(), updateRenovationRequest.estimatedAmount(), authentication.getName(), updateRenovationRequest.newResponsibleEmail());
        RenovationRequestResponse updatedRenovationResponse = RenovationRequestResponse.from(updatedRenovation);
        return updatedRenovationResponse;
    }
}
