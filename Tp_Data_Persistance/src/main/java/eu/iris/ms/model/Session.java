package eu.iris.ms.model;

import java.util.ArrayList;
import java.util.List;

public class Session {

    private static final int NAME_MIN_LENGTH = 3;
    private static final int NAME_MAX_LENGTH = 50;
    private static final String NAME_REGEX = "^[\\p{L}\\p{N} _-]+$";

    private int id;
    private String name;
    private final List<Slide> slides = new ArrayList<>();

    public Session(String name) {
        this(0, name);
    }

    public Session(int id, String name) {
        this.id = id;
        setName(name);
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        validateName(name);
        this.name = name;
    }

    private static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Session name cannot be null or empty");
        }
        int length = name.trim().length();
        if (length < NAME_MIN_LENGTH) {
            throw new IllegalArgumentException("Session name must be at least 3 characters long");
        }
        if (length > NAME_MAX_LENGTH) {
            throw new IllegalArgumentException("Session name cannot exceed 50 characters");
        }
        if (!name.matches(NAME_REGEX)) {
            throw new IllegalArgumentException("Session name contains invalid characters");
        }
    }

    public void addSlide(Slide slide) {
        if (slide == null) {
            throw new IllegalArgumentException("Slide cannot be null");
        }
        slides.add(slide);
    }

    public void removeSlide(Slide slide) {
        if (slide == null) {
            throw new IllegalArgumentException("Slide cannot be null");
        }
        slides.remove(slide);
    }

    public void removeSlideAt(int index) {
        checkIndex(index);
        slides.remove(index);
    }

    public Slide getSlide(int index) {
        checkIndex(index);
        return slides.get(index);
    }

    public List<Slide> getSlides() {
        return new ArrayList<>(slides);
    }

    public int getSlideCount() {
        return slides.size();
    }

    public boolean isEmpty() {
        return slides.isEmpty();
    }

    public void clear() {
        slides.clear();
    }

    public boolean contains(Slide slide) {
        return indexOf(slide) != -1;
    }

    public int indexOf(Slide slide) {
        for (int i = 0; i < slides.size(); i++) {
            if (slides.get(i) == slide) {
                return i;
            }
        }
        return -1;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= slides.size()) {
            throw new IndexOutOfBoundsException("Invalid slide index: " + index);
        }
    }
}