package org.example;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class EjercicioFicheroATexto {
    public static void main(String[] args) {
        int opcion = 0;
        Scanner sc = new Scanner(System.in);

        do {
            System.out.println("\n--- MENÚ ---");
            System.out.println("1. CREAR FICHERO");
            System.out.println("2. MOSTRAR FICHERO");
            System.out.println("3. CREAR E INVERTIR");
            System.out.println("4. SALIR");
            System.out.print("Elige una opción: ");

            if (!sc.hasNextInt()) {
                System.out.println("Por favor introduce un número válido.");
                sc.next();
                opcion = -1;
                continue;
            }

            opcion = sc.nextInt();
            sc.nextLine(); // consumir fin de línea

            switch (opcion) {
                case 1: {
                    File creado = crearFichero(sc);
                    if (creado != null) System.out.println("Fichero creado: " + creado.getAbsolutePath());
                    break;
                }
                case 2: {
                    File f = seleccionarFichero();
                    mostrarFichero(f);
                    break;
                }
                case 3: {
                    crearEInvertir(sc);
                    break;
                }
                case 4:
                    System.out.println("Saliendo...");
                    break;
                default:
                    System.out.println("OPCION INCORRECTA");
            }

        } while (opcion != 4);

        sc.close();
    }

    public static File seleccionarFichero() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Seleccione un archivo");
        fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Texto", "txt");
        fc.setFileFilter(filter);
        int option = fc.showOpenDialog(null);

        if (option == JFileChooser.APPROVE_OPTION) {
            return fc.getSelectedFile();
        }
        System.out.println("No se seleccionó ningún archivo.");
        return null;
    }

    public static File crearFichero(Scanner sc) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar archivo");
        fileChooser.setSelectedFile(new File("nuevo.txt"));
        int userSelection = fileChooser.showSaveDialog(null);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();

            System.out.println("Introduce el contenido del fichero. Escribe una línea vacía para terminar:");
            try (PrintWriter pw = new PrintWriter(new FileWriter(fileToSave, false))) {
                while (true) {
                    String line = sc.nextLine();
                    if (line == null || line.isEmpty()) break;
                    pw.println(line);
                }
                System.out.println("Fichero guardado en: " + fileToSave.getAbsolutePath());
                return fileToSave;
            } catch (IOException e) {
                System.out.println("Error al escribir el fichero: " + e.getMessage());
                return null;
            }
        } else {
            System.out.println("Guardado cancelado.");
            return null;
        }
    }

    public static void mostrarFichero(File file) {
        if (file == null) {
            System.out.println("No hay fichero para mostrar.");
            return;
        }
        if (!file.exists()) {
            System.out.println("El fichero no existe: " + file.getAbsolutePath());
            return;
        }

        System.out.println("--- CONTENIDO DE: " + file.getAbsolutePath() + " ---");
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }
            System.out.println("--- FIN DEL FICHERO ---");
        } catch (IOException e) {
            System.out.println("Error al leer el fichero: " + e.getMessage());
        }
    }

    public static void crearEInvertir(Scanner sc) {
        // Primero crear el fichero original
        File original = crearFichero(sc);
        if (original == null) {
            System.out.println("No se creó el fichero original. Abortando invertir.");
            return;
        }

        // Leer todas las líneas del fichero original
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(original))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            System.out.println("Error al leer el fichero para invertir: " + e.getMessage());
            return;
        }

        // Crear fichero invertido (misma carpeta, sufijo _invertido.txt)
        File inverted = new File(original.getParentFile(), stripExtension(original.getName()) + "_invertido.txt");
        try (PrintWriter pw = new PrintWriter(new FileWriter(inverted, false))) {
            // Escribir líneas en orden inverso y con cada línea invertida carácter por carácter
            for (int i = lines.size() - 1; i >= 0; i--) {
                pw.println(new StringBuilder(lines.get(i)).reverse().toString());
            }
            System.out.println("Fichero invertido creado en: " + inverted.getAbsolutePath());
        } catch (IOException e) {
            System.out.println("Error al escribir fichero invertido: " + e.getMessage());
        }
    }

    private static String stripExtension(String name) {
        int idx = name.lastIndexOf('.');
        if (idx > 0) return name.substring(0, idx);
        return name;
    }
}
