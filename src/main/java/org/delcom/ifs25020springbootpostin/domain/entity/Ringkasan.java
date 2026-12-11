package org.delcom.ifs25020springbootpostin.domain.entity;

/** Angka ringkasan di dashboard milik satu pengguna. */
public record Ringkasan(int totalCerita, int totalCaption, int totalFavorit, int rataRataSkor,
                        int ceritaTanpaCaption) {
}
