package org.example.insuranceapp.error;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum ErrorCode {

    COUNTY_NOT_FOUND(HttpStatus.NOT_FOUND, "County not found"),
    COUNTRY_NOT_FOUND(HttpStatus.NOT_FOUND, "Country not found"),

    CLIENT_NOT_FOUND(HttpStatus.NOT_FOUND, "Client not found"),
    CLIENT_IDENTIFIER_ALREADY_EXISTS(HttpStatus.BAD_REQUEST, "Client identifier already exists"),
    BUILDING_NOT_FOUND(HttpStatus.NOT_FOUND, "Building not found"),
    CITY_NOT_FOUND(HttpStatus.NOT_FOUND, "City not found"),

    IDENTIFIER_CANNOT_BE_CHANGED(HttpStatus.BAD_REQUEST, "Identifier cannot be changed"),
    INVALID_IDENTIFIER_FOR_CLIENT_TYPE(HttpStatus.BAD_REQUEST, "Identifier is not valid for the specified client type"),
    IDENTITY_TYPE_CHANGE_REQUIRES_IDENTIFIER_CHANGE(HttpStatus.BAD_REQUEST, "Changing client type requires changing identifier"),

    CLIENT_EMAIL_ALREADY_EXISTS(HttpStatus.BAD_REQUEST, "Client email already exists"),
    CLIENT_PHONE_ALREADY_EXISTS(HttpStatus.BAD_REQUEST, "Client phone already exists"),
    INVALID_CNP_LENGTH(HttpStatus.BAD_REQUEST, "CNP must have exactly 13 digits"),

    // currency
    CURRENCY_NOT_FOUND(HttpStatus.NOT_FOUND, "Currency not found"),
    CURRENCY_CODE_ALREADY_EXISTS(HttpStatus.BAD_REQUEST, "Currency code already exists"),
    CURRENCY_CANNOT_BE_DEACTIVATED_IN_USE(HttpStatus.BAD_REQUEST, "Currency cannot be deactivated because it is used in active policies"),
    CURRENCY_INACTIVE(HttpStatus.BAD_REQUEST, "Currency is inactive and cannot be used"),

    // fee
    FEE_CONFIGURATION_NOT_FOUND(HttpStatus.NOT_FOUND, "Fee configuration not found"),
    INVALID_FEE_EFFECTIVE_PERIOD(HttpStatus.BAD_REQUEST, "EffectiveTo must be after or equal to EffectiveFrom"),
    FEE_OVERLAP_SAME_TYPE(HttpStatus.BAD_REQUEST, "Another active fee configuration of the same type overlaps in time"),
    INVALID_RISK_ADJUSTMENT_NAME(HttpStatus.BAD_REQUEST, "For RISK_ADJUSTMENT, name must be one of: FLOOD_ZONE, EARTHQUAKE_ZONE, FIRE_RISK"),


    // risk_factor

    RISK_FACTOR_CONFIGURATION_NOT_FOUND(HttpStatus.NOT_FOUND, "Risk factor configuration not found"),
    INVALID_RISK_FACTOR_TARGET(HttpStatus.BAD_REQUEST, "Invalid target for risk factor: provide referenceId for COUNTRY/COUNTY/CITY or buildingType for BUILDING_TYPE"),
    RISK_REFERENCE_NOT_FOUND(HttpStatus.BAD_REQUEST, "Reference entity not found for provided referenceId"),

    // broker
    BROKER_NOT_FOUND(HttpStatus.NOT_FOUND, "Broker not found"),
    BROKER_CODE_ALREADY_EXISTS(HttpStatus.BAD_REQUEST, "Broker code already exists"),
    BROKER_EMAIL_ALREADY_EXISTS(HttpStatus.BAD_REQUEST, "Broker email already exists"),
    BROKER_PHONE_ALREADY_EXISTS(HttpStatus.BAD_REQUEST, "Broker phone already exists"),
    BROKER_ALREADY_ACTIVE(HttpStatus.BAD_REQUEST, "Broker is already active"),
    BROKER_ALREADY_INACTIVE(HttpStatus.BAD_REQUEST, "Broker is already inactive"),
    BROKER_INACTIVE(HttpStatus.BAD_REQUEST, "Broker is inactive and cannot create new policies"),

    // policy

    POLICY_NOT_FOUND(HttpStatus.NOT_FOUND, "Policy not found"),
    BUILDING_NOT_OWNED_BY_CLIENT(HttpStatus.BAD_REQUEST, "Building does not belong to the selected client"),
    INVALID_POLICY_PERIOD(HttpStatus.BAD_REQUEST, "Invalid policy period (startDate must be before endDate)"),
    INVALID_POLICY_STATUS_TRANSITION(HttpStatus.BAD_REQUEST, "Invalid policy status transition"),
    POLICY_START_DATE_IN_PAST(HttpStatus.BAD_REQUEST, "Policy start date is in the past"),
    ONLY_ACTIVE_POLICY_CAN_BE_CANCELLED(HttpStatus.BAD_REQUEST, "Only active policies can be cancelled"),
    APPLIED_ADJUSTMENTS_SERIALIZATION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to serialize applied adjustments"),
    INVALID_DATE_RANGE(HttpStatus.BAD_REQUEST, "Invalid date range. 'from' must be <= 'to' and both are required"),
    REPORT_EXPORT_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to export report");


    private final HttpStatus status;
    private final String message;
}
