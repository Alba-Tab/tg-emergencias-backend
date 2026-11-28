package com.uem.ambulancias.emergencias.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.uem.ambulancias.emergencias.service.AsignadorDeIncidentes.Esperando;
import com.uem.ambulancias.protocolo.domain.Prioridad;

/** A quién se le ofrece primero una unidad que se libera. */
@Tag("PB-43")
class OrdenDeAtencionTest {

	private static List<Long> ordenar(Esperando... casos) {
		List<Esperando> lista = new ArrayList<>(List.of(casos));
		lista.sort(AsignadorDeIncidentes.ordenDeAtencion());
		return lista.stream().map(Esperando::incidenteId).toList();
	}

	@Test
	@DisplayName("PB-43 · primero el que no tiene ninguna unidad, aunque otro que ya tiene una sea más urgente o espere hace más")
	void primeroElQueNoTieneNinguna() {
		List<Long> orden = ordenar(
				new Esperando(40L, Prioridad.ROJA, true),
				new Esperando(43L, Prioridad.AMARILLA, false));

		assertThat(orden).containsExactly(43L, 40L);
	}

	@Test
	@DisplayName("PB-43 · entre los que no tienen ninguna, el más urgente; a igual urgencia, el que espera hace más tiempo")
	void elMasUrgenteYDespuesElMasViejo() {
		List<Long> orden = ordenar(
				new Esperando(44L, Prioridad.AMARILLA, false),
				new Esperando(46L, Prioridad.ROJA, false),
				new Esperando(42L, Prioridad.ROJA, false),
				new Esperando(41L, null, false));

		assertThat(orden).containsExactly(42L, 46L, 44L, 41L);
	}

}
