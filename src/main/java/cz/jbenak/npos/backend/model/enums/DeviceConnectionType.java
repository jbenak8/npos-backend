package cz.jbenak.npos.backend.model.enums;

/**
 * How a hardware device is connected to the cash register.
 */
public enum DeviceConnectionType {

    USB,
    SERIAL,
    NETWORK,
    BLUETOOTH,
    /** Device is accessed through an installed driver or service (JavaPOS, OPOS, system printer...). */
    DRIVER
}
