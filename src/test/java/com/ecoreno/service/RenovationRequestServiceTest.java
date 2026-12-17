package com.ecoreno.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecoreno.exception.EmployeeUnknownBadRequestException;
import com.ecoreno.exception.RenovationRequestForbiddenException;
import com.ecoreno.exception.RenovationRequestNotFoundException;
import com.ecoreno.exception.RenovationRequestStatusTransitionBadRequestException;
import com.ecoreno.model.client.Client;
import com.ecoreno.model.employee.Employee;
import com.ecoreno.model.employee.Role;
import com.ecoreno.model.renovationrequest.RenovationRequest;
import com.ecoreno.model.renovationrequest.RenovationType;
import com.ecoreno.model.renovationrequest.Status;
import com.ecoreno.repository.ClientRepository;
import com.ecoreno.repository.EmployeeRepository;
import com.ecoreno.repository.RenovationRequestRepository;

@ExtendWith(MockitoExtension.class)
public class RenovationRequestServiceTest {

    @Mock
    private RenovationRequestRepository renovationRequestRepository;
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private EmployeeRepository employeeRepository;

    private RenovationRequestService renovationRequestService;
    private Client clientOne = new Client("Lucas Petit", "lucas.petit@example.com", "0656789012",
            "14 rue des Mimosas, 66000 Perpignan");
    private Client clientTwo = new Client("Emma Laurent", "emma.laurent@example.com", "0678901234",
            "32 avenue Jean Jaurès, 34000 Montpellier");
    private Employee employeeOne = new Employee("Nicolas Bernard", "nicolas.bernard@ecoreno.test", "goodPassword",
            Role.EMPLOYE);
    private Employee employeeTwo = new Employee("Julie Moreau", "julie.moreau@ecoreno.test", "goodPassword",
            Role.ADMIN);
    private RenovationRequest renovationRequestOne = new RenovationRequest("REQ-2026-11-008",
            "Isolation des murs intérieurs d'une maison de 95 m² avec pose de panneaux isolants thermiques.",
            RenovationType.ISOLATION, clientOne, employeeTwo);
    private RenovationRequest renovationRequestTwo = new RenovationRequest("REQ-2026-11-009",
            "Remplacement d'un ancien système de chauffage électrique par une pompe à chaleur air-air réversible.",
            RenovationType.CHAUFFAGE, clientTwo, employeeOne);
    private String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-"));
    private String prefixTest = "REQ-" + date;

    @BeforeEach
    void setUp() {
        renovationRequestService = new RenovationRequestService(renovationRequestRepository, clientRepository,
                employeeRepository);
    }

    @Test
    void returnsAllRenovationRequest() {
        when(renovationRequestRepository.findAll()).thenReturn(List.of(renovationRequestOne, renovationRequestTwo));

        List<RenovationRequest> result = renovationRequestService.filterListByStatusAndOrType(null, null);

        assertThat(result).containsExactly(renovationRequestOne, renovationRequestTwo);
    }

    @Test
    void returnsRenovationsRequestFilteredByStatus() {
        when(renovationRequestRepository.findByStatus(Status.RECUE))
                .thenReturn(List.of(renovationRequestOne, renovationRequestTwo));

        List<RenovationRequest> result = renovationRequestService.filterListByStatusAndOrType(Status.RECUE, null);

        assertThat(result).containsExactly(renovationRequestOne, renovationRequestTwo);
    }

    @Test
    void returnsRenovationRequestFilteredByType() {
        when(renovationRequestRepository.findByRenovationType(RenovationType.CHAUFFAGE))
                .thenReturn(List.of(renovationRequestTwo));

        List<RenovationRequest> result = renovationRequestService.filterListByStatusAndOrType(null,
                RenovationType.CHAUFFAGE);

        assertThat(result).containsExactly(renovationRequestTwo);
    }

    @Test
    void returnsRenovationsRequestFilteredByStatusAndType() {
        when(renovationRequestRepository.findByStatusAndRenovationType(Status.RECUE, RenovationType.CHAUFFAGE))
                .thenReturn(List.of(renovationRequestTwo));

        List<RenovationRequest> result = renovationRequestService.filterListByStatusAndOrType(Status.RECUE,
                RenovationType.CHAUFFAGE);

        assertThat(result).containsExactly(renovationRequestTwo);
    }

    @Test
    void returnsGeneratedReference() {
        when(renovationRequestRepository.countByReferenceStartingWith(prefixTest)).thenReturn(3L);

        String result = renovationRequestService.generateReference();

        assertThat(result).isEqualTo(prefixTest + "004");
    }

    @Test
    void returnsCreatedRenovationRequest() {
        UUID clientId = UUID.randomUUID();
        when(clientRepository.findById(clientId)).thenReturn(Optional.of(clientOne));
        when(employeeRepository.findByEmail("julie.moreau@ecoreno.test")).thenReturn(Optional.of(employeeTwo));
        when(renovationRequestRepository.save(any(RenovationRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RenovationRequest result = renovationRequestService.createRenovationRequest("Description Test",
                RenovationType.ISOLATION, clientId, "julie.moreau@ecoreno.test");

        assertThat(result.getStatus()).isEqualTo(Status.RECUE);
        assertThat(result.getClient()).isEqualTo(clientOne);
        assertThat(result.getEmployee()).isEqualTo(employeeTwo);
        assertThat(result.getDescription()).isEqualTo("Description Test");
        assertThat(result.getRenovationType()).isEqualTo(RenovationType.ISOLATION);
        assertThat(result.getReference()).isEqualTo(prefixTest + "001");
    }

    @Test
    void throwsIllegalArgumentExceptionWhenClientDoesNotExist() {
        UUID clientId = UUID.randomUUID();
        when(clientRepository.findById(clientId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> renovationRequestService.createRenovationRequest("Description Test",
                RenovationType.ISOLATION, clientId, "julie.moreau@ecoreno.test"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void returnsRenovationRequestWhenFindById() {
        UUID renovationRequestId = UUID.randomUUID();
        when(renovationRequestRepository.findById(renovationRequestId)).thenReturn(Optional.of(renovationRequestOne));

        RenovationRequest result = renovationRequestService.findRenovationRequestById(renovationRequestId);

        assertThat(result).isSameAs(renovationRequestOne);
    }

    @Test
    void throwsRenovationRequestNotFoundExceptionWhenRenovationRequestIdUnknown() {
        UUID renovationRequestId = UUID.randomUUID();
        when(renovationRequestRepository.findById(renovationRequestId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> renovationRequestService.findRenovationRequestById(renovationRequestId))
                .isInstanceOf(RenovationRequestNotFoundException.class);
    }

    @Test
    void returnsUpdatedRenovationRequestWhenEmployeeIsResponsible() {
        UUID renovationRequestId = UUID.randomUUID();
        when(renovationRequestRepository.findById(renovationRequestId)).thenReturn(Optional.of(renovationRequestTwo));
        when(employeeRepository.findByEmail(employeeOne.getEmail())).thenReturn(Optional.of(employeeOne));
        when(renovationRequestRepository.save(any(RenovationRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RenovationRequest result = renovationRequestService.updateRenovationRequest(renovationRequestId,
                Status.EN_QUALIFICATION, "Modification test de la description", new BigDecimal("1500.00"),
                "nicolas.bernard@ecoreno.test", null);

        assertThat(result.getStatus()).isEqualTo(Status.EN_QUALIFICATION);
        assertThat(result.getDescription()).isEqualTo("Modification test de la description");
        assertThat(result.getEstimatedAmount()).isEqualTo(new BigDecimal("1500.00"));
    }

    @Test
    void throwsRenovationRequestForbiddenExceptionWhenEmployeeIsNotResponsible() {
        UUID renovationRequestId = UUID.randomUUID();
        when(renovationRequestRepository.findById(renovationRequestId)).thenReturn(Optional.of(renovationRequestOne));
        when(employeeRepository.findByEmail(employeeOne.getEmail())).thenReturn(Optional.of(employeeOne));

        assertThatThrownBy(() -> renovationRequestService.updateRenovationRequest(renovationRequestId,
                Status.EN_QUALIFICATION, "Modification test de la description", new BigDecimal("1500.00"),
                "nicolas.bernard@ecoreno.test", null)).isInstanceOf(RenovationRequestForbiddenException.class);
    }

    @Test
    void returnsUpdatedRenovationRequestWhenEmployeeIsAdmin() {
        UUID renovationRequestId = UUID.randomUUID();
        when(renovationRequestRepository.findById(renovationRequestId)).thenReturn(Optional.of(renovationRequestTwo));
        when(employeeRepository.findByEmail(employeeTwo.getEmail())).thenReturn(Optional.of(employeeTwo));
        when(renovationRequestRepository.save(any(RenovationRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RenovationRequest result = renovationRequestService.updateRenovationRequest(renovationRequestId,
                Status.EN_QUALIFICATION, "Modification test de la description", new BigDecimal("1500.00"),
                "julie.moreau@ecoreno.test", null);

        assertThat(result.getStatus()).isEqualTo(Status.EN_QUALIFICATION);
        assertThat(result.getDescription()).isEqualTo("Modification test de la description");
        assertThat(result.getEstimatedAmount()).isEqualTo(new BigDecimal("1500.00"));
    }

    @Test
    void throwsRenovationRequestStatusTransitionBadRequestExceptionWhenTransitionIsNotAllowed() {
        UUID renovationRequestId = UUID.randomUUID();
        when(renovationRequestRepository.findById(renovationRequestId)).thenReturn(Optional.of(renovationRequestTwo));
        when(employeeRepository.findByEmail(employeeOne.getEmail())).thenReturn(Optional.of(employeeOne));

        assertThatThrownBy(() -> renovationRequestService.updateRenovationRequest(renovationRequestId, Status.PLANIFIEE,
                "Modification test de la description", new BigDecimal("1500.00"), "nicolas.bernard@ecoreno.test", null))
                .isInstanceOf(RenovationRequestStatusTransitionBadRequestException.class);
    }

    @Test
    void returnsOkWhenEmployeeIsChangeOnRenovationRequest() {
        UUID renovationRequestId = UUID.randomUUID();
        when(renovationRequestRepository.findById(renovationRequestId)).thenReturn(Optional.of(renovationRequestTwo));
        when(employeeRepository.findByEmail(employeeTwo.getEmail())).thenReturn(Optional.of(employeeTwo));
        when(renovationRequestRepository.save(any(RenovationRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RenovationRequest result = renovationRequestService.updateRenovationRequest(renovationRequestId,
            null,null, null,
                "julie.moreau@ecoreno.test", "julie.moreau@ecoreno.test");

        assertThat(result.getEmployee().getEmail()).isEqualTo("julie.moreau@ecoreno.test");
    }

    @Test
    void throwsRenovationRequestForbiddenExceptionWhenEmployeeIsNotAdmin() {
        UUID renovationRequestId = UUID.randomUUID();
        when(renovationRequestRepository.findById(renovationRequestId)).thenReturn(Optional.of(renovationRequestTwo));
        when(employeeRepository.findByEmail(employeeOne.getEmail())).thenReturn(Optional.of(employeeOne));

        assertThatThrownBy(() -> renovationRequestService.updateRenovationRequest(renovationRequestId, null, null, null, "nicolas.bernard@ecoreno.test", "julie.moreau@ecoreno.test"))
        .isInstanceOf(RenovationRequestForbiddenException.class);
    }

    @Test
    void throwsEmployeeUnknownBadRequestException() {
        UUID renovationRequestId = UUID.randomUUID();
        when(renovationRequestRepository.findById(renovationRequestId)).thenReturn(Optional.of(renovationRequestTwo));
        when(employeeRepository.findByEmail(employeeTwo.getEmail())).thenReturn(Optional.of(employeeTwo));
        when(employeeRepository.findByEmail("inconnu.test@ecoreno.test")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> renovationRequestService.updateRenovationRequest(renovationRequestId, null, null, null, "julie.moreau@ecoreno.test", "inconnu.test@ecoreno.test"))
        .isInstanceOf(EmployeeUnknownBadRequestException.class);
    }

    @Test
    void returnsAmountBaseWhenNoAmountIsPutInRequestAndStatusIsNotRecue() {
        UUID renovationRequestId = UUID.randomUUID();
        when(renovationRequestRepository.findById(renovationRequestId)).thenReturn(Optional.of(renovationRequestTwo));
        when(employeeRepository.findByEmail(employeeTwo.getEmail())).thenReturn(Optional.of(employeeTwo));
        when(renovationRequestRepository.save(any(RenovationRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RenovationRequest result = renovationRequestService.updateRenovationRequest(renovationRequestId,
                Status.EN_QUALIFICATION, "Modification test de la description", null,
                "julie.moreau@ecoreno.test", null);

        assertThat(result.getEstimatedAmount()).isEqualTo(new BigDecimal("1000.00"));
    }
}

