package com.alejobeliz.proyectos.literatura.service;

import com.alejobeliz.proyectos.literatura.api.PeticionAPI;
import com.alejobeliz.proyectos.literatura.model.*;
import com.alejobeliz.proyectos.literatura.util.JsonParser;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MenuService {

    private final PeticionAPI peticionAPI;
    private final Scanner sc;
    private final LibroService libroService;
    private final AutorService autorService;
    private final JsonParser jsonParser;

    public MenuService(LibroService libroService, AutorService autorService, JsonParser jsonParser) {
        this.peticionAPI = new PeticionAPI();
        this.sc = new Scanner(System.in);
        this.libroService = libroService;
        this.autorService = autorService;
        this.jsonParser = jsonParser;
    }

    public void guardarLibro() {
        List<LibroRecord> librosObtenidos = obtenerLibrosApi();

        if (librosObtenidos.isEmpty()) {
            System.out.println("No se encontró ningun libro");
            return;
        }

        System.out.println("Escoja un libro para guardar [0-Cancelar]:");
        for (int i = 0; i < librosObtenidos.size(); i++) {
            System.out.println((i + 1) + " - " +
                    librosObtenidos.get(i).titulo() + " - " +
                    librosObtenidos.get(i).idiomas().get(0) + " - " +
                    librosObtenidos.get(i).autores().get(0).nombre());
        }

        int opcion = sc.nextInt();
        sc.nextLine();
        if (opcion == 0) return;

        if (opcion < 1 || opcion > librosObtenidos.size()) {
            System.out.println("Error: número erroneo");
            return;
        }

        LibroRecord libroRecord = librosObtenidos.get(opcion - 1);
        Optional<Libro> libroExistente = libroService.obtenerLibroPorNombre(libroRecord.titulo());
        Optional<Autor> autorExistente = autorService.obtenerAutorPorNombre(libroRecord.autores().get(0).nombre());

        if (libroExistente.isPresent()) {
            System.out.println("Error: no se puede registrar dos veces el mismo libro");
            return;
        }

        Libro libro = new Libro(libroRecord);

        if (autorExistente.isEmpty()) {
            Autor autorNuevo = libro.getAutor();
            autorService.guardarAutor(autorNuevo);
        } else {
            libro.setAutor(autorExistente.get());
        }

        libroService.guardarLibro(libro);
    }

    public List<LibroRecord> obtenerLibrosApi() {
        System.out.print("Ingrese el título del libro [0-Cancelar]: ");
        String titulo = sc.nextLine();
        if (titulo.equals("0")) return Collections.emptyList();
        return jsonParser.parsearLibros(peticionAPI.obtenerDatos(titulo));
    }

    public void listarLibrosRegistrados() {
        libroService.obtenerTodosLosLibros().forEach(Libro::imprimirInformacion);
    }

    public void listarAutoresRegistrados() {
        autorService.obtenerTodosLosAutores().forEach(Autor::imprimirInformacion);
    }

    public void listarAutoresVivosEnAnio() {
        try {
            System.out.print("Ingrese año: ");
            int anio = sc.nextInt();
            sc.nextLine();
            autorService.obtenerAutoresVivosEnAnio(anio).forEach(Autor::imprimirInformacion);
        } catch (InputMismatchException e) {
            System.out.println("Error: debe ingresar un número");
            sc.nextLine();
        }
    }

    public void listarLibrosPorIdioma() {
        Idioma.listarIdiomas();
        System.out.print("Ingrese el código del idioma [0-Cancelar]: ");
        String idiomaBuscado = sc.nextLine();
        if (idiomaBuscado.equals("0")) return;
        libroService.obtenerLibrosPorIdioma(Idioma.stringToEnum(idiomaBuscado))
                .forEach(Libro::imprimirInformacion);
    }
}
