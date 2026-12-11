package org.delcom.ifs25020springbootpostin.domain.entity;

/** Satu hasil pemeriksaan caption, misalnya "Hook" baik atau "Panjang" terlalu singkat. */
public record CatatanKualitas(String label, boolean baik, String teks) {
}
