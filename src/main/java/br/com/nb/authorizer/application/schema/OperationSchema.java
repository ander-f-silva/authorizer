package br.com.nb.authorizer.application.schema;

import java.util.Set;

public abstract class OperationSchema {
  protected Set<String> fields;

  
  public boolean isValid(String json) {
    if (json == null || json.isBlank()) {
      return false;
    }
    
    return fields.stream()
        .allMatch(json::contains);
  }
}
