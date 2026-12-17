package com.uepb.ast;

public enum Tipo {
    INT, FLOAT, STRING, BOOL;

    public boolean numerico() {
        return this == INT || this == FLOAT;
    }

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}
