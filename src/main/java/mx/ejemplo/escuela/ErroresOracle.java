package mx.ejemplo.escuela;

import java.sql.SQLException;
import jakarta.persistence.PersistenceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ErroresOracle {
    private static final Logger LOG = LoggerFactory.getLogger(ErroresOracle.class);

    @ExceptionHandler({DataAccessException.class, PersistenceException.class, TransactionException.class})
    public ProblemDetail traducir(RuntimeException error) {
        for (Throwable causa = error; causa != null; causa = causa.getCause()) {
            if (causa instanceof SQLException sql && sql.getErrorCode() == 20002) {
                return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "La matrícula ya está registrada");
            }
        }
        LOG.error("Falló la operación con Oracle", error);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Falló la operación con Oracle");
    }
}
