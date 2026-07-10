package com.interswitch.corebanking.domain.enums;

/**
 * Hold status enum as per LLD specification.
 * ACTIVE   : funds reserved, awaiting settlement or void
 * SETTLED  : converted to posted debit — money moved
 * VOIDED   : released without money movement (Saga compensation)
 * EXPIRED  : TTL passed — treated same as VOIDED
 */
public enum HoldStatus {
    ACTIVE,
    SETTLED,
    VOIDED,
    EXPIRED
}
