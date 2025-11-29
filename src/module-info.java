module ArtGallerySystem {
    requires java.desktop;
    requires java.sql;   // if using JDBC
    opens artgallery to java.desktop;
    exports artgallery;
}
