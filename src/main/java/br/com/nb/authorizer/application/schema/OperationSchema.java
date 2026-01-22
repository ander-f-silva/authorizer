package br.com.nb.authorizer.application.schema;

import java.util.Set;

/**
 * Abstract base class for operation schema validation.
 * 
 * <p>This class provides a simple JSON schema validation mechanism by checking
 * if required fields are present in the JSON string. While this is a basic
 * validation approach, it's sufficient for the current use case.
 * 
 * <p><strong>Note:</strong> This validation checks for field presence as strings,
 * not JSON structure. For production systems, consider using a proper JSON schema
 * validator like Jackson Schema or JSON Schema Validator.
 * 
 * <p><strong>Stream Usage:</strong> Uses streams for functional-style validation,
 * which is more concise and readable than traditional loops.
 */
public abstract class OperationSchema {
  protected Set<String> fields;

  /**
   * Validates if the JSON string contains all required fields.
   * 
   * <p>This method performs a simple string containment check. It's designed
   * for quick validation but may have false positives (e.g., field name in comments).
   * 
   * @param json The JSON string to validate
   * @return true if all required fields are present, false otherwise
   */
  public boolean isValid(String json) {
    if (json == null || json.isBlank()) {
      return false;
    }
    
    // Use stream with allMatch for better readability and early termination
    return fields.stream()
        .allMatch(json::contains);
  }
}
