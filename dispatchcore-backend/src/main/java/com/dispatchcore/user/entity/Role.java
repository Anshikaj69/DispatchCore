package com.dispatchcore.user.entity;

/**
 * Fixed set of roles — one per account (ADR-030). No Role entity, no join
 * table. Admin is the only account type that can change another user's role,
 * and doing so fully overwrites the previous value.
 */
public enum Role {
    CUSTOMER,
    WAREHOUSE_OPERATOR,
    WAREHOUSE_MANAGER,
    DELIVERY_PARTNER,
    ADMIN
}
