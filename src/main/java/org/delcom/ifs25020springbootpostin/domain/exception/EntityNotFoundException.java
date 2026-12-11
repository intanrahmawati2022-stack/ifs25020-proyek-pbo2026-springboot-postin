package org.delcom.ifs25020springbootpostin.domain.exception;

public class EntityNotFoundException extends DomainException {

    public EntityNotFoundException(String entityName, Object id) {
        super(entityName + " dengan id " + id + " tidak ditemukan");
    }
}
