package com.alejobeliz.proyectos.literatura.principal;

import com.alejobeliz.proyectos.literatura.service.MenuService;
import com.alejobeliz.proyectos.literatura.ui.Menu;
import org.springframework.stereotype.Component;

import java.util.InputMismatchException;
import java.util.Scanner;

@Component
public class Principal {

    private final MenuService menuService;
    private final Scanner teclado;

    public Principal(MenuService menuService) {
        this.menuService = menuService;
        this.teclado = new Scanner(System.in); // Scanner único para toda la aplicación
    }

    public void ejecutarAplicacion() {
        Menu menu = new Menu();
        System.out.println(menu.getBienvenida());

        int opcion;
        do {
            try {
                System.out.print(menu.getMenu() + " ");
                opcion = teclado.nextInt();
                teclado.nextLine(); // limpiar buffer

                switch (opcion) {
                    case 1 -> menuService.guardarLibro();
                    case 2 -> menuService.listarLibrosRegistrados();
                    case 3 -> menuService.listarAutoresRegistrados();
                    case 4 -> menuService.listarAutoresVivosEnAnio();
                    case 5 -> menuService.listarLibrosPorIdioma();
                    case 0 -> System.out.println("Saliendo de literAlura...");
                    default -> System.out.println("Opción inválida");
                }

            } catch (InputMismatchException e) {
                System.out.println("Error: ingrese un número válido");
                teclado.nextLine(); // limpiar buffer
                opcion = -1;
            } catch (Exception e) {
                System.out.println("Error inesperado: " + e.getMessage());
                opcion = -1;
            }
        } while (opcion != 0);
    }
}
