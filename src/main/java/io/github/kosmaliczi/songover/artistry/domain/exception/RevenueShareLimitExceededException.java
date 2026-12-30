package io.github.kosmaliczi.songover.artistry.domain.exception;

import io.github.kosmaliczi.songover.common.exception.BaseBusinessException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.UUID;

public class RevenueShareLimitExceededException extends BaseBusinessException {

    public RevenueShareLimitExceededException(UUID artistId, BigDecimal limit) {
        super("Total revenue share of managers of artist " + artistId
                + " cannot exceed " + limit + "%", HttpStatus.CONFLICT);
    }
}
