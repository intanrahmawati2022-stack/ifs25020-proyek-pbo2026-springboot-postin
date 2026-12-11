package org.delcom.ifs25020springbootpostin.domain.exception;

/** Pengguna mencoba menyentuh data milik orang lain. */
public class ForbiddenException extends DomainException {

    public ForbiddenException(String message) {
        super(message);
    }
}
