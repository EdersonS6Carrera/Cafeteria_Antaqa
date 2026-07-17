package com.antaqa.cafe.service.impl;

import com.antaqa.cafe.dto.TurnoCajaDto;
import com.antaqa.cafe.entity.EstadoTurno;
import com.antaqa.cafe.entity.TurnoCaja;
import com.antaqa.cafe.entity.Usuario;
import com.antaqa.cafe.repository.PagoRepository;
import com.antaqa.cafe.repository.TurnoCajaRepository;
import com.antaqa.cafe.repository.UsuarioRepository;
import com.antaqa.cafe.service.TurnoCajaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class TurnoCajaServiceImpl implements TurnoCajaService {

    @Autowired
    private TurnoCajaRepository turnRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PagoRepository pagoRepository;

    @Override
    public TurnoCajaDto openTurn(BigDecimal montoApertura, String cashierUsername) {
        Usuario cajero = usuarioRepository.findByUsername(cashierUsername)
                .orElseThrow(() -> new RuntimeException("Cajero no encontrado: " + cashierUsername));

        if (!cajero.getActivo() || !cajero.getRol().getNombre().equals("CAJERO") && !cajero.getRol().getNombre().equals("ADMINISTRADOR")) {
            throw new RuntimeException("El usuario no tiene permisos de cajero.");
        }

        // Check if there is an active turn for this cashier
        Optional<TurnoCaja> activeTurn = turnRepository.findActiveTurnByCajero(cajero.getIdUsuario());
        if (activeTurn.isPresent()) {
            throw new RuntimeException("El cajero ya tiene un turno abierto.");
        }

        TurnoCaja turn = TurnoCaja.builder()
                .cajero(cajero)
                .montoApertura(montoApertura)
                .estado(EstadoTurno.ABIERTO)
                .fechaHoraApertura(LocalDateTime.now())
                .build();

        return mapToDto(turnRepository.save(turn));
    }

    @Override
    public TurnoCajaDto closeTurn(Long idTurnoCaja, BigDecimal montoCierre) {
        TurnoCaja turn = turnRepository.findById(idTurnoCaja)
                .orElseThrow(() -> new RuntimeException("Turno no encontrado con id: " + idTurnoCaja));

        if (turn.getEstado() != EstadoTurno.ABIERTO) {
            throw new RuntimeException("El turno no está abierto.");
        }

        if (montoCierre.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("El monto de cierre no puede ser menor a cero.");
        }

        turn.setEstado(EstadoTurno.CERRADO);
        turn.setMontoCierre(montoCierre);
        turn.setFechaHoraCierre(LocalDateTime.now());

        return mapToDto(turnRepository.save(turn));
    }

    @Override
    public TurnoCajaDto findActiveTurn(String cashierUsername) {
        Usuario cajero = usuarioRepository.findByUsername(cashierUsername)
                .orElseThrow(() -> new RuntimeException("Cajero no encontrado: " + cashierUsername));

        return turnRepository.findActiveTurnByCajero(cajero.getIdUsuario())
                .map(this::mapToDto)
                .orElse(null); // Return null if no active turn, front will redirect to "open box" view
    }

    @Override
    public BigDecimal getExpectedCierre(Long idTurnoCaja) {
        TurnoCaja turn = turnRepository.findById(idTurnoCaja)
                .orElseThrow(() -> new RuntimeException("Turno no encontrado con id: " + idTurnoCaja));

        BigDecimal totalPagos = pagoRepository.findByTurnoCajaIdTurnoCaja(idTurnoCaja).stream()
                .map(p -> p.getMonto())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return turn.getMontoApertura().add(totalPagos);
    }

    @Override
    public List<TurnoCajaDto> findAll() {
        return turnRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private TurnoCajaDto mapToDto(TurnoCaja turn) {
        return TurnoCajaDto.builder()
                .idTurnoCaja(turn.getIdTurnoCaja())
                .idCajero(turn.getCajero().getIdUsuario())
                .cajeroNombres(turn.getCajero().getNombres() + " " + turn.getCajero().getApellidos())
                .fechaHoraApertura(turn.getFechaHoraApertura())
                .montoApertura(turn.getMontoApertura())
                .fechaHoraCierre(turn.getFechaHoraCierre())
                .montoCierre(turn.getMontoCierre())
                .estado(turn.getEstado().name())
                .build();
    }
}
