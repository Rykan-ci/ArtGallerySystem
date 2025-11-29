package artgallery;

import javax.swing.ImageIcon;

public class ArtWorks {
    private int id;
    private String title;
    private String artist;
    private String description;
    private int likes;
    private int dislikes;
    private ImageIcon image;      // keeps the actual image for display
    private String imagePath;     // stores path to the image file

    // Constructor without likes/dislikes
    public ArtWorks(int id, String title, String artist, String description) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.description = description;
    }

    // Constructor with likes/dislikes
    public ArtWorks(int id, String title, String artist, String description, int likes, int dislikes) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.description = description;
        this.likes = likes;
        this.dislikes = dislikes;
    }

    // Constructor with image
    public ArtWorks(int id, String title, String artist, String description, int likes, int dislikes, String imagePath) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.description = description;
        this.likes = likes;
        this.dislikes = dislikes;
        this.imagePath = imagePath;
        if(imagePath != null) {
            this.image = new ImageIcon(imagePath);
        }
    }

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public String getDescription() { return description; }
    public int getLikes() { return likes; }
    public int getDislikes() { return dislikes; }
    public ImageIcon getImage() { return image; }
    public String getImagePath() { return imagePath; }

    // Setters
    public void setTitle(String title) { this.title = title; }
    public void setArtist(String artist) { this.artist = artist; }
    public void setDescription(String description) { this.description = description; }
    public void setLikes(int likes) { this.likes = likes; }
    public void setDislikes(int dislikes) { this.dislikes = dislikes; }
    public void setImage(ImageIcon image) { this.image = image; }
    public void setImagePath(String path) { 
        this.imagePath = path; 
        if(path != null) this.image = new ImageIcon(path); 
    }
}
