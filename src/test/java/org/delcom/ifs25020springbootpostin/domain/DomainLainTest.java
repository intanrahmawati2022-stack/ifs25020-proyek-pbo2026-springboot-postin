package org.delcom.ifs25020springbootpostin.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25020springbootpostin.domain.entity.Bahasa;
import org.delcom.ifs25020springbootpostin.domain.entity.JenisPostingan;
import org.delcom.ifs25020springbootpostin.domain.entity.Nada;
import org.delcom.ifs25020springbootpostin.domain.entity.Ringkasan;
import org.delcom.ifs25020springbootpostin.domain.entity.Role;
import org.delcom.ifs25020springbootpostin.domain.entity.UrutCerita;
import org.delcom.ifs25020springbootpostin.domain.exception.AiCaptionException;
import org.delcom.ifs25020springbootpostin.domain.exception.DomainException;
import org.delcom.ifs25020springbootpostin.domain.exception.EntityNotFoundException;
import org.delcom.ifs25020springbootpostin.domain.exception.ForbiddenException;
import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

class DomainLainTest {

    @Test
    void bahasa_normalisasi() {
        assertEquals(Bahasa.INDONESIA, Bahasa.normalize(null));
        assertEquals(Bahasa.INDONESIA, Bahasa.normalize(" "));
        assertEquals(Bahasa.INDONESIA, Bahasa.normalize("Indonesia"));
        assertEquals(Bahasa.INGGRIS, Bahasa.normalize("English"));
        assertEquals(Bahasa.INGGRIS, Bahasa.normalize("Inggris"));
        assertTrue(Bahasa.isInggris(Bahasa.INGGRIS));
        assertFalse(Bahasa.isInggris(Bahasa.INDONESIA));
    }

    @Test
    void nada_normalisasi() {
        assertEquals(Nada.PROFESIONAL, Nada.normalize(null));
        assertEquals(Nada.PROFESIONAL, Nada.normalize(""));
        assertEquals(Nada.SANTAI, Nada.normalize(" santai "));
        assertEquals(Nada.INSPIRATIF, Nada.normalize("INSPIRATIF"));
        assertEquals(Nada.PROFESIONAL, Nada.normalize("lainnya"));
    }

    @Test
    void jenisPostingan_normalisasi() {
        assertEquals(JenisPostingan.PROYEK, JenisPostingan.normalize(null));
        assertEquals(JenisPostingan.PROYEK, JenisPostingan.normalize(" "));
        assertEquals(JenisPostingan.SEMINAR, JenisPostingan.normalize("seminar"));
        assertEquals(JenisPostingan.PROYEK, JenisPostingan.normalize("tidak ada"));
    }

    @Test
    void enumDanRecord() {
        assertEquals("Terbaru di atas", UrutCerita.TERBARU.getLabel());
        assertEquals(2, UrutCerita.values().length);
        assertEquals(Role.ADMIN, Role.valueOf("ADMIN"));
        Ringkasan r = new Ringkasan(1, 2, 3, 4, 5);
        assertEquals(5, r.ceritaTanpaCaption());
    }

    @Test
    void exception_semuaTurunanDomainException() {
        assertInstanceOf(DomainException.class, new ValidationException("x"));
        assertInstanceOf(DomainException.class, new ForbiddenException("x"));
        assertInstanceOf(DomainException.class, new AiCaptionException("x"));
        assertInstanceOf(DomainException.class, new AiCaptionException("x", new RuntimeException()));
        assertInstanceOf(DomainException.class, new EntityNotFoundException("Cerita", 3));
        assertEquals("Cerita dengan id 3 tidak ditemukan", new EntityNotFoundException("Cerita", 3).getMessage());
        assertEquals("y", new DomainException("x", new RuntimeException("y")).getCause().getMessage());
    }
}
