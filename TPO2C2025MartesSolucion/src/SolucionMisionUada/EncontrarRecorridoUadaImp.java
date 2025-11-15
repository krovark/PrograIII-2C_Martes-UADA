package SolucionMisionUada;

import MisionUada.Decision;
import MisionUada.Desplazamiento;
import MisionUada.EncontrarRecorridoUada;
import MisionUada.Estacion;
import MisionUada.Movimiento;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class EncontrarRecorridoUadaImp implements EncontrarRecorridoUada {

    // Mejor solución global (equivale a "mejor" del pseudocódigo)
    private float mejorTiempoTotal;                  // se maneja como real
    private ArrayList<Decision> mejorCamino;

    @Override
    public ArrayList<Decision> encontrarSecuenciaRecorridoUada(
            int bateriaInicial,
            Estacion origen,
            ArrayList<Estacion> lugaresDisponibles,      // no lo necesitamos directo
            ArrayList<Estacion> lugaresObligatorios,
            ArrayList<Desplazamiento> desplazamientos) {

        // Inicializo mejor solución
        mejorTiempoTotal = Float.POSITIVE_INFINITY;
        mejorCamino = new ArrayList<>();

        // Conjunto de obligatorios pendientes
        ArrayList<Estacion> obligatoriosPend = new ArrayList<>(lugaresObligatorios);

        // Conjunto de IDs visitados en el camino (visitadosCamino en el pseudo)
        Set<Integer> visitadosCamino = new HashSet<>();
        visitadosCamino.add(origen.getIdentificadorNumerico());

        // Camino actual (array de Decision)
        ArrayList<Decision> camino = new ArrayList<>();

        // Llamada inicial a EncontrarRecorridoUADA del pseudocódigo
        encontrarRecorridoUADA(
                origen,           // actual
                origen,           // objetivo (633)
                obligatoriosPend, // lugaresObligatoriosPend
                (float) bateriaInicial,
                0.0f,             // tiempoAcumulado
                desplazamientos,
                camino,
                visitadosCamino
        );

        return mejorCamino;
    }

    // ======= EncontrarRecorridoUADA (función recursiva del pseudocódigo) =======

    private void encontrarRecorridoUADA(Estacion actual,
                                        Estacion objetivo,
                                        ArrayList<Estacion> lugaresObligatoriosPend,
                                        float bateria,
                                        float tiempoAcumulado,
                                        ArrayList<Desplazamiento> desplazamientos,
                                        ArrayList<Decision> camino,
                                        Set<Integer> visitadosCamino) {

        // Poda extra (opcional): si ya somos peores que la mejor solución conocida, corto.
        if (tiempoAcumulado >= mejorTiempoTotal) {
            return;
        }

        // para cada (destino, mov, tBase) en vecinosConMovimientos(actual, desplazamientos) hacer
        for (VecinoMovimiento vecino : vecinosConMovimientos(actual, desplazamientos)) {

            Estacion destino = vecino.destino;
            Movimiento mov = vecino.movimiento;
            int tBase = vecino.tBase;

            // Copias iniciales (bateriaInicialC, tiempoInicialC, obligatoriosInicialC)
            float bateriaInicialC = bateria;
            float tiempoInicialC = tiempoAcumulado;
            ArrayList<Estacion> obligatoriosInicialC = copiarConjunto(lugaresObligatoriosPend);

            // si bateria == 0 Y No actual.esAula Y destino.id <> objetivo.id entonces continuar
            if (bateria == 0.0f
                    && !Boolean.TRUE.equals(actual.getEsAula())
                    && destino.getIdentificadorNumerico() != objetivo.getIdentificadorNumerico()) {
                continue;
            }

            // tUso, bUso <- costoTiempoYBateria(mov, tBase)
            float[] tiempoYBateria = costoTiempoYBateria(mov, tBase);
            float tUso = tiempoYBateria[0];
            float bUso = tiempoYBateria[1];

            // nuevaBateria <- bateria - bUso
            float nuevaBateria = bateria - bUso;

            // tiempoAcumNuevo <- tiempoAcumulado + tUso
            float tiempoAcumNuevo = tiempoAcumulado + tUso;

            // si tiempoAcumNuevo < mejor.tiempoTotal Y nuevaBateria >= 0.0 Y
            //    no (destino.id pertenece visitadosCamino) entonces
            if (tiempoAcumNuevo < mejorTiempoTotal
                    && nuevaBateria >= 0.0f
                    && !visitadosCamino.contains(destino.getIdentificadorNumerico())) {

                // si actual pertenece LugaresObligatoriosPend entonces eliminar(actual)
                if (lugaresObligatoriosPend.contains(actual)) {
                    lugaresObligatoriosPend.remove(actual);
                }

                // si actual.esAula entonces bateria <- recargaAula(actual, bateria)
                if (Boolean.TRUE.equals(actual.getEsAula())) {
                    bateria = recargaAula(actual, bateria);
                }

                // agregarDecision(camino, actual, destino, mov, tiempoAcumNuevo, nuevaBateria)
                agregarDecision(camino, actual, destino, mov, tiempoAcumNuevo, nuevaBateria);

                // visitadosCamino.agregar(destino.id)
                visitadosCamino.add(destino.getIdentificadorNumerico());

                // si destino.id = objetivo.id Y Longitud(lugaresObligatoriosPend) = 0 entonces
                if (destino.getIdentificadorNumerico() == objetivo.getIdentificadorNumerico()
                        && lugaresObligatoriosPend.isEmpty()) {

                    //    si tiempoAcumNuevo < mejor.tiempoTotal entonces actualizar mejor
                    if (tiempoAcumNuevo < mejorTiempoTotal) {
                        mejorTiempoTotal = tiempoAcumNuevo;
                        mejorCamino = copiarCamino(camino);
                    }

                } else {
                    // sino, llamada recursiva
                    encontrarRecorridoUADA(
                            destino,
                            objetivo,
                            copiarConjunto(lugaresObligatoriosPend),
                            nuevaBateria,
                            tiempoAcumNuevo,
                            desplazamientos,
                            camino,
                            visitadosCamino
                    );
                }

                // eliminarDecision(camino)
                eliminarDecision(camino);
            }

            // Restaurar estado de esta llamada, como en el pseudocódigo
            visitadosCamino.remove(destino.getIdentificadorNumerico());
            bateria = bateriaInicialC;
            tiempoAcumulado = tiempoInicialC;
            lugaresObligatoriosPend = copiarConjunto(obligatoriosInicialC);
        }
    }

    // ======= Estructura auxiliar para vecinosConMovimientos =======

    private static class VecinoMovimiento {
        Estacion destino;
        Movimiento movimiento;
        int tBase;

        VecinoMovimiento(Estacion destino, Movimiento movimiento, int tBase) {
            this.destino = destino;
            this.movimiento = movimiento;
            this.tBase = tBase;
        }
    }

    // vecinosConMovimientos(origen, desplazamientos) -> Array<(dest, mov, tBase)>
    private ArrayList<VecinoMovimiento> vecinosConMovimientos(Estacion origen,
                                                              ArrayList<Desplazamiento> desplazamientos) {
        ArrayList<VecinoMovimiento> array = new ArrayList<>();

        for (Desplazamiento d : desplazamientos) {
            if (d.getOrigen().getIdentificadorNumerico() == origen.getIdentificadorNumerico()) {
                for (Movimiento m : d.getMovimientosPermitidos()) {
                    array.add(new VecinoMovimiento(
                            d.getDestino(),
                            m,
                            d.getTiempoBase()   // tBase (segundos caminando)
                    ));
                }
            }
        }
        return array;
    }

    // ======= sumarDigitos, recargaAula, costoTiempoYBateria =======

    // sumarDigitos(n)
    private int sumarDigitos(int n) {
        n = Math.abs(n);
        int suma = 0;
        while (n > 0) {
            suma += (n % 10);
            n /= 10;
        }
        return suma;
    }

    // recargaAula(e, bateria)
    private float recargaAula(Estacion e, float bateria) {
        float batCargada = bateria + (sumarDigitos(e.getIdentificadorNumerico())) / 5.0f;
        // en el pseudo: min(100.0, batCargada)
        return Math.min(100.0f, batCargada);
    }

    // costoTiempoYBateria(mov, tBase) -> (tUsado, bateriaUsada)
    private float[] costoTiempoYBateria(Movimiento mov, int tBase) {
        // tBase viene en segundos caminando
        float tMin = tBase / 60.0f;   // minutos equivalentes (para batería)

        switch (mov) {
            case CAMINAR:
                // Devolver tBase, 1.0 * tMin
                return new float[]{tBase, 1.0f * tMin};
            case SALTAR:
                // Devolver tBase / 2.0, 2.2 * tMin
                return new float[]{tBase / 2.0f, 2.2f * tMin};
            case PATAS_ARRIBA:
                // Devolver 2.0 * tBase, 0.45 * tMin
                return new float[]{2.0f * tBase, 0.45f * tMin};
            default:
                return new float[]{tBase, 1.0f * tMin};
        }
    }

    // ======= copiarCamino, copiarConjunto, agregarDecision, eliminarDecision =======

    // copiarCamino(array<Decision>)
    private ArrayList<Decision> copiarCamino(ArrayList<Decision> array) {
        ArrayList<Decision> nueva = new ArrayList<>();
        nueva.addAll(array); // shallow copy: alcanza porque Decision es inmutable en la práctica
        return nueva;
    }

    // copiarConjunto(conj<Estacion>) — lo representamos como ArrayList
    private ArrayList<Estacion> copiarConjunto(ArrayList<Estacion> conjunto) {
        return new ArrayList<>(conjunto);
    }

    // agregarDecision(camino, orig, dest, mov, tBaseNuevo, bRemanente)
    private void agregarDecision(ArrayList<Decision> camino,
                                 Estacion orig,
                                 Estacion dest,
                                 Movimiento mov,
                                 float tBaseNuevo,
                                 float bRemanente) {
        // Decision del .jar usa int para batería y tiempo → casteamos
        Decision decision = new Decision(
                orig,
                dest,
                mov,
                Math.round(bRemanente),
                Math.round(tBaseNuevo)
        );
        camino.add(decision);
    }

    // eliminarDecision(camino)
    private void eliminarDecision(ArrayList<Decision> camino) {
        if (!camino.isEmpty()) {
            camino.remove(camino.size() - 1);
        }
    }
}
