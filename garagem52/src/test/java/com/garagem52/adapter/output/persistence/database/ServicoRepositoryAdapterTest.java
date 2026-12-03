
package com.garagem52.adapter.output.persistence.database;

import com.garagem52.adapter.output.persistence.entity.ServicoEntity;
import com.garagem52.adapter.output.persistence.mapper.ServicoMapper;
import com.garagem52.adapter.output.persistence.repository.MongoServicoRepository;
import com.garagem52.domain.model.Servico;
import com.garagem52.domain.utils.enums.ServicoStatus;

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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicoRepositoryAdapterTest {

    @Mock
    private MongoServicoRepository repository;

    @Mock
    private ServicoMapper mapper;

    @InjectMocks
    private ServicoRepositoryAdapter adapter;

    @Test
    void deveSalvarServico() {

        Servico domain = Servico.builder()
                .id("1")
                .status(ServicoStatus.NAO_INICIADO)
                .build();

        ServicoEntity entity = ServicoEntity.builder()
                .id("1")
                .status(ServicoStatus.NAO_INICIADO.name())
                .build();

        when(mapper.toEntity(domain)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(domain);

        Servico result = adapter.save(domain);

        assertNotNull(result);
        assertEquals(ServicoStatus.NAO_INICIADO, result.getStatus());

        verify(repository).save(entity);
    }

    @Test
    void deveBuscarPorId() {

        Servico domain = Servico.builder()
                .id("1")
                .status(ServicoStatus.NAO_INICIADO)
                .build();

        ServicoEntity entity = ServicoEntity.builder()
                .id("1")
                .status(ServicoStatus.NAO_INICIADO.name())
                .build();

        when(repository.findById("1"))
                .thenReturn(Optional.of(entity));

        when(mapper.toDomain(entity)).thenReturn(domain);

        Optional<Servico> result = adapter.findById("1");

        assertTrue(result.isPresent());
        assertEquals("1", result.get().getId());
        assertEquals(
                ServicoStatus.NAO_INICIADO,
                result.get().getStatus()
        );
    }

    @Test
    void deveBuscarTodos() {

        Pageable pageable = PageRequest.of(0, 10);

        Servico domain = Servico.builder()
                .id("1")
                .status(ServicoStatus.NAO_INICIADO)
                .build();

        ServicoEntity entity = ServicoEntity.builder()
                .id("1")
                .status(ServicoStatus.NAO_INICIADO.name())
                .build();

        when(repository.findAll(pageable))
                .thenReturn(new PageImpl<>(
                        List.of(entity), pageable, 1
                ));

        when(mapper.toDomain(entity)).thenReturn(domain);

        Page<Servico> result = adapter.findAll(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getNumberOfElements());
        assertEquals("1", result.getContent().get(0).getId());

        verify(repository).findAll(pageable);
    }

    @Test
    void deveBuscarPorVeiculoId() {

        Servico domain = Servico.builder()
                .id("1")
                .veiculoId("v1")
                .build();

        ServicoEntity entity = ServicoEntity.builder()
                .id("1")
                .veiculoId("v1")
                .build();

        when(repository.findByVeiculoId("v1"))
                .thenReturn(List.of(entity));

        when(mapper.toDomain(entity)).thenReturn(domain);

        List<Servico> result = adapter.findByVeiculoId("v1");

        assertEquals(1, result.size());
        assertEquals("v1", result.get(0).getVeiculoId());
    }

    @Test
    void deveBuscarPorStatus() {

        String status = ServicoStatus.SERVICO_CONCLUIDO.name();

        Servico domain = Servico.builder()
                .id("1")
                .status(ServicoStatus.SERVICO_CONCLUIDO)
                .build();

        ServicoEntity entity = ServicoEntity.builder()
                .id("1")
                .status(status)
                .build();

        when(repository.findByStatus(status))
                .thenReturn(List.of(entity));

        when(mapper.toDomain(entity)).thenReturn(domain);

        List<Servico> result = adapter.findByStatus(status);

        assertEquals(1, result.size());
        assertEquals(
                ServicoStatus.SERVICO_CONCLUIDO,
                result.get(0).getStatus()
        );
    }

    @Test
    void deveDeletarPorId() {

        adapter.deleteById("1");

        verify(repository).deleteById("1");
    }
}