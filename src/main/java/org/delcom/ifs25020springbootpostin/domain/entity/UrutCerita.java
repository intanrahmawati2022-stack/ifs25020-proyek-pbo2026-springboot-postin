package org.delcom.ifs25020springbootpostin.domain.entity;

public enum UrutCerita {
    TERBARU("Terbaru di atas"),
    TERLAMA("Terlama di atas");

    private final String label;

    UrutCerita(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
