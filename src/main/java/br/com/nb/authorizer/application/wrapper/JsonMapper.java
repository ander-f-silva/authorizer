package br.com.nb.authorizer.application.wrapper;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * JSON mapper utility using Gson.
 */
public final class JsonMapper<T> {
  private static final String DATE_PATTERN_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";

  private final Gson gson;

  public JsonMapper() {
    this.gson = new GsonBuilder()
        .setDateFormat(DATE_PATTERN_FORMAT)
        .create();
  }

  public T mapFromJson(String json, Class<T> clazz) {
    return gson.fromJson(json, clazz);
  }

  public String mapToJson(T content) {
    return gson.toJson(content);
  }
}
