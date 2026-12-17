package cz.jbenak.npos.backend.model.enums;

/**
 * Environment of the EET system of the Czech Financial Administration.
 */
public enum EetEnvironment {

    PRODUCTION,
    /** Non-production (playground) environment, confirmation codes issued there are fictive. */
    TEST
}
