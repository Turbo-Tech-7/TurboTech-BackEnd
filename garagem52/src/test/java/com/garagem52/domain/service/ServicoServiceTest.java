
package com.garagem52.domain.service;

import com.garagem52.adapter.input.dto.request.CreateServicoRequestDTO;
import com.garagem52.adapter.input.dto.response.ServicoResponseDTO;
import com.garagem52.adapter.output.persistence.mapper.ServicoMapper;
import com.garagem52.domain.exception.servico.ServicoNotFoundException;
import com.garagem52.domain.exception.servico.StatusServicoInvalidoException;
import com.garagem52.domain.model.Servico;
import com.garagem52.domain.model.Orcamento;
import com.garagem52.domain.utils.enums.ServicoStatus;
import com.garagem52.ports.output.ServicoOutputPort;
import com.garagem52.ports.output.OrcamentoOutputPort;
import com.garagem52.ports.output.ServicoStatusEventPublisherPort;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ServicoService")
class ServicoServiceTest {

    @Mock
    private ServicoOutputPort servicoOutputPort;

    @Mock
    private OrcamentoOutputPort orcamentoOutputPort;

    @Mock
    private ServicoMapper mapper;

    @Mock
    private ServicoStatusEventPublisherPort statusEventPublisher;

    @InjectMocks
    private ServicoService servicoService;

    private Servico servico;
    private ServicoResponseDTO responseDTO;
    private CreateServicoRequestDTO request;

    @BeforeEach
    void setUp() {

        servico = Servico.builder()
                .id("s1")
                .veiculoId("v1")
                .servicoOrcado("Revisão")
                .status(ServicoStatus.NAO_INICIADO)
                .build();

        responseDTO = ServicoResponseDTO.builder()
                .id("s1")
                .status(ServicoStatus.NAO_INICIADO.name())
                .build();

        request = new CreateServicoRequestDTO();
        request.setVeiculoId("v1");
        request.setServicoOrcado("Revisão");
        request.setDescricaoProblema("Barulho no motor");
    }

    @Test
    @DisplayName("criar: persiste serviço com status NAO_INICIADO")
    void criar_devePersistirComStatusNaoIniciado() {

        when(servicoOutputPort.save(any(Servico.class)))
                .thenReturn(servico);

        when(mapper.toResponseDTO(servico))
                .thenReturn(responseDTO);

        ServicoResponseDTO result =
                servicoService.criar(request);

        assertThat(result.getStatus())
                .isEqualTo(ServicoStatus.NAO_INICIADO.name());

        verify(servicoOutputPort).save(argThat(s ->
                s.getStatus() == ServicoStatus.NAO_INICIADO
        ));
    }

    @Test
    @DisplayName("findById: retorna DTO quando encontrado")
    void findById_deveRetornarDTO_quandoExiste() {

        when(servicoOutputPort.findById("s1"))
                .thenReturn(Optional.of(servico));

        when(mapper.toResponseDTO(servico))
                .thenReturn(responseDTO);

        ServicoResponseDTO result =
                servicoService.findById("s1");

        assertThat(result.getId()).isEqualTo("s1");
    }

    @Test
    @DisplayName("findById: lança exceção quando não encontrado")
    void findById_deveLancarException_quandoNaoExiste() {

        when(servicoOutputPort.findById("x"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicoService.findById("x"))
                .isInstanceOf(ServicoNotFoundException.class);
    }

    @Test
    @DisplayName("findAll: retorna serviços paginados")
    void findAll_deveRetornarListaCompleta() {

        Pageable pageable = PageRequest.of(0, 10);

        when(servicoOutputPort.findAll(pageable))
                .thenReturn(new PageImpl<>(
                        List.of(servico), pageable, 1
                ));

        when(mapper.toResponseDTO(servico))
                .thenReturn(responseDTO);

        Page<ServicoResponseDTO> result =
                servicoService.findAll(pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0))
                .isEqualTo(responseDTO);

        verify(servicoOutputPort).findAll(pageable);
    }

    @Test
    @DisplayName("findByVeiculoId: retorna serviços filtrados")
    void findByVeiculoId_deveRetornarListaFiltrada() {

        when(servicoOutputPort.findByVeiculoId("v1"))
                .thenReturn(List.of(servico));

        when(mapper.toResponseDTO(servico))
                .thenReturn(responseDTO);

        List<ServicoResponseDTO> result =
                servicoService.findByVeiculoId("v1");

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("updateStatus: atualiza status e salva")
    void updateStatus_deveAtualizarStatusESalvar() {

        ServicoResponseDTO atualizado =
                ServicoResponseDTO.builder()
                        .id("s1")
                        .status(ServicoStatus.SERVICO_CONCLUIDO.name())
                        .build();

        when(servicoOutputPort.findById("s1"))
                .thenReturn(Optional.of(servico));

        when(servicoOutputPort.save(any(Servico.class)))
                .thenReturn(servico);

        when(orcamentoOutputPort.findByServicoId("s1"))
                .thenReturn(List.of());

        when(mapper.toResponseDTO(servico))
                .thenReturn(atualizado);

        ServicoResponseDTO result =
                servicoService.updateStatus(
                        "s1", "servico_concluido"
                );

        assertThat(result.getStatus())
                .isEqualTo(ServicoStatus.SERVICO_CONCLUIDO.name());

        verify(servicoOutputPort).save(argThat(s ->
                s.getStatus() == ServicoStatus.SERVICO_CONCLUIDO
        ));

        verifyNoInteractions(statusEventPublisher);
    }

    @Test
    @DisplayName("updateStatus: lança exceção quando não encontrado")
    void updateStatus_deveLancarException_quandoNaoExiste() {

        when(servicoOutputPort.findById("x"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                servicoService.updateStatus("x", "SERVICO_CONCLUIDO")
        ).isInstanceOf(ServicoNotFoundException.class);

        verify(servicoOutputPort, never()).save(any());
        verifyNoInteractions(statusEventPublisher);
    }

    @Test
    @DisplayName("updateStatus: rejeita status inválido")
    void updateStatus_deveLancarException_quandoStatusInvalido() {

        when(servicoOutputPort.findById("s1"))
                .thenReturn(Optional.of(servico));

        assertThatThrownBy(() ->
                servicoService.updateStatus("s1", "INVALIDO")
        ).isInstanceOf(StatusServicoInvalidoException.class);

        verify(servicoOutputPort, never()).save(any());
        verifyNoInteractions(statusEventPublisher);
    }

    @Test
    @DisplayName("updateStatus: publica evento quando existe orçamento com email")
    void updateStatus_devePublicarEvento() {

        Orcamento orcamento = mock(Orcamento.class);

        when(orcamento.getEmailCliente())
                .thenReturn("cliente@teste.com");

        when(servicoOutputPort.findById("s1"))
                .thenReturn(Optional.of(servico));

        when(servicoOutputPort.save(any(Servico.class)))
                .thenReturn(servico);

        when(orcamentoOutputPort.findByServicoId("s1"))
                .thenReturn(List.of(orcamento));

        when(mapper.toResponseDTO(servico))
                .thenReturn(responseDTO);

        servicoService.updateStatus("s1", "EM_ANDAMENTO");

        assertThat(servico.getStatus())
                .isEqualTo(ServicoStatus.EM_ANDAMENTO);

        verify(statusEventPublisher)
                .publicarStatusAtualizado(servico, orcamento);
    }

    @Test
    @DisplayName("updateStatus: falha na mensageria não impede atualização")
    void updateStatus_deveSalvarMesmoQuandoPublicacaoFalhar() {

        Orcamento orcamento = mock(Orcamento.class);

        when(orcamento.getEmailCliente())
                .thenReturn("cliente@teste.com");

        when(servicoOutputPort.findById("s1"))
                .thenReturn(Optional.of(servico));

        when(servicoOutputPort.save(any(Servico.class)))
                .thenReturn(servico);

        when(orcamentoOutputPort.findByServicoId("s1"))
                .thenReturn(List.of(orcamento));

        when(mapper.toResponseDTO(servico))
                .thenReturn(responseDTO);

        doThrow(new RuntimeException("RabbitMQ indisponível"))
                .when(statusEventPublisher)
                .publicarStatusAtualizado(servico, orcamento);

        ServicoResponseDTO result =
                servicoService.updateStatus("s1", "EM_ANDAMENTO");

        assertThat(result).isNotNull();

        assertThat(servico.getStatus())
                .isEqualTo(ServicoStatus.EM_ANDAMENTO);

        verify(servicoOutputPort).save(servico);

        verify(statusEventPublisher)
                .publicarStatusAtualizado(servico, orcamento);
    }

    @Test
    @DisplayName("delete: deleta quando encontrado")
    void delete_deveDeletar_quandoExiste() {

        when(servicoOutputPort.findById("s1"))
                .thenReturn(Optional.of(servico));

        servicoService.delete("s1");

        verify(servicoOutputPort).deleteById("s1");
    }

    @Test
    @DisplayName("delete: lança exceção quando não encontrado")
    void delete_deveLancarException_quandoNaoExiste() {

        when(servicoOutputPort.findById("x"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicoService.delete("x"))
                .isInstanceOf(ServicoNotFoundException.class);

        verify(servicoOutputPort, never()).deleteById(any());
    }
}