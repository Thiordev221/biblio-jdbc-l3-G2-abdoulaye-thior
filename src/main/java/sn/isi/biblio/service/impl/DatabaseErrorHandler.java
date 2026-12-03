package sn.isi.biblio.service.impl;

import sn.isi.biblio.exception.DaoException;

import java.sql.SQLException;

public final class DatabaseErrorHandler {

    private DatabaseErrorHandler() {
    }

    public static boolean hasSqlState(Throwable exception, String sqlState) {

        Throwable current = exception;

        while (current != null) {

            if (current instanceof SQLException sqlException
                    && sqlState.equals(sqlException.getSQLState())) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }
}
