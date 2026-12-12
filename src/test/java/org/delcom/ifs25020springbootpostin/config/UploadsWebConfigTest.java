package org.delcom.ifs25020springbootpostin.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

class UploadsWebConfigTest {

    @TempDir
    Path tmp;

    @Test
    void addResourceHandlers_membuatFolderDanMemetakanUploads() {
        Path folder = tmp.resolve("unggahan/baru");
        UploadsWebConfig config = new UploadsWebConfig(folder.toString());
        ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class, RETURNS_DEEP_STUBS);

        config.addResourceHandlers(registry);

        assertTrue(Files.isDirectory(folder));
        verify(registry).addResourceHandler("/uploads/**");
    }

    @Test
    void addResourceHandlers_folderTidakBisaDibuat_melemparIllegalState() throws IOException {
        Path berkas = Files.writeString(tmp.resolve("bukan-folder"), "x");
        UploadsWebConfig config = new UploadsWebConfig(berkas.toString());
        ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class, RETURNS_DEEP_STUBS);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> config.addResourceHandlers(registry));

        assertTrue(e.getMessage().contains("Folder unggahan tidak bisa dibuat"));
    }
}
