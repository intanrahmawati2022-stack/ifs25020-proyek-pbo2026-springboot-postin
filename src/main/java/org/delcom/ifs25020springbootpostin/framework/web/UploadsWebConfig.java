package org.delcom.ifs25020springbootpostin.framework.web;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Memetakan alamat /uploads/** ke folder unggahan supaya gambar bisa ditampilkan di browser. */
@Configuration
public class UploadsWebConfig implements WebMvcConfigurer {

    private final Path folder;

    public UploadsWebConfig(@Value("${postin.upload-dir:uploads}") String folder) {
        this.folder = Path.of(folder).toAbsolutePath();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            throw new IllegalStateException("Folder unggahan tidak bisa dibuat: " + folder, e);
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(folder.toUri().toString());
    }
}
