package com.jadenreynolds.domain;

/**
 * Represents the condition of an equipment item.
 */
public enum ItemCondition {
    /** Item is in excellent condition and ready to be checked out */
    EXCELLENT,
    /** Item is in good condition and ready to be checked out */
    GOOD,
    /** Item needs repair and should not be checked out */
    NEEDS_REPAIR
}
