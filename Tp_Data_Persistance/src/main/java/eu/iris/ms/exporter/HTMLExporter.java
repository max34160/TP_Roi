package eu.iris.ms.exporter;

import eu.iris.ms.model.Session;
import eu.iris.ms.model.Slide;
import java.io.*;
import java.nio.file.*;

/**
 * Exporte une session en fichier HTML visualisable dans un navigateur.
 * Utilise un template HTML séparé pour la présentation.
 * 
 * ⚠️ IMPORTANT - Chemins d'images :
 * Les chemins d'images dans les Slide doivent être RELATIFS au fichier HTML généré.
 * 
 * Exemple :
 *   ✅ new Slide("Intro", "#FF0000", "intro.jpg")              // chemin relatif
 *   ❌ new Slide("Intro", "#FF0000", "C:\\Photos\\intro.jpg")  // chemin absolu
 * 
 * Organisation des fichiers pour que ça fonctionne :
 *   presentation.html  ← fichier HTML généré
 *   intro.jpg          ← images au même niveau
 *   slide1.png
 */

public class HTMLExporter {
    
    private static final String TEMPLATE_PATH = "slide_template.html"; //le fichier slide_template.html doit être dans les ressources du projet !
    
    /**
     * Exporte une session complète en fichier HTML.
     * @param session La session à exporter
     * @param outputPath Le chemin du fichier de sortie (ex: "presentation.html")
     */
    public void export(Session session, String outputPath) {
        String template = loadTemplate();

        StringBuilder slidesHtml = new StringBuilder();
        for (Slide slide : session.getSlides()) {
            slidesHtml.append(buildSlideHTML(slide)).append("\n");
        }

        String html = template
                .replace("{{SESSION_NAME}}", escapeHtml(session.getName()))
                .replace("{{SLIDES_CONTENT}}", slidesHtml.toString());

        writeToFile(html, outputPath);
    }
    
    /**
     * Écrit le contenu HTML dans un fichier.
     * @param htmlFileContent Le fichier HTML à écrire
     * @param outputPath Le chemin du fichier de sortie
     */
    private void writeToFile(String htmlFileContent, String outputPath) {
        try (FileWriter writer = new FileWriter(outputPath)) {
            writer.write(htmlFileContent);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write file: " + outputPath, e);
        }
    }
    
    /**
     * Génère le HTML pour une slide individuelle.
     * @param slide Le slide à convertir en HTML
     * @return Une chaîne HTML représentant le slide
     */
    private String buildSlideHTML(Slide slide) {
        String imagePath = slide.getImagePath().replace("\\", "/").replace("'", "%27");

        return """
            <div class="slide" style="background-image: url('%s')">
                <h2 style="color: %s">%s</h2>
            </div>
            """.formatted(imagePath, slide.getTitleColor(), escapeHtml(slide.getTitle()));
    }
    
    /**
     * Charge le template HTML depuis le fichier.
     * @return Le contenu du template comme String
     */
    private String loadTemplate() {
        try {
            // Chercher d'abord à la racine du projet
            Path templatePath = Paths.get(TEMPLATE_PATH);
            if (Files.exists(templatePath)) {
                return Files.readString(templatePath);
            }
            
            // Sinon chercher dans les resources
            InputStream stream = getClass().getClassLoader().getResourceAsStream(TEMPLATE_PATH);
            if (stream != null) {
                return new String(stream.readAllBytes());
            }
            
            throw new FileNotFoundException("Template not found: " + TEMPLATE_PATH);
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to load template", e);
        }
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}