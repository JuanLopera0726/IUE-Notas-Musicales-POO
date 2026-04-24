package servicios;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;

import modelos.Nodo;
import modelos.NotaMusical;
import modelos.NotaMusicalDTO;
import modelos.ReproductorAudioMIDI;


public class Melodia {

    private Nodo cabeza;
    private Nodo nodoSeleccionado;

    public Melodia() {
        cabeza = null;
    }

    public Nodo getCabeza() {
        return cabeza;
    }

    public Nodo getNodoSeleccionado() {
        return nodoSeleccionado;
    }

    public void agregar(NotaMusical nota) {
        Nodo nuevo = new Nodo(nota);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            var apuntador = cabeza;
            while (apuntador.siguiente != null) {
                apuntador = apuntador.siguiente;
            }
            apuntador.siguiente = nuevo;
        }

    }

    public void eliminar() {
        if (cabeza == null || nodoSeleccionado == null)
            return;

        if (cabeza == nodoSeleccionado) {
            cabeza = cabeza.siguiente;
            nodoSeleccionado = null;
            return;
        }

        Nodo aux = cabeza;

        while (aux.siguiente != null) {
            if (aux.siguiente == nodoSeleccionado) {
                aux.siguiente = nodoSeleccionado.siguiente;
                nodoSeleccionado = null;
                return;
            }
            aux = aux.siguiente;
        }
    }

    public void reproducir() {
        ReproductorAudioMIDI.iniciarMelodia();
        var apuntador = cabeza;
        while (apuntador != null) {
            ReproductorAudioMIDI.reproducirNota(apuntador.getNota());
            apuntador = apuntador.siguiente;
        }
    }

    public void desdeJSON(String nombreArchivo) {
        List<NotaMusicalDTO> notas = Archivo.leerJson(nombreArchivo, new TypeReference<List<NotaMusicalDTO>>() {
        });

        cabeza = null;

        for (NotaMusicalDTO dto : notas) {

            NotaMusical nota = new NotaMusical(
                    dto.getNota(),
                    dto.getFigura(),
                    dto.getOctava());

            agregar(nota);
        }
    }

    public boolean guardarJSON(String nombreArchivo) {
        List<NotaMusicalDTO> notas = new ArrayList<>();

        var apuntador = cabeza;
        while (apuntador != null) {
            notas.add(apuntador.toDTO());
            apuntador = apuntador.siguiente;
        }
        return Archivo.guardarJson(nombreArchivo, notas);

    }

    public void seleccionar(int index) {
        Nodo aux = cabeza;
        int i = 0;

        while (aux != null) {
            if (i == index) {
                nodoSeleccionado = aux;
                return;
            }
            aux = aux.siguiente;
            i++;
        }
    }

}
