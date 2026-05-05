package com.agrotech.api.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.agrotech.api.dto.common.EventoTrazabilidadRequest;
import com.agrotech.api.entity.Cultivo;
import com.agrotech.api.entity.Finca;
import com.agrotech.api.entity.Lote;
import com.agrotech.api.repository.CultivoRepository;
import com.agrotech.api.repository.EventoTrazabilidadRepository;
import com.agrotech.api.repository.FincaRepository;
import com.agrotech.api.repository.LoteRepository;
import com.agrotech.api.service.TrazabilidadService;

@Configuration
public class DemoDataSeeder {

    @Bean
    CommandLineRunner seedDemoData(
            FincaRepository fincaRepository,
            CultivoRepository cultivoRepository,
            LoteRepository loteRepository,
            EventoTrazabilidadRepository eventoTrazabilidadRepository,
            TrazabilidadService trazabilidadService) {
        return args -> {
            seedCoreCatalog(fincaRepository, cultivoRepository, loteRepository);
            seedTraceability(eventoTrazabilidadRepository, loteRepository, trazabilidadService);
        };
    }

    private void seedCoreCatalog(
            FincaRepository fincaRepository,
            CultivoRepository cultivoRepository,
            LoteRepository loteRepository) {
        if (fincaRepository.count() == 0) {
            List<Finca> fincas = fincaRepository.saveAll(List.of(
                    Finca.builder()
                            .nombre("Finca El Mirador")
                            .ubicacion("Rionegro, Antioquia")
                            .propietario("Carlos Mendoza")
                            .build(),
                    Finca.builder()
                            .nombre("Hacienda La Esperanza")
                            .ubicacion("Palmira, Valle del Cauca")
                            .propietario("Luisa Herrera")
                            .build(),
                    Finca.builder()
                            .nombre("AgroCampo Norte")
                            .ubicacion("Tunja, Boyaca")
                            .propietario("Jorge Ramirez")
                            .build()
            ));

            if (cultivoRepository.count() == 0) {
                List<Cultivo> cultivos = cultivoRepository.saveAll(List.of(
                        Cultivo.builder()
                                .nombre("Tomate Cherry")
                                .tipo("Hortaliza")
                                .fechaSiembra(LocalDate.parse("2026-04-20"))
                                .estado("Activo")
                                .finca(fincas.get(0))
                                .build(),
                        Cultivo.builder()
                                .nombre("Cafe Supremo")
                                .tipo("Cafe")
                                .fechaSiembra(LocalDate.parse("2026-02-10"))
                                .estado("En crecimiento")
                                .finca(fincas.get(0))
                                .build(),
                        Cultivo.builder()
                                .nombre("Cana Panelera")
                                .tipo("Cana")
                                .fechaSiembra(LocalDate.parse("2026-01-15"))
                                .estado("Activo")
                                .finca(fincas.get(1))
                                .build(),
                        Cultivo.builder()
                                .nombre("Papa Pastusa")
                                .tipo("Tuberculo")
                                .fechaSiembra(LocalDate.parse("2026-03-05"))
                                .estado("Activo")
                                .finca(fincas.get(2))
                                .build()
                ));

                if (loteRepository.count() == 0) {
                    loteRepository.saveAll(List.of(
                            Lote.builder()
                                    .codigo("LT-001")
                                    .cultivo(cultivos.get(0))
                                    .area(new BigDecimal("2.50"))
                                    .fechaCreacion(LocalDate.parse("2026-05-01"))
                                    .estado("En produccion")
                                    .build(),
                            Lote.builder()
                                    .codigo("LT-002")
                                    .cultivo(cultivos.get(0))
                                    .area(new BigDecimal("1.80"))
                                    .fechaCreacion(LocalDate.parse("2026-05-02"))
                                    .estado("Disponible")
                                    .build(),
                            Lote.builder()
                                    .codigo("CF-101")
                                    .cultivo(cultivos.get(1))
                                    .area(new BigDecimal("4.20"))
                                    .fechaCreacion(LocalDate.parse("2026-04-28"))
                                    .estado("En produccion")
                                    .build(),
                            Lote.builder()
                                    .codigo("CP-201")
                                    .cultivo(cultivos.get(2))
                                    .area(new BigDecimal("6.75"))
                                    .fechaCreacion(LocalDate.parse("2026-04-18"))
                                    .estado("En cosecha")
                                    .build(),
                            Lote.builder()
                                    .codigo("PP-301")
                                    .cultivo(cultivos.get(3))
                                    .area(new BigDecimal("3.40"))
                                    .fechaCreacion(LocalDate.parse("2026-04-30"))
                                    .estado("En produccion")
                                    .build()
                    ));
                }
            }
        }
    }

    private void seedTraceability(
            EventoTrazabilidadRepository eventoTrazabilidadRepository,
            LoteRepository loteRepository,
            TrazabilidadService trazabilidadService) {
        if (eventoTrazabilidadRepository.count() > 0 || loteRepository.count() == 0) {
            return;
        }

        List<Lote> lotes = loteRepository.findAll();
        Lote lote1 = getLoteByCode(lotes, "LT-001");
        Lote lote2 = getLoteByCode(lotes, "LT-002");
        Lote lote3 = getLoteByCode(lotes, "CF-101");
        Lote lote4 = getLoteByCode(lotes, "CP-201");
        Lote lote5 = getLoteByCode(lotes, "PP-301");

        List<EventoTrazabilidadRequest> events = List.of(
                event(lote1.getId(), "Siembra", "Siembra inicial de tomate cherry con semillas certificadas.", "Ing. Laura Gomez", "2026-05-01T08:00:00"),
                event(lote1.getId(), "Riego", "Riego por goteo programado en bloque norte.", "Operario Juan Perez", "2026-05-02T06:30:00"),
                event(lote1.getId(), "Fertilizacion", "Aplicacion de fertilizante organico rico en potasio.", "Ing. Laura Gomez", "2026-05-03T09:15:00"),
                event(lote2.getId(), "Preparacion", "Adecuacion del suelo y nivelacion del lote.", "Tecnico Andres Rojas", "2026-05-02T07:45:00"),
                event(lote2.getId(), "Control fitosanitario", "Monitoreo preventivo de plagas sin hallazgos criticos.", "Ing. Sara Melo", "2026-05-04T10:20:00"),
                event(lote3.getId(), "Poda", "Poda de mantenimiento en cultivo de cafe supremo.", "Capataz Miguel Torres", "2026-04-29T11:00:00"),
                event(lote3.getId(), "Fertilizacion", "Aplicacion foliar para fortalecimiento vegetativo.", "Ing. Paula Castro", "2026-05-01T15:10:00"),
                event(lote4.getId(), "Cosecha", "Inicio de corte selectivo de cana panelera madura.", "Jefe de cosecha Diego Ruiz", "2026-05-03T05:40:00"),
                event(lote4.getId(), "Transporte", "Traslado del material cosechado al centro de acopio.", "Logistica Maria Velez", "2026-05-03T14:25:00"),
                event(lote5.getId(), "Siembra", "Siembra mecanizada de papa pastusa en surcos controlados.", "Ing. Felipe Naranjo", "2026-04-30T08:35:00"),
                event(lote5.getId(), "Riego", "Primer ciclo de riego posterior a la siembra.", "Operaria Lina Cifuentes", "2026-05-01T06:10:00"),
                event(lote5.getId(), "Inspeccion", "Inspeccion tecnica con buen prendimiento del cultivo.", "Ing. Felipe Naranjo", "2026-05-04T16:00:00")
        );

        for (EventoTrazabilidadRequest event : events) {
            trazabilidadService.registerEvent(event);
        }
    }

    private EventoTrazabilidadRequest event(
            Long loteId,
            String tipoEvento,
            String descripcion,
            String responsable,
            String fechaEvento) {
        return new EventoTrazabilidadRequest(
                loteId,
                tipoEvento,
                descripcion,
                responsable,
                LocalDateTime.parse(fechaEvento)
        );
    }

    private Lote getLoteByCode(List<Lote> lotes, String codigo) {
        return lotes.stream()
                .filter(lote -> codigo.equalsIgnoreCase(lote.getCodigo()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No existe el lote esperado: " + codigo));
    }
}
