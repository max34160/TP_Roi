package eu.iris.ms.model;

public class Slide {

    private static final int TITLE_MIN_LENGTH = 3;
    private static final int TITLE_MAX_LENGTH = 100;
    private static final int IMAGE_PATH_MIN_LENGTH = 5;
    private static final String COLOR_REGEX = "^#[0-9A-Fa-f]{6}$";

    private int id;
    private String title;
    private String titleColor;
    private String imagePath;


    public Slide(String title, String titleColor, String imagePath) {
        this(0, title, titleColor, imagePath);
    }


    public Slide(int id, String title, String titleColor, String imagePath) {
        this.id = id;
        setTitle(title);
        setTitleColor(titleColor);
        setImagePath(imagePath);
    }



    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getTitleColor() {
        return titleColor;
    }

    public String getImagePath() {
        return imagePath;
    }


    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        validateTitle(title);
        this.title = title;
    }

    public void setTitleColor(String titleColor) {
        validateTitleColor(titleColor);
        this.titleColor = titleColor;
    }

    public void setImagePath(String imagePath) {
        validateImagePath(imagePath);
        this.imagePath = imagePath;
    }


    private static void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        int length = title.trim().length();
        if (length < TITLE_MIN_LENGTH) {
            throw new IllegalArgumentException("Title must be at least 3 characters long");
        }
        if (length > TITLE_MAX_LENGTH) {
            throw new IllegalArgumentException("Title cannot exceed 100 characters");
        }
    }

    private static void validateTitleColor(String titleColor) {
        if (titleColor == null || !titleColor.matches(COLOR_REGEX)) {
            throw new IllegalArgumentException("Invalid color format. Expected #RRGGBB (e.g., #FF0000 )");
        }
    }

    private static void validateImagePath(String imagePath) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Image path cannot be null or empty");
        }
        if (imagePath.length() < IMAGE_PATH_MIN_LENGTH) {
            throw new IllegalArgumentException("Image path is too short");
        }
        String lower = imagePath.toLowerCase();
        if (!(lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                || lower.endsWith(".png") || lower.endsWith(".gif"))) {
            throw new IllegalArgumentException("Image path must end with .jpg, .jpeg, .png, or .gif");
        }
    }

    @Override
    public String toString() {
        return "Slide[title=" + title + ", color=" + titleColor + ", image=" + imagePath + "]";
    }
}