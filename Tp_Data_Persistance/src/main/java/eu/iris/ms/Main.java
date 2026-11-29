package eu.iris.ms;

import eu.iris.ms.dao.SessionDAO;
import eu.iris.ms.model.Session;
import eu.iris.ms.model.Slide;
import eu.iris.ms.exporter.HTMLExporter;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static Session currentSession = null;

    public static void main(String[] args) {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:slideshow.db")) {

            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }

            SessionDAO sessionDAO = new SessionDAO(connection);

            Scanner scanner = new Scanner(System.in);
            boolean running = true;

            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();

                try {
                    switch (choice) {
                        case "1" -> createSession(scanner);
                        case "2" -> loadSession(scanner, sessionDAO);
                        case "3" -> listSessions(sessionDAO);
                        case "4" -> addSlide(scanner);
                        case "5" -> showSlides();
                        case "6" -> saveSession(sessionDAO);
                        case "7" -> closeSession();
                        case "9" -> exportHtml(scanner);
                        case "0" -> running = false;
                        default -> System.out.println("Choix invalide.");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Erreur de saisie : " + e.getMessage());
                } catch (RuntimeException e) {
                    System.out.println("Erreur : " + e.getMessage());
                }
            }

            System.out.println("Au revoir !");

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }

    private static void exportHtml(Scanner scanner) {
        if (!requireSession()) return;

        System.out.print("Nom du fichier de sortie (ex: ma_presentation.html) : ");
        String fileName = scanner.nextLine().trim();
        if (fileName.isEmpty()) {
            System.out.println("Le nom de fichier ne peut pas être vide.");
            return;
        }
        if (!fileName.toLowerCase().endsWith(".html")) {
            fileName += ".html";
        }

        new HTMLExporter().export(currentSession, fileName);
        System.out.println("Export terminé : " + java.nio.file.Path.of(fileName).toAbsolutePath());
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=== SLIDESHOW CREATOR ===");
        System.out.println("1. Créer nouvelle session");
        System.out.println("2. Charger session");
        System.out.println("3. Lister sessions");
        if (currentSession != null) {
            System.out.println("--- Session : " + currentSession.getName() + " ---");
            System.out.println("4. Ajouter slide");
            System.out.println("5. Afficher slides");
            System.out.println("6. Sauvegarder");
            System.out.println("7. Fermer session");
            System.out.println("9. Exporter en HTML");
        }
        System.out.println("0. Quitter");
        System.out.print("Votre choix : ");
    }

    private static boolean requireSession() {
        if (currentSession == null) {
            System.out.println("Aucune session ouverte. Créez ou chargez une session d'abord.");
            return false;
        }
        return true;
    }

    private static void createSession(Scanner scanner) {
        System.out.print("Nom de la session : ");
        String name = scanner.nextLine();
        currentSession = new Session(name);
        System.out.println("Session '" + currentSession.getName() + "' créée (pas encore sauvegardée).");
    }

    private static void loadSession(Scanner scanner, SessionDAO sessionDAO) {
        System.out.print("Nom de la session à charger : ");
        String name = scanner.nextLine().trim();
        Optional<Session> found = sessionDAO.findByName(name);
        if (found.isPresent()) {
            currentSession = found.get();
            System.out.println("Session chargée : " + currentSession.getName()
                    + " (" + currentSession.getSlideCount() + " slides)");
        } else {
            System.out.println("Aucune session nommée '" + name + "'.");
        }
    }

    private static void listSessions(SessionDAO sessionDAO) {
        List<Session> sessions = sessionDAO.findAll();
        if (sessions.isEmpty()) {
            System.out.println("Aucune session enregistrée.");
            return;
        }
        System.out.println("Sessions enregistrées :");
        for (Session s : sessions) {
            System.out.println(" - " + s.getName());
        }
    }

    private static void addSlide(Scanner scanner) {
        if (!requireSession()) return;

        System.out.print("Titre : ");
        String title = scanner.nextLine();
        System.out.print("Couleur du titre (#RRGGBB) : ");
        String color = scanner.nextLine().trim();
        System.out.print("Chemin de l'image : ");
        String image = scanner.nextLine().trim();

        currentSession.addSlide(new Slide(title, color, image));
        System.out.println("Slide ajoutée. (n'oubliez pas de sauvegarder)");
    }

    private static void showSlides() {
        if (!requireSession()) return;

        if (currentSession.isEmpty()) {
            System.out.println("Cette session ne contient aucune slide.");
            return;
        }
        List<Slide> slides = currentSession.getSlides();
        for (int i = 0; i < slides.size(); i++) {
            System.out.println((i + 1) + ". " + slides.get(i));
        }
    }

    private static void saveSession(SessionDAO sessionDAO) {
        if (!requireSession()) return;

        sessionDAO.save(currentSession);
        System.out.println("Session '" + currentSession.getName() + "' sauvegardée.");
    }

    private static void closeSession() {
        if (!requireSession()) return;

        System.out.println("Session '" + currentSession.getName() + "' fermée.");
        currentSession = null;
    }
}