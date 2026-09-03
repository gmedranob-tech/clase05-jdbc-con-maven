package edu.umg.programacion2.clase05;

import edu.umg.programacion2.clase05.dao.EstudianteDAO;
import edu.umg.programacion2.clase05.modelo.Estudiante;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Clase 5 - CRUD completo de estudiantes contra MySQL, CON Maven.
 *
 * IMPORTANTE: el driver de MySQL llega al proyecto como dependencia declarada
 * en pom.xml; Maven lo descarga solo. La logica de negocio (Estudiante,
 * EstudianteDAO, este menu) es identica a la del proyecto
 * clase05-jdbc-sin-maven: lo unico que cambia entre ambos proyectos es como
 * llega el driver al classpath.
 *
 * Esta clase Main SOLO se encarga de mostrar el menu y leer lo que escribe el
 * usuario. Toda la logica de base de datos vive en EstudianteDAO. Esta
 * separacion (interfaz de consola vs. acceso a datos) es la misma idea que
 * usaran despues con interfaces y con la app de Android.
 */
public class Main {

    private static final Scanner teclado = new Scanner(System.in);
    private static final EstudianteDAO estudianteDAO = new EstudianteDAO();

    public static void main(String[] args) {
        int opcion;

        do {
            mostrarMenu();
            opcion = leerOpcion();

            switch (opcion) {
                case 1:
                    agregarEstudiante();
                    break;
                case 2:
                    listarEstudiantes();
                    break;
                case 3:
                    buscarEstudiante();
                    break;
                case 4:
                    actualizarEstudiante();
                    break;
                case 5:
                    eliminarEstudiante();
                    break;
                case 6:
                    buscarEstudiantePorEmail();
                    break;
                case 7:
                    System.out.println("Hasta luego.");
                    break;
                default:
                    System.out.println("Opcion invalida. Intenta de nuevo.");
            }

            System.out.println();

        } while (opcion != 7);

        teclado.close();
    }

    private static void mostrarMenu() {
        System.out.println("=== CRUD de Estudiantes (MySQL) ===");
        System.out.println("1. Agregar estudiante");
        System.out.println("2. Listar todos los estudiantes activos");
        System.out.println("3. Buscar estudiante por carnet");
        System.out.println("4. Actualizar nombre de un estudiante");
        System.out.println("5. Eliminar estudiante");
        System.out.println("6. Buscar estudiante por email");
        System.out.println("7. Salir");
        System.out.print("Elige una opcion: ");
    }

    // Cuidado: Scanner.nextInt() no consume el "Enter" (\n) que el usuario
    // presiona. Si despues llamas nextLine() sin este truco, esa lectura se
    // "salta" porque encuentra el \n que quedo pendiente. Por eso aqui se
    // valida con hasNextInt() y se consume la linea con nextLine() al final.
    private static int leerOpcion() {
        while (!teclado.hasNextInt()) {
            System.out.print("Escribe un numero valido: ");
            teclado.next();
        }

        int opcion = teclado.nextInt();
        teclado.nextLine();

        return opcion;
    }

    private static void agregarEstudiante() {
        System.out.print("Nombre: ");
        String nombre = teclado.nextLine();

        System.out.print("Carnet: ");
        String carnet = teclado.nextLine();

        // Pedimos el tipo de estudiante.
        // Solo aceptamos "pregrado" o "posgrado".
        String tipo;

        do {
            System.out.print("Tipo (pregrado/posgrado): ");
            tipo = teclado.nextLine().trim().toLowerCase();

            if (!tipo.equals("pregrado") && !tipo.equals("posgrado")) {
                System.out.println("Tipo invalido. Escribe pregrado o posgrado.");
            }

        } while (!tipo.equals("pregrado") && !tipo.equals("posgrado"));

        // Pedimos el correo electronico.
        // Si el formato no es valido, volvemos a pedirlo.
        String email;

        do {
            System.out.print("Email: ");
            email = teclado.nextLine().trim();

            if (!emailValido(email)) {
                System.out.println("Email invalido. Escribe un correo valido.");
            }

        } while (!emailValido(email));

        try {
            
            int id = estudianteDAO.crear(
                    new Estudiante(nombre, carnet, tipo, email)
            );

            System.out.println("Estudiante creado con id " + id);

        } catch (SQLException e) {
            // Cuidado: nunca dejen un catch vacio. Como minimo, impriman el
            // mensaje de error para saber que fallo (por ejemplo, un carnet
            // duplicado viola la restriccion UNIQUE de la tabla).
            System.err.println("Error al crear el estudiante: " + e.getMessage());
        }
    }

    private static void listarEstudiantes() {
        try {
            List<Estudiante> estudiantes = estudianteDAO.listarTodos();

            if (estudiantes.isEmpty()) {
                System.out.println("No hay estudiantes activos registrados.");
                return;
            }

            for (Estudiante estudiante : estudiantes) {
                System.out.println(estudiante);
            }

        } catch (SQLException e) {
            System.err.println("Error al listar los estudiantes: " + e.getMessage());
        }
    }

    private static void buscarEstudiante() {
        System.out.print("Carnet a buscar: ");
        String carnet = teclado.nextLine();

        try {
            Optional<Estudiante> estudiante = estudianteDAO.buscarPorCarnet(carnet);

            if (estudiante.isPresent()) {
                System.out.println("Encontrado: " + estudiante.get());
            } else {
                System.out.println("No existe ningun estudiante con ese carnet.");
            }

        } catch (SQLException e) {
            System.err.println("Error al buscar el estudiante: " + e.getMessage());
        }
    }

    // buscar un estudiante utilizando su correo electronico.
    private static void buscarEstudiantePorEmail() {
        System.out.print("Email a buscar: ");
        String email = teclado.nextLine().trim();

        try {
            Optional<Estudiante> estudiante = estudianteDAO.buscarPorEmail(email);

            if (estudiante.isPresent()) {
                System.out.println("Encontrado: " + estudiante.get());
            } else {
                System.out.println("No existe ningun estudiante con ese email.");
            }

        } catch (SQLException e) {
            System.err.println("Error al buscar el estudiante por email: "
                    + e.getMessage());
        }
    }

    private static void actualizarEstudiante() {
        System.out.print("Carnet del estudiante a actualizar: ");
        String carnet = teclado.nextLine();

        System.out.print("Nuevo nombre: ");
        String nuevoNombre = teclado.nextLine();

        try {
            boolean actualizado = estudianteDAO.actualizarNombre(carnet, nuevoNombre);

            if (actualizado) {
                System.out.println("Nombre actualizado.");
            } else {
                System.out.println("No existe ningun estudiante con ese carnet.");
            }

        } catch (SQLException e) {
            System.err.println("Error al actualizar el estudiante: " + e.getMessage());
        }
    }

    private static void eliminarEstudiante() {
        System.out.print("Carnet del estudiante a eliminar: ");
        String carnet = teclado.nextLine();

        try {
            boolean eliminado = estudianteDAO.eliminar(carnet);

            if (eliminado) {
                System.out.println("Estudiante eliminado.");
            } else {
                System.out.println("No existe ningun estudiante con ese carnet.");
            }

        } catch (SQLException e) {
            System.err.println("Error al eliminar el estudiante: " + e.getMessage());
        }
    }

    // Validacion basica del formato de un correo electronico
    // matches() comprueba si todo el texto cumple con el patron.
    private static boolean emailValido(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }
}